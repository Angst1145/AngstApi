package angst.angstapi.gui;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

/**
 * 菜单类
 * 负责管理菜单的物品、库存和操作
 */
public class Menu {
    private final String id;
    private final String title;
    private final int size;
    private final Inventory inventory;
    private final Map<Integer, MenuItem> items = new HashMap<>();
    
    /**
     * 构造方法
     * @param id 菜单ID
     * @param title 菜单标题
     * @param size 菜单大小
     */
    public Menu(String id, String title, int size) {
        this.id = id;
        this.title = title;
        this.size = size;
        this.inventory = new SimpleInventory(size);
    }
    
    /**
     * 获取菜单ID
     * @return 菜单ID
     */
    public String getId() {
        return id;
    }
    
    /**
     * 获取菜单标题
     * @return 菜单标题
     */
    public String getTitle() {
        return title;
    }
    
    /**
     * 获取菜单大小
     * @return 菜单大小
     */
    public int getSize() {
        return size;
    }
    
    /**
     * 获取菜单库存
     * @return 菜单库存
     */
    public Inventory getInventory() {
        return inventory;
    }
    
    /**
     * 设置菜单项
     * @param slot 槽位
     * @param item 菜单项
     */
    public void setItem(int slot, MenuItem item) {
        if (slot >= 0 && slot < size) {
            items.put(slot, item);
            inventory.setStack(slot, item.getItem());
        }
    }
    
    /**
     * 移除菜单项
     * @param slot 槽位
     */
    public void removeItem(int slot) {
        items.remove(slot);
        inventory.setStack(slot, ItemStack.EMPTY);
    }
    
    /**
     * 获取菜单项
     * @param slot 槽位
     * @return 菜单项
     */
    public MenuItem getItem(int slot) {
        return items.get(slot);
    }
    
    /**
     * 处理菜单项点击
     * @param player 玩家
     * @param slot 槽位
     */
    public void handleClick(PlayerEntity player, int slot) {
        MenuItem item = getItem(slot);
        if (item != null) {
            item.executeAction(player, this, slot);
        }
    }
    
    /**
     * 更新菜单项
     * @param slot 槽位
     * @param item 新的菜单项
     */
    public void updateItem(int slot, MenuItem item) {
        setItem(slot, item);
    }
    
    /**
     * 清空菜单
     */
    public void clear() {
        items.clear();
        for (int i = 0; i < size; i++) {
            inventory.setStack(i, ItemStack.EMPTY);
        }
    }
}