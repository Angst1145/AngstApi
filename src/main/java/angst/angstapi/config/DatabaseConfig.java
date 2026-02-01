package angst.angstapi.config;

/**
 * 数据库配置类
 * 管理数据库连接的所有配置参数
 */
public class DatabaseConfig {
    private final String host;
    private final int port;
    private final String database;
    private final String username;
    private final String password;
    private final int maxPoolSize;
    private final int minIdle;
    private final long maxLifetime;
    private final long connectionTimeout;
    
    /**
     * 构造方法
     * 从Config中加载数据库配置
     */
    public DatabaseConfig() {
        Config config = Config.getInstance();
        this.host = config.getString("database.host");
        this.port = config.getInt("database.port");
        this.database = config.getString("database.database");
        this.username = config.getString("database.username");
        this.password = config.getString("database.password");
        this.maxPoolSize = 10;
        this.minIdle = 5;
        this.maxLifetime = 1800000; // 30分钟
        this.connectionTimeout = 30000; // 30秒
    }
    
    /**
     * 构造方法
     * 手动指定数据库配置
     * @param host 数据库主机
     * @param port 数据库端口
     * @param database 数据库名称
     * @param username 用户名
     * @param password 密码
     */
    public DatabaseConfig(String host, int port, String database, String username, String password) {
        this.host = host;
        this.port = port;
        this.database = database;
        this.username = username;
        this.password = password;
        this.maxPoolSize = 10;
        this.minIdle = 5;
        this.maxLifetime = 1800000;
        this.connectionTimeout = 30000;
    }
    
    /**
     * 获取数据库主机
     * @return 数据库主机
     */
    public String getHost() {
        return host;
    }
    
    /**
     * 获取数据库端口
     * @return 数据库端口
     */
    public int getPort() {
        return port;
    }
    
    /**
     * 获取数据库名称
     * @return 数据库名称
     */
    public String getDatabase() {
        return database;
    }
    
    /**
     * 获取数据库用户名
     * @return 数据库用户名
     */
    public String getUsername() {
        return username;
    }
    
    /**
     * 获取数据库密码
     * @return 数据库密码
     */
    public String getPassword() {
        return password;
    }
    
    /**
     * 获取连接池最大连接数
     * @return 最大连接数
     */
    public int getMaxPoolSize() {
        return maxPoolSize;
    }
    
    /**
     * 获取连接池最小空闲连接数
     * @return 最小空闲连接数
     */
    public int getMinIdle() {
        return minIdle;
    }
    
    /**
     * 获取连接最大生命周期
     * @return 最大生命周期（毫秒）
     */
    public long getMaxLifetime() {
        return maxLifetime;
    }
    
    /**
     * 获取连接超时时间
     * @return 连接超时时间（毫秒）
     */
    public long getConnectionTimeout() {
        return connectionTimeout;
    }
    
    /**
     * 获取JDBC连接URL
     * @return JDBC连接URL
     */
    public String getJdbcUrl() {
        return String.format("jdbc:mysql://%s:%d/%s?useSSL=false&serverTimezone=UTC&characterEncoding=utf8",
                host, port, database);
    }
}
