package angst.angstapi.gui;

import net.minecraft.item.ItemStack;

/**
 * 图标类
 * 定义图标对象，包含图标ID和物品
 */
public class Icon {
    private final String id;
    private final ItemStack item;
    
    /**
     * 构造方法
     * @param id 图标ID
     * @param item 物品
     */
    public Icon(String id, ItemStack item) {
        this.id = id;
        this.item = item;
    }
    
    /**
     * 获取图标ID
     * @return 图标ID
     */
    public String getId() {
        return id;
    }
    
    /**
     * 获取图标物品
     * @return 物品
     */
    public ItemStack getItem() {
        return item;
    }
}