package angst.angstapi.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;

public class JsonUtils {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Gson GSON_COMPACT = new Gson();
    
    /**
     * 序列化对象为JSON字符串
     * @param object 要序列化的对象
     * @return JSON字符串
     */
    public static String toJson(Object object) {
        return GSON.toJson(object);
    }
    
    /**
     * 序列化对象为紧凑的JSON字符串
     * @param object 要序列化的对象
     * @return 紧凑的JSON字符串
     */
    public static String toJsonCompact(Object object) {
        return GSON_COMPACT.toJson(object);
    }
    
    /**
     * 反序列化JSON字符串为对象
     * @param json JSON字符串
     * @param clazz 目标类
     * @param <T> 泛型类型
     * @return 反序列化后的对象
     */
    public static <T> T fromJson(String json, Class<T> clazz) {
        try {
            return GSON.fromJson(json, clazz);
        } catch (JsonSyntaxException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * 反序列化JSON字符串为对象（使用TypeToken）
     * @param json JSON字符串
     * @param type 类型
     * @param <T> 泛型类型
     * @return 反序列化后的对象
     */
    public static <T> T fromJson(String json, Type type) {
        try {
            return GSON.fromJson(json, type);
        } catch (JsonSyntaxException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * 从文件读取JSON并反序列化为对象
     * @param file JSON文件
     * @param clazz 目标类
     * @param <T> 泛型类型
     * @return 反序列化后的对象
     */
    public static <T> T fromFile(File file, Class<T> clazz) {
        if (!file.exists()) {
            return null;
        }
        try (FileReader reader = new FileReader(file)) {
            return GSON.fromJson(reader, clazz);
        } catch (IOException | JsonSyntaxException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * 将对象序列化并写入文件
     * @param object 要序列化的对象
     * @param file 目标文件
     * @return 是否写入成功
     */
    public static boolean toFile(Object object, File file) {
        try (FileWriter writer = new FileWriter(file)) {
            GSON.toJson(object, writer);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * 解析JSON字符串为JsonElement
     * @param json JSON字符串
     * @return JsonElement
     */
    public static JsonElement parse(String json) {
        try {
            return JsonParser.parseString(json);
        } catch (JsonSyntaxException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * 从JsonElement获取字符串
     * @param element JsonElement
     * @param key 键
     * @return 字符串值
     */
    public static String getString(JsonElement element, String key) {
        if (element instanceof JsonObject obj && obj.has(key)) {
            return obj.get(key).getAsString();
        }
        return null;
    }
    
    /**
     * 从JsonElement获取整数
     * @param element JsonElement
     * @param key 键
     * @return 整数值
     */
    public static int getInt(JsonElement element, String key) {
        if (element instanceof JsonObject obj && obj.has(key)) {
            return obj.get(key).getAsInt();
        }
        return 0;
    }
    
    /**
     * 从JsonElement获取长整数
     * @param element JsonElement
     * @param key 键
     * @return 长整数值
     */
    public static long getLong(JsonElement element, String key) {
        if (element instanceof JsonObject obj && obj.has(key)) {
            return obj.get(key).getAsLong();
        }
        return 0;
    }
    
    /**
     * 从JsonElement获取布尔值
     * @param element JsonElement
     * @param key 键
     * @return 布尔值
     */
    public static boolean getBoolean(JsonElement element, String key) {
        if (element instanceof JsonObject obj && obj.has(key)) {
            return obj.get(key).getAsBoolean();
        }
        return false;
    }
    
    /**
     * 从JsonElement获取浮点数
     * @param element JsonElement
     * @param key 键
     * @return 浮点数值
     */
    public static double getDouble(JsonElement element, String key) {
        if (element instanceof JsonObject obj && obj.has(key)) {
            return obj.get(key).getAsDouble();
        }
        return 0.0;
    }
}
