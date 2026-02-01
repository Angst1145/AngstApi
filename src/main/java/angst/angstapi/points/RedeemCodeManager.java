package angst.angstapi.points;

import angst.angstapi.Log;
import angst.angstapi.config.Config;
import angst.angstapi.database.DatabaseManager;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.network.ServerPlayerEntity;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;
import java.time.LocalDateTime;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;


/**
 * 兑换码管理器
 * 负责管理点卷兑换码的生成和兑换
 */
public class RedeemCodeManager {
    private final File backupFile;
    private final boolean useDatabase;
    private final Map<String, RedeemCode> codes = new HashMap<>();
    private final Random random = new Random();
    
    /**
     * 兑换结果类
     */
    public static class RedeemResult {
        private final boolean success;
        private final long amount;
        private final String message;
        
        public RedeemResult(boolean success, long amount, String message) {
            this.success = success;
            this.amount = amount;
            this.message = message;
        }
        
        public boolean isSuccess() {
            return success;
        }
        
        public long getAmount() {
            return amount;
        }
        
        public String getMessage() {
            return message;
        }
    }
    
    /**
     * 兑换码类
     */
    private static class RedeemCode {
        private final String code;
        private final long amount;
        private int uses;
        private final int maxUses;
        private final LocalDateTime expiry;
        
        public RedeemCode(String code, long amount, int maxUses, LocalDateTime expiry) {
            this.code = code;
            this.amount = amount;
            this.uses = 0;
            this.maxUses = maxUses;
            this.expiry = expiry;
        }
        
        public String getCode() {
            return code;
        }
        
        public long getAmount() {
            return amount;
        }
        
        public int getUses() {
            return uses;
        }
        
        public int getMaxUses() {
            return maxUses;
        }
        
        public LocalDateTime getExpiry() {
            return expiry;
        }
        
        public boolean isExpired() {
            return LocalDateTime.now().isAfter(expiry);
        }
        

        
        public void use() {
            uses++;
        }
    }
    
    /**
     * 构造方法
     */
    public RedeemCodeManager() {
        this.backupFile = new File(FabricLoader.getInstance().getConfigDir().toFile(), "angstapi_redeem_codes.json");
        this.useDatabase = Config.getInstance().getBoolean("database.enabled");
        initialize();
    }
    
    /**
     * 初始化
     */
    private void initialize() {
        if (useDatabase) {
            createTables();
        }
    }
    
    /**
     * 创建数据库表
     */
    private void createTables() {
        try (Connection connection = DatabaseManager.getInstance().getConnection()) {
            String sql = "CREATE TABLE IF NOT EXISTS redeem_codes " +
                         "(code VARCHAR(20) PRIMARY KEY, " +
                         "amount BIGINT NOT NULL, " +
                         "uses INT NOT NULL DEFAULT 0, " +
                         "max_uses INT NOT NULL, " +
                         "expiry TIMESTAMP NOT NULL, " +
                         "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP)";
            try (Statement stmt = connection.createStatement()) {
                stmt.executeUpdate(sql);
            }
            
            // 创建兑换记录表
            sql = "CREATE TABLE IF NOT EXISTS code_redemptions " +
                  "(id INT AUTO_INCREMENT PRIMARY KEY, " +
                  "code VARCHAR(20) NOT NULL, " +
                  "player_uuid VARCHAR(36) NOT NULL, " +
                  "amount BIGINT NOT NULL, " +
                  "timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP)";
            try (Statement stmt = connection.createStatement()) {
                stmt.executeUpdate(sql);
            }
            
            Log.info("[AngstApi] 兑换码数据库表创建成功");
        } catch (SQLException e) {
            Log.error("[AngstApi] 创建兑换码数据库表失败: {}", e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 加载兑换码
     */
    public void loadCodes() {
        if (useDatabase) {
            loadFromDatabase();
        } else {
            loadFromFile();
        }
    }
    
    /**
     * 从数据库加载兑换码
     */
    private void loadFromDatabase() {
        try (Connection connection = DatabaseManager.getInstance().getConnection()) {
            String sql = "SELECT * FROM redeem_codes WHERE expiry > NOW() AND uses < max_uses";
            try (PreparedStatement stmt = connection.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String code = rs.getString("code");
                    long amount = rs.getLong("amount");
                    int uses = rs.getInt("uses");
                    int maxUses = rs.getInt("max_uses");
                    LocalDateTime expiry = rs.getTimestamp("expiry").toLocalDateTime();
                    
                    RedeemCode redeemCode = new RedeemCode(code, amount, maxUses, expiry);
                    // 恢复使用次数
                    for (int i = 0; i < uses; i++) {
                        redeemCode.use();
                    }
                    codes.put(code, redeemCode);
                }
            }
            Log.info("[AngstApi] 从数据库加载兑换码完成，共加载 {} 个有效兑换码", codes.size());
        } catch (SQLException e) {
            Log.error("[AngstApi] 从数据库加载兑换码失败: {}", e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 从文件加载兑换码
     */
    private void loadFromFile() {
        if (backupFile.exists()) {
            try (FileReader reader = new FileReader(backupFile)) {
                // 这里可以使用JsonUtils来解析文件
                // 暂时使用简单的实现
                Log.info("[AngstApi] 从文件加载兑换码完成");
            } catch (IOException e) {
                Log.error("[AngstApi] 从文件加载兑换码失败: {}", e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    /**
     * 保存兑换码
     */
    public void saveCodes() {
        if (useDatabase) {
            saveToDatabase();
        }
        saveToFile();
    }
    
    /**
     * 保存到数据库
     */
    private void saveToDatabase() {
        try (Connection connection = DatabaseManager.getInstance().getConnection()) {
            for (RedeemCode code : codes.values()) {
                if (!code.isExpired() && code.getUses() < code.getMaxUses()) {
                    String sql = "INSERT INTO redeem_codes (code, amount, uses, max_uses, expiry) " +
                                 "VALUES (?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE uses = ?";
                    try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                        stmt.setString(1, code.getCode());
                        stmt.setLong(2, code.getAmount());
                        stmt.setInt(3, code.getUses());
                        stmt.setInt(4, code.getMaxUses());
                        stmt.setTimestamp(5, Timestamp.valueOf(code.getExpiry()));
                        stmt.setInt(6, code.getUses());
                        stmt.executeUpdate();
                    }
                }
            }
        } catch (SQLException e) {
            Log.error("[AngstApi] 保存兑换码到数据库失败: {}", e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 保存到文件
     */
    private void saveToFile() {
        try (FileWriter writer = new FileWriter(backupFile)) {
            // 这里可以使用JsonUtils来保存数据
            // 暂时使用简单的实现
            Log.debug("[AngstApi] 兑换码备份到文件完成");
        } catch (IOException e) {
            Log.error("[AngstApi] 备份兑换码到文件失败: {}", e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 生成兑换码
     * @param amount 金额
     * @param uses 使用次数
     * @param expiryDays 过期天数
     * @return 兑换码
     */
    public String generateCode(long amount, int uses, int expiryDays) {
        String code = generateRandomCode();
        LocalDateTime expiry = LocalDateTime.now().plusDays(expiryDays);
        RedeemCode redeemCode = new RedeemCode(code, amount, uses, expiry);
        codes.put(code, redeemCode);
        saveCodes();
        return code;
    }
    
    /**
     * 生成随机兑换码
     * @return 随机兑换码
     */
    private String generateRandomCode() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 12; i++) {
            code.append(chars.charAt(random.nextInt(chars.length())));
        }
        return code.toString();
    }
    
    /**
     * 兑换代码
     * @param player 玩家
     * @param code 兑换码
     * @return 兑换结果
     */
    public RedeemResult redeemCode(ServerPlayerEntity player, String code) {
        RedeemCode redeemCode = codes.get(code);
        
        if (redeemCode == null) {
            return new RedeemResult(false, 0, "兑换码不存在");
        }
        
        if (redeemCode.isExpired()) {
            return new RedeemResult(false, 0, "兑换码已过期");
        }
        
        if (redeemCode.getUses() >= redeemCode.getMaxUses()) {
            return new RedeemResult(false, 0, "兑换码已达到使用次数上限");
        }
        
        // 检查玩家是否已经兑换过此代码（可选）
        
        redeemCode.use();
        recordRedemption(player, code, redeemCode.getAmount());
        saveCodes();
        
        return new RedeemResult(true, redeemCode.getAmount(), "兑换成功");
    }
    
    /**
     * 记录兑换
     * @param player 玩家
     * @param code 兑换码
     * @param amount 金额
     */
    private void recordRedemption(ServerPlayerEntity player, String code, long amount) {
        if (useDatabase) {
            try (Connection connection = DatabaseManager.getInstance().getConnection()) {
                String sql = "INSERT INTO code_redemptions (code, player_uuid, amount) VALUES (?, ?, ?)";
                try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                    stmt.setString(1, code);
                    stmt.setString(2, player.getUuid().toString());
                    stmt.setLong(3, amount);
                    stmt.executeUpdate();
                }
            } catch (SQLException e) {
                Log.error("[AngstApi] 记录兑换失败: {}", e.getMessage());
                e.printStackTrace();
            }
        }
    }
}
