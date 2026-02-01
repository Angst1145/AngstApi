package angst.angstapi.gui.events;

import angst.angstapi.gui.Menu;
import angst.angstapi.gui.MenuItem;
import angst.angstapi.utils.Event;
import net.minecraft.entity.player.PlayerEntity;

/**
 * 菜单项点击事件
 * 当玩家点击菜单项时触发
 */
public class MenuItemClickEvent extends Event {
    private final PlayerEntity player;
    private final Menu menu;
    private final int slot;
    private final MenuItem item;
    
    /**
     * 构造方法
     * @param player 玩家
     * @param menu 菜单
     * @param slot 槽位
     * @param item 菜单项
     */
    public MenuItemClickEvent(PlayerEntity player, Menu menu, int slot, MenuItem item) {
        this.player = player;
        this.menu = menu;
        this.slot = slot;
        this.item = item;
    }
    
    /**
     * 获取玩家
     * @return 玩家
     */
    public PlayerEntity getPlayer() {
        return player;
    }
    
    /**
     * 获取菜单
     * @return 菜单
     */
    public Menu getMenu() {
        return menu;
    }
    
    /**
     * 获取槽位
     * @return 槽位
     */
    public int getSlot() {
        return slot;
    }
    
    /**
     * 获取菜单项
     * @return 菜单项
     */
    public MenuItem getItem() {
        return item;
    }
}