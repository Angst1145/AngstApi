package angst.angstapi.gui;

import angst.angstapi.utils.Log;
import net.minecraft.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

/**
 * 图标注册表
 * 负责管理所有图标，包括Mod图标支持
 */
public class IconRegistry {
    private final Map<String, Icon> icons = new HashMap<>();
    private final Map<String, Map<String, ItemStack>> modIcons = new HashMap<>();
    
    /**
     * 初始化图标注册表
     */
    public void initialize() {
        Log.debug("[AngstApi] 图标注册表初始化中...");
        // 这里可以加载默认图标
        Log.debug("[AngstApi] 图标注册表初始化完成");
    }
    
    /**
     * 注册图标
     * @param icon 图标
     * @return 图标ID
     */
    public String registerIcon(Icon icon) {
        String id = icon.getId();
        icons.put(id, icon);
        Log.debug("[AngstApi] 图标 {} 注册成功", id);
        return id;
    }
    
    /**
     * 获取图标
     * @param iconId 图标ID
     * @return 图标
     */
    public Icon getIcon(String iconId) {
        return icons.get(iconId);
    }
    
    /**
     * 注册Mod图标
     * @param modId 模组ID
     * @param iconId 图标ID
     * @param item 物品
     * @return 是否注册成功
     */
    public boolean registerModIcon(String modId, String iconId, ItemStack item) {
        if (modId == null || iconId == null || item == null) {
            return false;
        }
        
        modIcons.computeIfAbsent(modId, k -> new HashMap<>()).put(iconId, item);
        Log.debug("[AngstApi] Mod图标 {}.{} 注册成功", modId, iconId);
        return true;
    }
    
    /**
     * 获取Mod图标
     * @param modId 模组ID
     * @param iconId 图标ID
     * @return 物品
     */
    public ItemStack getModIcon(String modId, String iconId) {
        Map<String, ItemStack> modIconMap = modIcons.get(modId);
        if (modIconMap != null) {
            return modIconMap.get(iconId);
        }
        return null;
    }
    
    /**
     * 注销Mod图标
     * @param modId 模组ID
     * @param iconId 图标ID
     * @return 是否注销成功
     */
    public boolean unregisterModIcon(String modId, String iconId) {
        Map<String, ItemStack> modIconMap = modIcons.get(modId);
        if (modIconMap != null) {
            return modIconMap.remove(iconId) != null;
        }
        return false;
    }
    
    /**
     * 列出模组的所有图标
     * @param modId 模组ID
     * @return 图标ID列表
     */
    public java.util.List<String> listModIcons(String modId) {
        Map<String, ItemStack> modIconMap = modIcons.get(modId);
        if (modIconMap != null) {
            return new java.util.ArrayList<>(modIconMap.keySet());
        }
        return java.util.Collections.emptyList();
    }
    
    /**
     * 清空图标注册表
     */
    public void clear() {
        icons.clear();
        modIcons.clear();
        Log.debug("[AngstApi] 图标注册表已清空");
    }
}