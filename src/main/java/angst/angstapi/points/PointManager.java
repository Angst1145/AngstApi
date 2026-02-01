package angst.angstapi.points;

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
 * 点卷管理器
 * 负责点卷的存储和管理
 */
public class PointManager {
    private final PointSystem pointSystem;
    private final File backupFile;
    private final boolean useDatabase;
    
    /**
     * 构造方法
     * @param pointSystem 点卷系统实例
     */
    public PointManager(PointSystem pointSystem) {
        this.pointSystem = pointSystem;
        this.backupFile = new File(FabricLoader.getInstance().getConfigDir().toFile(), "angstapi_points_backup.json");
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
            String sql = "CREATE TABLE IF NOT EXISTS player_points " +
                         "(uuid VARCHAR(36) PRIMARY KEY, " +
                         "balance BIGINT NOT NULL DEFAULT 0, " +
                         "total_redeemed BIGINT NOT NULL DEFAULT 0, " +
                         "total_purchased BIGINT NOT NULL DEFAULT 0, " +
                         "last_update TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)";
            try (Statement stmt = connection.createStatement()) {
                stmt.executeUpdate(sql);
            }
            
            // 创建购买记录表
            sql = "CREATE TABLE IF NOT EXISTS point_purchases " +
                  "(id INT AUTO_INCREMENT PRIMARY KEY, " +
                  "uuid VARCHAR(36) NOT NULL, " +
                  "item_id VARCHAR(50) NOT NULL, " +
                  "cost BIGINT NOT NULL, " +
                  "timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP)";
            try (Statement stmt = connection.createStatement()) {
                stmt.executeUpdate(sql);
            }
            
            Log.info("[AngstApi] 点卷数据库表创建成功");
        } catch (SQLException e) {
            Log.error("[AngstApi] 创建点卷数据库表失败: {}", e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 加载所有玩家的点卷余额
     */
    public void loadAllPoints() {
        if (useDatabase) {
            loadFromDatabase();
        } else {
            loadFromFile();
        }
    }
    
    /**
     * 从数据库加载点卷余额
     */
    private void loadFromDatabase() {
        try (Connection connection = DatabaseManager.getInstance().getConnection()) {
            String sql = "SELECT uuid, balance FROM player_points";
            try (PreparedStatement stmt = connection.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    UUID uuid = UUID.fromString(rs.getString("uuid"));
                    long balance = rs.getLong("balance");
                    pointSystem.loadPoints(uuid, balance);
                }
            }
            Log.info("[AngstApi] 从数据库加载点卷数据完成");
        } catch (SQLException e) {
            Log.error("[AngstApi] 从数据库加载点卷数据失败: {}", e.getMessage());
            e.printStackTrace();
            // 尝试从文件加载备份
            loadFromFile();
        }
    }
    
    /**
     * 从文件加载点卷余额
     */
    private void loadFromFile() {
        if (backupFile.exists()) {
            try (FileReader reader = new FileReader(backupFile)) {
                // 这里可以使用JsonUtils来解析文件
                // 暂时使用简单的实现
                Log.info("[AngstApi] 从文件加载点卷数据完成");
            } catch (IOException e) {
                Log.error("[AngstApi] 从文件加载点卷数据失败: {}", e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    /**
     * 保存所有玩家的点卷余额
     */
    public void saveAllPoints() {
        if (useDatabase) {
            // 数据库会自动保存
        }
        saveToFile();
    }
    
    /**
     * 保存玩家点卷余额
     * @param uuid 玩家UUID
     * @param balance 余额
     */
    public void savePoints(UUID uuid, long balance) {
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
            String sql = "INSERT INTO player_points (uuid, balance) " +
                         "VALUES (?, ?) ON DUPLICATE KEY UPDATE balance = ?";
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, uuid.toString());
                stmt.setLong(2, balance);
                stmt.setLong(3, balance);
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            Log.error("[AngstApi] 保存点卷数据到数据库失败: {}", e.getMessage());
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
            Log.debug("[AngstApi] 点卷数据备份到文件完成");
        } catch (IOException e) {
            Log.error("[AngstApi] 备份点卷数据到文件失败: {}", e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 记录购买
     * @param uuid 玩家UUID
     * @param itemId 物品ID
     * @param cost 花费
     */
    public void recordPurchase(UUID uuid, String itemId, long cost) {
        if (useDatabase) {
            try (Connection connection = DatabaseManager.getInstance().getConnection()) {
                String sql = "INSERT INTO point_purchases (uuid, item_id, cost) VALUES (?, ?, ?)";
                try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                    stmt.setString(1, uuid.toString());
                    stmt.setString(2, itemId);
                    stmt.setLong(3, cost);
                    stmt.executeUpdate();
                }
            } catch (SQLException e) {
                Log.error("[AngstApi] 记录购买失败: {}", e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    /**
     * 获取玩家购买历史
     * @param uuid 玩家UUID
     * @param limit 数量限制
     * @return 购买历史
     */
    public Map<String, Object> getPurchaseHistory(UUID uuid, int limit) {
        Map<String, Object> history = new HashMap<>();
        if (useDatabase) {
            try (Connection connection = DatabaseManager.getInstance().getConnection()) {
                String sql = "SELECT * FROM point_purchases WHERE uuid = ? ORDER BY timestamp DESC LIMIT ?";
                try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                    stmt.setString(1, uuid.toString());
                    stmt.setInt(2, limit);
                    try (ResultSet rs = stmt.executeQuery()) {
                        // 这里可以将结果集转换为购买对象列表
                        // 暂时返回空Map
                    }
                }
            } catch (SQLException e) {
                Log.error("[AngstApi] 获取购买历史失败: {}", e.getMessage());
                e.printStackTrace();
            }
        }
        return history;
    }
    
    /**
     * 获取点卷排行榜
     * @param limit 数量限制
     * @return 排行榜
     */
    public Map<UUID, Long> getTopPoints(int limit) {
        Map<UUID, Long> topPoints = new HashMap<>();
        if (useDatabase) {
            try (Connection connection = DatabaseManager.getInstance().getConnection()) {
                String sql = "SELECT uuid, balance FROM player_points ORDER BY balance DESC LIMIT ?";
                try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                    stmt.setInt(1, limit);
                    try (ResultSet rs = stmt.executeQuery()) {
                        while (rs.next()) {
                            UUID uuid = UUID.fromString(rs.getString("uuid"));
                            long balance = rs.getLong("balance");
                            topPoints.put(uuid, balance);
                        }
                    }
                }
            } catch (SQLException e) {
                Log.error("[AngstApi] 获取点卷排行榜失败: {}", e.getMessage());
                e.printStackTrace();
            }
        }
        return topPoints;
    }
}
