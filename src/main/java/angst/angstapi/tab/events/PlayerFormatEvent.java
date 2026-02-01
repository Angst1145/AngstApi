package angst.angstapi.tab.events;

import angst.angstapi.utils.Event;
import angst.angstapi.tab.TabSystem.PlayerFormat;
import net.minecraft.entity.player.PlayerEntity;

/**
 * 玩家格式事件
 * 当玩家的Tab格式被设置时触发
 */
public class PlayerFormatEvent extends Event {
    private final PlayerEntity player;
    private final PlayerFormat oldFormat;
    private final PlayerFormat newFormat;
    
    /**
     * 构造方法
     * @param player 玩家
     * @param oldFormat 旧的格式
     * @param newFormat 新的格式
     */
    public PlayerFormatEvent(PlayerEntity player, PlayerFormat oldFormat, PlayerFormat newFormat) {
        this.player = player;
        this.oldFormat = oldFormat;
        this.newFormat = newFormat;
    }
    
    /**
     * 获取玩家
     * @return 玩家
     */
    public PlayerEntity getPlayer() {
        return player;
    }
    
    /**
     * 获取旧的格式
     * @return 旧的格式
     */
    public PlayerFormat getOldFormat() {
        return oldFormat;
    }
    
    /**
     * 获取新的格式
     * @return 新的格式
     */
    public PlayerFormat getNewFormat() {
        return newFormat;
    }
}
