package angst.angstapi.scoreboard;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * 动态行
 * 负责处理计分板中的动态内容更新
 */
public class DynamicLine {
    private static final Map<String, Supplier<String>> globalPlaceholders = new ConcurrentHashMap<>();
    
    private final String placeholder;
    private final Supplier<String> supplier;
    
    /**
     * 构造方法
     * @param placeholder 占位符
     * @param supplier 供应器
     */
    public DynamicLine(String placeholder, Supplier<String> supplier) {
        this.placeholder = placeholder;
        this.supplier = supplier;
    }
    
    /**
     * 获取占位符
     * @return 占位符
     */
    public String getPlaceholder() {
        return placeholder;
    }
    
    /**
     * 获取动态值
     * @return 动态值
     */
    public String getValue() {
        if (supplier != null) {
            return supplier.get();
        }
        // 检查全局占位符
        Supplier<String> globalSupplier = globalPlaceholders.get(placeholder);
        if (globalSupplier != null) {
            return globalSupplier.get();
        }
        return placeholder;
    }
    
    /**
     * 注册全局占位符
     * @param placeholder 占位符
     * @param supplier 供应器
     */
    public static void registerGlobalPlaceholder(String placeholder, Supplier<String> supplier) {
        globalPlaceholders.put(placeholder, supplier);
    }
    
    /**
     * 取消注册全局占位符
     * @param placeholder 占位符
     */
    public static void unregisterGlobalPlaceholder(String placeholder) {
        globalPlaceholders.remove(placeholder);
    }
    
    /**
     * 获取全局占位符
     * @param placeholder 占位符
     * @return 供应器
     */
    public static Supplier<String> getGlobalPlaceholder(String placeholder) {
        return globalPlaceholders.get(placeholder);
    }
    
    /**
     * 清空全局占位符
     */
    public static void clearGlobalPlaceholders() {
        globalPlaceholders.clear();
    }
}