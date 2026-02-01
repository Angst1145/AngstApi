package angst.angstapi.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * 配置管理类
 * 负责加载、保存和管理AngstApi的所有配置
 */
public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Config instance;
    
    private final File configFile;
    private Map<String, Object> values = new HashMap<>();
    
    /**
     * 私有构造方法
     */
    private Config() {
        // 获取配置目录
        File configDir = FabricLoader.getInstance().getConfigDir().toFile();
        this.configFile = new File(configDir, "angstapi.json");
        
        System.out.println("[AngstApi] ========== 配置系统初始化 ==========");
        System.out.println("[AngstApi] 配置目录: " + configDir.getAbsolutePath());
        System.out.println("[AngstApi] 配置文件: " + configFile.getAbsolutePath());
        System.out.println("[AngstApi] 配置文件存在: " + configFile.exists());
        
        load();
    }
    
    /**
     * 获取配置实例（单例模式）
     */
    public static synchronized Config getInstance() {
        if (instance == null) {
            instance = new Config();
        }
        return instance;
    }
    
    /**
     * 加载配置文件
     */
    public void load() {
        if (configFile.exists()) {
            try (FileReader reader = new FileReader(configFile, StandardCharsets.UTF_8)) {
                Map<String, Object> loaded = GSON.fromJson(reader, new TypeToken<Map<String, Object>>(){}.getType());
                if (loaded != null) {
                    values = loaded;
                    System.out.println("[AngstApi] 配置文件加载成功");
                    System.out.println("[AngstApi] 已加载的配置项: " + values.keySet());
                }
            } catch (Exception e) {
                System.err.println("[AngstApi] 配置文件加载失败: " + e.getMessage());
                e.printStackTrace();
                values = new HashMap<>();
            }
        } else {
            System.out.println("[AngstApi] 配置文件不存在，将创建默认配置");
        }
        
        // 设置默认值
        setDefaults();
        
        // 保存配置（确保所有默认值都写入文件）
        save();
        
        // 输出关键配置
        System.out.println("[AngstApi] ========== 当前配置 ==========");
        System.out.println("[AngstApi] database.enabled = " + getBoolean("database.enabled"));
        System.out.println("[AngstApi] database.host = " + getString("database.host"));
        System.out.println("[AngstApi] database.port = " + getInt("database.port"));
        System.out.println("[AngstApi] database.database = " + getString("database.database"));
        System.out.println("[AngstApi] database.username = " + getString("database.username"));
        System.out.println("[AngstApi] web.enabled = " + getBoolean("web.enabled"));
        System.out.println("[AngstApi] web.port = " + getInt("web.port"));
        System.out.println("[AngstApi] ================================");
    }
    
    /**
     * 设置默认值
     */
    private void setDefaults() {
        setDefault("database.enabled", true);
        setDefault("database.host", "127.0.0.1");
        setDefault("database.port", 3306);
        setDefault("database.database", "angstapi");
        setDefault("database.username", "root");
        setDefault("database.password", "");
        setDefault("database.maxPoolSize", 10);
        setDefault("database.minIdle", 5);
        setDefault("database.connectionTimeout", 30000);
        setDefault("database.maxLifetime", 1800000);
        setDefault("web.enabled", true);
        setDefault("web.port", 6806);
        setDefault("cache.enabled", true);
        setDefault("cache.size", 1000);
        setDefault("sync.interval", 60000);
    }
    
    /**
     * 保存配置到文件
     */
    public void save() {
        try {
            // 确保目录存在
            configFile.getParentFile().mkdirs();
            
            try (FileWriter writer = new FileWriter(configFile, StandardCharsets.UTF_8)) {
                GSON.toJson(values, writer);
            }
        } catch (IOException e) {
            System.err.println("[AngstApi] 配置文件保存失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 设置配置值
     */
    public void set(String key, Object value) {
        values.put(key, value);
        save();
    }
    
    /**
     * 获取配置值
     */
    public Object get(String key) {
        return values.get(key);
    }
    
    /**
     * 获取字符串类型的配置值
     */
    public String getString(String key) {
        Object value = get(key);
        return value != null ? String.valueOf(value) : null;
    }
    
    /**
     * 获取整数类型的配置值
     */
    public int getInt(String key) {
        Object value = get(key);
        if (value == null) return 0;
        
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value instanceof String) {
            try {
                return Integer.parseInt((String) value);
            } catch (NumberFormatException e) {
                return 0;
            }
        }
        return 0;
    }
    
    /**
     * 获取长整数类型的配置值
     */
    public long getLong(String key) {
        Object value = get(key);
        if (value == null) return 0L;
        
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        if (value instanceof String) {
            try {
                return Long.parseLong((String) value);
            } catch (NumberFormatException e) {
                return 0L;
            }
        }
        return 0L;
    }
    
    /**
     * 获取布尔类型的配置值
     */
    public boolean getBoolean(String key) {
        Object value = get(key);
        if (value == null) {
            System.out.println("[AngstApi] 警告: 配置项 " + key + " 为 null，返回 false");
            return false;
        }
        
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        if (value instanceof String) {
            return "true".equalsIgnoreCase((String) value);
        }
        
        System.out.println("[AngstApi] 警告: 配置项 " + key + " 类型异常: " + value.getClass().getName() + "，值: " + value);
        return false;
    }
    
    /**
     * 设置默认配置值（如果不存在）
     */
    private void setDefault(String key, Object value) {
        if (!values.containsKey(key)) {
            values.put(key, value);
        }
    }
    
    /**
     * 获取配置文件路径
     */
    public String getConfigFilePath() {
        return configFile.getAbsolutePath();
    }
    
    /**
     * 重新加载配置
     */
    public void reload() {
        values.clear();
        load();
    }
}
