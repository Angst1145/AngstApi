package angst.angstapi.scoreboard.events;

import angst.angstapi.scoreboard.Scoreboard;
import angst.angstapi.utils.Event;
import net.minecraft.entity.player.PlayerEntity;

/**
 * 计分板设置事件
 * 当玩家设置计分板时触发
 */
public class ScoreboardSetEvent extends Event {
    private final PlayerEntity player;
    private final Scoreboard scoreboard;
    
    /**
     * 构造方法
     * @param player 玩家
     * @param scoreboard 计分板
     */
    public ScoreboardSetEvent(PlayerEntity player, Scoreboard scoreboard) {
        this.player = player;
        this.scoreboard = scoreboard;
    }
    
    /**
     * 获取玩家
     * @return 玩家
     */
    public PlayerEntity getPlayer() {
        return player;
    }
    
    /**
     * 获取计分板
     * @return 计分板
     */
    public Scoreboard getScoreboard() {
        return scoreboard;
    }
}