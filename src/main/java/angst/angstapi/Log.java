package angst.angstapi;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 日志系统
 * 提供统一的日志输出功能
 */
public class Log {
    private static final Logger logger = LoggerFactory.getLogger("AngstApi");
    
    /**
     * 输出调试级别日志
     * @param message 日志消息
     * @param args 格式化参数
     */
    public static void debug(String message, Object... args) {
        logger.debug(message, args);
    }
    
    /**
     * 输出信息级别日志
     * @param message 日志消息
     * @param args 格式化参数
     */
    public static void info(String message, Object... args) {
        logger.info(message, args);
    }
    
    /**
     * 输出警告级别日志
     * @param message 日志消息
     * @param args 格式化参数
     */
    public static void warn(String message, Object... args) {
        logger.warn(message, args);
    }
    
    /**
     * 输出错误级别日志
     * @param message 日志消息
     * @param args 格式化参数
     */
    public static void error(String message, Object... args) {
        logger.error(message, args);
    }
    
    /**
     * 输出错误级别日志（包含异常）
     * @param message 日志消息
     * @param throwable 异常对象
     * @param args 格式化参数
     */
    public static void error(String message, Throwable throwable, Object... args) {
        logger.error(message, args, throwable);
    }
    
    /**
     * 输出致命级别日志
     * @param message 日志消息
     * @param args 格式化参数
     */
    public static void fatal(String message, Object... args) {
        logger.error("[FATAL] " + message, args);
    }
    
    /**
     * 输出致命级别日志（包含异常）
     * @param message 日志消息
     * @param throwable 异常对象
     * @param args 格式化参数
     */
    public static void fatal(String message, Throwable throwable, Object... args) {
        logger.error("[FATAL] " + message, args, throwable);
    }
    
    /**
     * 检查调试模式是否启用
     * @return 是否启用调试模式
     */
    public static boolean isDebugEnabled() {
        return logger.isDebugEnabled();
    }
    
    /**
     * 检查信息模式是否启用
     * @return 是否启用信息模式
     */
    public static boolean isInfoEnabled() {
        return logger.isInfoEnabled();
    }
}
