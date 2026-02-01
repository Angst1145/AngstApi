package angst.angstapi.database;

import angst.angstapi.config.Config;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * 数据库管理器
 * 负责管理数据库连接池和操作
 */
public class DatabaseManager {
    private static DatabaseManager instance;
    private HikariDataSource dataSource;
    private boolean connected = false;
    private String lastError = null;
    
    // 数据库配置
    private final boolean enabled;
    private final String host;
    private final int port;
    private final String database;
    private final String username;
    private final String password;
    
    /**
     * 私有构造方法
     */
    private DatabaseManager() {
        Config config = Config.getInstance();
        
        // 读取配置
        this.enabled = config.getBoolean("database.enabled");
        this.host = config.getString("database.host");
        this.port = config.getInt("database.port");
        this.database = config.getString("database.database");
        this.username = config.getString("database.username");
        this.password = config.getString("database.password");
        
        System.out.println("[AngstApi] ========== 数据库管理器初始化 ==========");
        System.out.println("[AngstApi] 数据库启用: " + enabled);
        System.out.println("[AngstApi] 数据库主机: " + host);
        System.out.println("[AngstApi] 数据库端口: " + port);
        System.out.println("[AngstApi] 数据库名称: " + database);
        System.out.println("[AngstApi] 数据库用户: " + username);
        System.out.println("[AngstApi] 密码已配置: " + (password != null && !password.isEmpty()));
        
        if (enabled) {
            initialize();
        } else {
            System.out.println("[AngstApi] 数据库功能已在配置中禁用");
        }
        
        System.out.println("[AngstApi] 数据库最终状态: " + (connected ? "已连接" : "未连接"));
        if (lastError != null) {
            System.out.println("[AngstApi] 最后错误: " + lastError);
        }
        System.out.println("[AngstApi] ==========================================");
    }
    
    /**
     * 获取数据库管理器实例
     */
    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }
    
    /**
     * 初始化数据库连接池
     */
    private void initialize() {
        try {
            String jdbcUrl = String.format(
                "jdbc:mysql://%s:%d/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=utf8&useUnicode=true",
                host, port, database
            );
            
            System.out.println("[AngstApi] JDBC URL: " + jdbcUrl);
            System.out.println("[AngstApi] 正在创建连接池...");
            
            Config config = Config.getInstance();
            
            HikariConfig hikariConfig = new HikariConfig();
            hikariConfig.setJdbcUrl(jdbcUrl);
            hikariConfig.setUsername(username);
            hikariConfig.setPassword(password);
            hikariConfig.setMaximumPoolSize(config.getInt("database.maxPoolSize"));
            hikariConfig.setMinimumIdle(config.getInt("database.minIdle"));
            hikariConfig.setMaxLifetime(config.getLong("database.maxLifetime"));
            hikariConfig.setConnectionTimeout(config.getLong("database.connectionTimeout"));
            hikariConfig.setConnectionTestQuery("SELECT 1");
            hikariConfig.setPoolName("AngstApi-HikariCP");
            
            // 不要显式设置驱动类名，让 HikariCP 从 JDBC URL 自动检测
            // Fabric 类加载器环境下显式设置会导致加载失败
            
            // 手动加载 MySQL 驱动类以确保它在当前类加载器中可用
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                System.out.println("[AngstApi] MySQL 驱动加载成功");
            } catch (ClassNotFoundException e) {
                System.err.println("[AngstApi] MySQL 驱动加载失败: " + e.getMessage());
            }
            
            dataSource = new HikariDataSource(hikariConfig);
            
            // 测试连接
            System.out.println("[AngstApi] 正在测试数据库连接...");
            try (Connection conn = dataSource.getConnection()) {
                if (conn != null && !conn.isClosed()) {
                    System.out.println("[AngstApi] 数据库连接测试成功！");
                    connected = true;
                    
                    // 创建表
                    createTables(conn);
                }
            }
            
            System.out.println("[AngstApi] 连接池状态: " + getPoolStatus());
            
        } catch (Exception e) {
            connected = false;
            lastError = e.getMessage();
            System.err.println("[AngstApi] 数据库初始化失败!");
            System.err.println("[AngstApi] 错误类型: " + e.getClass().getName());
            System.err.println("[AngstApi] 错误信息: " + e.getMessage());
            e.printStackTrace();
            
            // 清理资源
            if (dataSource != null) {
                try {
                    dataSource.close();
                } catch (Exception ex) {
                    // ignore
                }
                dataSource = null;
            }
        }
    }
    
    /**
     * 创建数据库表
     */
    private void createTables(Connection connection) {
        System.out.println("[AngstApi] 正在创建数据库表...");
        
        try (Statement stmt = connection.createStatement()) {
            // 创建玩家表
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS players (
                    uuid VARCHAR(36) PRIMARY KEY,
                    username VARCHAR(16) NOT NULL,
                    first_join TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    last_join TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                    playtime BIGINT NOT NULL DEFAULT 0,
                    deaths INT NOT NULL DEFAULT 0,
                    kills INT NOT NULL DEFAULT 0
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                """);
            
            // 创建金币表
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS player_coins (
                    uuid VARCHAR(36) PRIMARY KEY,
                    balance DOUBLE NOT NULL DEFAULT 0,
                    last_update TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                    FOREIGN KEY (uuid) REFERENCES players(uuid) ON DELETE CASCADE
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                """);
            
            // 创建点卷表
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS player_points (
                    uuid VARCHAR(36) PRIMARY KEY,
                    points INT NOT NULL DEFAULT 0,
                    last_update TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                    FOREIGN KEY (uuid) REFERENCES players(uuid) ON DELETE CASCADE
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                """);
            
            // 创建称号表
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS titles (
                    id VARCHAR(50) PRIMARY KEY,
                    name VARCHAR(100) NOT NULL,
                    description TEXT,
                    rarity VARCHAR(20) NOT NULL DEFAULT 'common',
                    cost INT NOT NULL DEFAULT 0,
                    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                """);
            
            // 创建玩家称号表
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS player_titles (
                    uuid VARCHAR(36),
                    title_id VARCHAR(50),
                    equipped BOOLEAN NOT NULL DEFAULT FALSE,
                    acquired_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    PRIMARY KEY (uuid, title_id),
                    FOREIGN KEY (uuid) REFERENCES players(uuid) ON DELETE CASCADE,
                    FOREIGN KEY (title_id) REFERENCES titles(id) ON DELETE CASCADE
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                """);
            
            System.out.println("[AngstApi] 数据库表创建成功！");
            
        } catch (SQLException e) {
            System.err.println("[AngstApi] 创建数据库表失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 获取数据库连接
     */
    public Connection getConnection() throws SQLException {
        if (!connected || dataSource == null) {
            throw new SQLException("数据库未连接，enabled=" + enabled + ", connected=" + connected);
        }
        return dataSource.getConnection();
    }
    
    /**
     * 关闭数据库连接池
     */
    public void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            System.out.println("[AngstApi] 正在关闭数据库连接池...");
            dataSource.close();
            System.out.println("[AngstApi] 数据库连接池已关闭");
        }
        connected = false;
    }
    
    /**
     * 检查数据库是否已连接
     */
    public boolean isConnected() {
        return connected;
    }
    
    /**
     * 检查数据库是否启用（配置中）
     */
    public boolean isEnabled() {
        return enabled && connected;
    }
    
    /**
     * 获取连接池状态
     */
    public String getPoolStatus() {
        if (!connected || dataSource == null) {
            return "未连接";
        }
        try {
            return String.format("活跃=%d, 空闲=%d, 等待=%d, 总计=%d",
                    dataSource.getHikariPoolMXBean().getActiveConnections(),
                    dataSource.getHikariPoolMXBean().getIdleConnections(),
                    dataSource.getHikariPoolMXBean().getThreadsAwaitingConnection(),
                    dataSource.getHikariPoolMXBean().getTotalConnections());
        } catch (Exception e) {
            return "状态获取失败: " + e.getMessage();
        }
    }
    
    /**
     * 获取最后的错误信息
     */
    public String getLastError() {
        return lastError;
    }
    
    /**
     * 尝试重新连接
     */
    public boolean reconnect() {
        System.out.println("[AngstApi] 尝试重新连接数据库...");
        shutdown();
        connected = false;
        lastError = null;
        
        if (enabled) {
            initialize();
        }
        
        return connected;
    }
}
