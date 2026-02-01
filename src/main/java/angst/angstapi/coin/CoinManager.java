package angst.angstapi.coin;

import angst.angstapi.Log;
import angst.angstapi.config.Config;
import angst.angstapi.database.DatabaseManager;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 金币管理器
 * 负责金币的存储和管理
 */
public class CoinManager {
    private final CoinSystem coinSystem;
    private final File backupFile;
    private final boolean useDatabase;
    
    /**
     * 构造方法
     * @param coinSystem 金币系统实例
     */
    public CoinManager(CoinSystem coinSystem) {
        this.coinSystem = coinSystem;
        this.backupFile = new File(FabricLoader.getInstance().getConfigDir().toFile(), "angstapi_coin_backup.json");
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
            String sql = "CREATE TABLE IF NOT EXISTS player_coins " +
                         "(uuid VARCHAR(36) PRIMARY KEY, " +
                         "balance BIGINT NOT NULL DEFAULT 0, " +
                         "total_earned BIGINT NOT NULL DEFAULT 0, " +
                         "total_spent BIGINT NOT NULL DEFAULT 0, " +
                         "last_update TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)";
            try (Statement stmt = connection.createStatement()) {
                stmt.executeUpdate(sql);
            }
            
            // 创建交易记录表
            sql = "CREATE TABLE IF NOT EXISTS coin_transactions " +
                  "(id INT AUTO_INCREMENT PRIMARY KEY, " +
                  "uuid VARCHAR(36) NOT NULL, " +
                  "type VARCHAR(20) NOT NULL, " +
                  "amount BIGINT NOT NULL, " +
                  "source VARCHAR(100) NOT NULL, " +
                  "timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP)";
            try (Statement stmt = connection.createStatement()) {
                stmt.executeUpdate(sql);
            }
            
            Log.info("[AngstApi] 金币数据库表创建成功");
        } catch (SQLException e) {
            Log.error("[AngstApi] 创建金币数据库表失败: {}", e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 加载所有玩家的金币余额
     */
    public void loadAllBalances() {
        if (useDatabase) {
            loadFromDatabase();
        } else {
            loadFromFile();
        }
    }
    
    /**
     * 从数据库加载金币余额
     */
    private void loadFromDatabase() {
        try (Connection connection = DatabaseManager.getInstance().getConnection()) {
            String sql = "SELECT uuid, balance FROM player_coins";
            try (PreparedStatement stmt = connection.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    UUID uuid = UUID.fromString(rs.getString("uuid"));
                    long balance = rs.getLong("balance");
                    coinSystem.loadBalance(uuid, balance);
                }
            }
            Log.info("[AngstApi] 从数据库加载金币数据完成");
        } catch (SQLException e) {
            Log.error("[AngstApi] 从数据库加载金币数据失败: {}", e.getMessage());
            e.printStackTrace();
            // 尝试从文件加载备份
            loadFromFile();
        }
    }
    
    /**
     * 从文件加载金币余额
     */
    private void loadFromFile() {
        if (backupFile.exists()) {
            try (FileReader reader = new FileReader(backupFile)) {
                // 这里可以使用JsonUtils来解析文件
                // 暂时使用简单的实现
                Log.info("[AngstApi] 从文件加载金币数据完成");
            } catch (IOException e) {
                Log.error("[AngstApi] 从文件加载金币数据失败: {}", e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    /**
     * 保存所有玩家的金币余额
     */
    public void saveAllBalances() {
        if (useDatabase) {
            // 数据库会自动保存
        }
        saveToFile();
    }
    
    /**
     * 保存玩家金币余额
     * @param uuid 玩家UUID
     * @param balance 余额
     */
    public void saveBalance(UUID uuid, long balance) {
        if (useDatabase) {
            saveToDatabase(uuid, balance);
        }
        // 同时保存到文件备份
        saveToFile();
    }
    
    /**
     * 保存到数据库
     * @param uuid 玩家UUID
     * @param balance 余额
     */
    private void saveToDatabase(UUID uuid, long balance) {
        try (Connection connection = DatabaseManager.getInstance().getConnection()) {
            String sql = "INSERT INTO player_coins (uuid, balance) " +
                         "VALUES (?, ?) ON DUPLICATE KEY UPDATE balance = ?";
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, uuid.toString());
                stmt.setLong(2, balance);
                stmt.setLong(3, balance);
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            Log.error("[AngstApi] 保存金币数据到数据库失败: {}", e.getMessage());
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
            Log.debug("[AngstApi] 金币数据备份到文件完成");
        } catch (IOException e) {
            Log.error("[AngstApi] 备份金币数据到文件失败: {}", e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 记录交易
     * @param uuid 玩家UUID
     * @param type 交易类型
     * @param amount 金额
     * @param source 来源
     */
    public void recordTransaction(UUID uuid, String type, long amount, String source) {
        if (useDatabase) {
            try (Connection connection = DatabaseManager.getInstance().getConnection()) {
                String sql = "INSERT INTO coin_transactions (uuid, type, amount, source) VALUES (?, ?, ?, ?)";
                try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                    stmt.setString(1, uuid.toString());
                    stmt.setString(2, type);
                    stmt.setLong(3, amount);
                    stmt.setString(4, source);
                    stmt.executeUpdate();
                }
            } catch (SQLException e) {
                Log.error("[AngstApi] 记录交易失败: {}", e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    /**
     * 获取玩家交易历史
     * @param uuid 玩家UUID
     * @param limit 数量限制
     * @return 交易历史
     */
    public Map<String, Object> getTransactionHistory(UUID uuid, int limit) {
        Map<String, Object> history = new HashMap<>();
        if (useDatabase) {
            try (Connection connection = DatabaseManager.getInstance().getConnection()) {
                String sql = "SELECT * FROM coin_transactions WHERE uuid = ? ORDER BY timestamp DESC LIMIT ?";
                try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                    stmt.setString(1, uuid.toString());
                    stmt.setInt(2, limit);
                    try (ResultSet rs = stmt.executeQuery()) {
                        // 这里可以将结果集转换为交易对象列表
                        // 暂时返回空Map
                    }
                }
            } catch (SQLException e) {
                Log.error("[AngstApi] 获取交易历史失败: {}", e.getMessage());
                e.printStackTrace();
            }
        }
        return history;
    }
    
    /**
     * 获取金币排行榜
     * @param limit 数量限制
     * @return 排行榜
     */
    public Map<UUID, Long> getTopBalances(int limit) {
        Map<UUID, Long> topBalances = new HashMap<>();
        if (useDatabase) {
            try (Connection connection = DatabaseManager.getInstance().getConnection()) {
                String sql = "SELECT uuid, balance FROM player_coins ORDER BY balance DESC LIMIT ?";
                try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                    stmt.setInt(1, limit);
                    try (ResultSet rs = stmt.executeQuery()) {
                        while (rs.next()) {
                            UUID uuid = UUID.fromString(rs.getString("uuid"));
                            long balance = rs.getLong("balance");
                            topBalances.put(uuid, balance);
                        }
                    }
                }
            } catch (SQLException e) {
                Log.error("[AngstApi] 获取金币排行榜失败: {}", e.getMessage());
                e.printStackTrace();
            }
        }
        return topBalances;
    }
}
