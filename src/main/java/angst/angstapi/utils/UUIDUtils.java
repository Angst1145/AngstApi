package angst.angstapi.utils;

import java.util.UUID;

/**
 * UUID工具类
 * 提供UUID相关的常用操作方法
 */
public class UUIDUtils {
    
    /**
     * 将UUID转换为字符串
     * @param uuid UUID对象
     * @return UUID字符串，null如果uuid为null
     */
    public static String toString(UUID uuid) {
        return uuid != null ? uuid.toString() : null;
    }
    
    /**
     * 将字符串转换为UUID
     * @param uuidString UUID字符串
     * @return UUID对象，null如果字符串无效
     */
    public static UUID fromString(String uuidString) {
        if (uuidString == null || uuidString.isEmpty()) {
            return null;
        }
        try {
            return UUID.fromString(uuidString);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
    
    /**
     * 生成新的UUID
     * @return 新的UUID对象
     */
    public static UUID generate() {
        return UUID.randomUUID();
    }
    
    /**
     * 验证字符串是否为有效的UUID
     * @param uuidString UUID字符串
     * @return true如果字符串是有效的UUID
     */
    public static boolean isValid(String uuidString) {
        if (uuidString == null || uuidString.isEmpty()) {
            return false;
        }
        try {
            UUID.fromString(uuidString);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
    
    /**
     * 获取UUID的短字符串表示（前8位）
     * @param uuid UUID对象
     * @return 短UUID字符串，null如果uuid为null
     */
    public static String toShortString(UUID uuid) {
        if (uuid == null) {
            return null;
        }
        return uuid.toString().substring(0, 8);
    }
}
