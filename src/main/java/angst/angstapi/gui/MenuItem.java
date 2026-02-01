package angst.angstapi.gui;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

/**
 * 菜单项类
 * 负责管理菜单中的单个项目，包含物品和点击动作
 */
public class MenuItem {
    private final ItemStack item;
    private final GUISystem.MenuAction action;
    
    /**
     * 构造方法
     * @param item 物品
     * @param action 点击动作
     */
    public MenuItem(ItemStack item, GUISystem.MenuAction action) {
        this.item = item;
        this.action = action;
    }
    
    /**
     * 构造方法
     * @param item 物品
     */
    public MenuItem(ItemStack item) {
        this(item, null);
    }
    
    /**
     * 获取物品
     * @return 物品
     */
    public ItemStack getItem() {
        return item;
    }
    
    /**
     * 获取点击动作
     * @return 点击动作
     */
    public GUISystem.MenuAction getAction() {
        return action;
    }
    
    /**
     * 执行点击动作
     * @param player 玩家
     * @param menu 菜单
     * @param slot 槽位
     */
    public void executeAction(PlayerEntity player, Menu menu, int slot) {
        if (action != null) {
            action.onClick(player, menu, slot);
        }
    }
    
    /**
     * 检查是否有点击动作
     * @return true如果有点击动作
     */
    public boolean hasAction() {
        return action != null;
    }
}