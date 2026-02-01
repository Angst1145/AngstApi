package angst.angstapi.tab.events;

import angst.angstapi.utils.Event;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;

/**
 * Tab头部更新事件
 * 当Tab列表的头部内容被更新时触发
 */
public class HeaderUpdateEvent extends Event {
    private final PlayerEntity player;
    private final Text oldHeader;
    private final Text newHeader;
    
    /**
     * 构造方法
     * @param player 玩家
     * @param oldHeader 旧的头部内容
     * @param newHeader 新的头部内容
     */
    public HeaderUpdateEvent(PlayerEntity player, Text oldHeader, Text newHeader) {
        this.player = player;
        this.oldHeader = oldHeader;
        this.newHeader = newHeader;
    }
    
    /**
     * 获取玩家
     * @return 玩家
     */
    public PlayerEntity getPlayer() {
        return player;
    }
    
    /**
     * 获取旧的头部内容
     * @return 旧的头部内容
     */
    public Text getOldHeader() {
        return oldHeader;
    }
    
    /**
     * 获取新的头部内容
     * @return 新的头部内容
     */
    public Text getNewHeader() {
        return newHeader;
    }
}
