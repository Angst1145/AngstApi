package angst.angstapi.tab.events;

import angst.angstapi.utils.Event;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;

/**
 * Tab底部更新事件
 * 当Tab列表的底部内容被更新时触发
 */
public class FooterUpdateEvent extends Event {
    private final PlayerEntity player;
    private final Text oldFooter;
    private final Text newFooter;
    
    /**
     * 构造方法
     * @param player 玩家
     * @param oldFooter 旧的底部内容
     * @param newFooter 新的底部内容
     */
    public FooterUpdateEvent(PlayerEntity player, Text oldFooter, Text newFooter) {
        this.player = player;
        this.oldFooter = oldFooter;
        this.newFooter = newFooter;
    }
    
    /**
     * 获取玩家
     * @return 玩家
     */
    public PlayerEntity getPlayer() {
        return player;
    }
    
    /**
     * 获取旧的底部内容
     * @return 旧的底部内容
     */
    public Text getOldFooter() {
        return oldFooter;
    }
    
    /**
     * 获取新的底部内容
     * @return 新的底部内容
     */
    public Text getNewFooter() {
        return newFooter;
    }
}
