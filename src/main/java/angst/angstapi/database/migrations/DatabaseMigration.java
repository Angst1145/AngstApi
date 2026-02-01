package angst.angstapi.database.migrations;

import angst.angstapi.database.DatabaseManager;
import angst.angstapi.utils.Log;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * 数据库迁移类
 * 负责创建和更新数据库表结构
 */
public class DatabaseMigration {
    
    /**
     * 执行数据库迁移
     */
    public void runMigrations() {
        try {
            createPlayersTable();
            createPlayerCoinsTable();
            createPlayerPointsTable();
            createPlayerCosmeticsTable();
            createTransactionsTable();
            createPlayerStatsTable();
        } catch (SQLException e) {
            Log.error("[AngstApi] 数据库迁移失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 创建玩家表
     * @throws SQLException SQL异常
     */
    private void createPlayersTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS players " +
                "(" +
                "uuid VARCHAR(36) PRIMARY KEY, " +
                "username VARCHAR(16) NOT NULL, " +
                "first_join TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "last_join TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "last_seen TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "playtime BIGINT DEFAULT 0, " +
                "online BOOLEAN DEFAULT FALSE " +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";
        
        executeUpdate(sql);
        Log.debug("[AngstApi] 玩家表检查/创建完成");
    }
    
    /**
     * 创建玩家金币表
     * @throws SQLException SQL异常
     */
    private void createPlayerCoinsTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS player_coins " +
                "(" +
                "uuid VARCHAR(36) PRIMARY KEY, " +
                "balance BIGINT DEFAULT 0, " +
                "total_earned BIGINT DEFAULT 0, " +
                "total_spent BIGINT DEFAULT 0, " +
                "last_update TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (uuid) REFERENCES players(uuid) ON DELETE CASCADE " +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";
        
        executeUpdate(sql);
        Log.debug("[AngstApi] 玩家金币表检查/创建完成");
    }
    
    /**
     * 创建玩家点卷表
     * @throws SQLException SQL异常
     */
    private void createPlayerPointsTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS player_points " +
                "(" +
                "uuid VARCHAR(36) PRIMARY KEY, " +
                "balance BIGINT DEFAULT 0, " +
                "total_redeemed BIGINT DEFAULT 0, " +
                "total_purchased BIGINT DEFAULT 0, " +
                "last_update TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (uuid) REFERENCES players(uuid) ON DELETE CASCADE " +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";
        
        executeUpdate(sql);
        Log.debug("[AngstApi] 玩家点卷表检查/创建完成");
    }
    
    /**
     * 创建玩家时装表
     * @throws SQLException SQL异常
     */
    private void createPlayerCosmeticsTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS player_cosmetics " +
                "(" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "uuid VARCHAR(36) NOT NULL, " +
                "cosmetic_id VARCHAR(50) NOT NULL, " +
                "is_equipped BOOLEAN DEFAULT FALSE, " +
                "acquired_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (uuid) REFERENCES players(uuid) ON DELETE CASCADE, " +
                "UNIQUE KEY unique_player_cosmetic (uuid, cosmetic_id) " +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";
        
        executeUpdate(sql);
        Log.debug("[AngstApi] 玩家时装表检查/创建完成");
    }
    
    /**
     * 创建交易记录表
     * @throws SQLException SQL异常
     */
    private void createTransactionsTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS transactions " +
                "(" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "uuid VARCHAR(36) NOT NULL, " +
                "type ENUM('COIN_ADD', 'COIN_REMOVE', 'COIN_TRANSFER', 'POINT_ADD', 'POINT_REMOVE', 'PURCHASE') NOT NULL, " +
                "amount BIGINT NOT NULL, " +
                "description VARCHAR(255), " +
                "timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (uuid) REFERENCES players(uuid) ON DELETE CASCADE " +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";
        
        executeUpdate(sql);
        Log.debug("[AngstApi] 交易记录表检查/创建完成");
    }
    
    /**
     * 创建玩家统计表
     * @throws SQLException SQL异常
     */
    private void createPlayerStatsTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS player_stats " +
                "(" +
                "uuid VARCHAR(36) PRIMARY KEY, " +
                "deaths INT DEFAULT 0, " +
                "kills INT DEFAULT 0, " +
                "mob_kills INT DEFAULT 0, " +
                "blocks_mined INT DEFAULT 0, " +
                "blocks_placed INT DEFAULT 0, " +
                "items_crafted INT DEFAULT 0, " +
                "distance_walked DOUBLE DEFAULT 0, " +
                "playtime BIGINT DEFAULT 0, " +
                "last_update TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (uuid) REFERENCES players(uuid) ON DELETE CASCADE " +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";
        
        executeUpdate(sql);
        Log.debug("[AngstApi] 玩家统计表检查/创建完成");
    }
    
    /**
     * 执行SQL更新语句
     * @param sql SQL语句
     * @throws SQLException SQL异常
     */
    private void executeUpdate(String sql) throws SQLException {
        try (Connection connection = DatabaseManager.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.executeUpdate();
        }
    }
}