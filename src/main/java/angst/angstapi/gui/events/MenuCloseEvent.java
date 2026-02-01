package angst.angstapi.gui.events;

import angst.angstapi.gui.Menu;
import angst.angstapi.utils.Event;
import net.minecraft.entity.player.PlayerEntity;

/**
 * 菜单关闭事件
 * 当玩家关闭菜单时触发
 */
public class MenuCloseEvent extends Event {
    private final PlayerEntity player;
    private final Menu menu;
    
    /**
     * 构造方法
     * @param player 玩家
     * @param menu 菜单
     */
    public MenuCloseEvent(PlayerEntity player, Menu menu) {
        this.player = player;
        this.menu = menu;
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
}