package angst.angstapi.tab.events;

import angst.angstapi.utils.Event;
import angst.angstapi.tab.TabSystem.TabList;
import net.minecraft.entity.player.PlayerEntity;

/**
 * Tab列表设置事件
 * 当玩家的Tab列表被设置时触发
 */
public class TabListSetEvent extends Event {
    private final PlayerEntity player;
    private final TabList tabList;
    
    /**
     * 构造方法
     * @param player 玩家
     * @param tabList Tab列表
     */
    public TabListSetEvent(PlayerEntity player, TabList tabList) {
        this.player = player;
        this.tabList = tabList;
    }
    
    /**
     * 获取玩家
     * @return 玩家
     */
    public PlayerEntity getPlayer() {
        return player;
    }
    
    /**
     * 获取Tab列表
     * @return Tab列表
     */
    public TabList getTabList() {
        return tabList;
    }
}
