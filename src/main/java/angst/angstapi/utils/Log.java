package angst.angstapi.utils;

import org.slf4j.LoggerFactory;
import org.slf4j.Logger;

/**
 * 日志工具类
 * 提供AngstApi的日志记录功能
 */
public class Log {
    private static final Logger INSTANCE = LoggerFactory.getLogger("AngstApi");
    
    /**
     * 记录INFO级别的日志
     * @param message 日志消息
     * @param args 消息参数
     */
    public static void info(String message, Object... args) {
        INSTANCE.info(message, args);
    }
    
    /**
     * 记录DEBUG级别的日志
     * @param message 日志消息
     * @param args 消息参数
     */
    public static void debug(String message, Object... args) {
        INSTANCE.debug(message, args);
    }
    
    /**
     * 记录WARN级别的日志
     * @param message 日志消息
     * @param args 消息参数
     */
    public static void warn(String message, Object... args) {
        INSTANCE.warn(message, args);
    }
    
    /**
     * 记录ERROR级别的日志
     * @param message 日志消息
     * @param args 消息参数
     */
    public static void error(String message, Object... args) {
        INSTANCE.error(message, args);
    }
    
    /**
     * 记录ERROR级别的日志并包含异常
     * @param message 日志消息
     * @param throwable 异常对象
     * @param args 消息参数
     */
    public static void error(String message, Throwable throwable, Object... args) {
        INSTANCE.error(message, throwable, args);
    }
    
    /**
     * 检查是否启用了DEBUG级别
     * @return true如果启用了DEBUG级别
     */
    public static boolean isDebugEnabled() {
        return INSTANCE.isDebugEnabled();
    }
    
    /**
     * 检查是否启用了INFO级别
     * @return true如果启用了INFO级别
     */
    public static boolean isInfoEnabled() {
        return INSTANCE.isInfoEnabled();
    }
}