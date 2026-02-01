package angst.angstapi.scoreboard.events;

import angst.angstapi.scoreboard.Scoreboard;
import angst.angstapi.utils.Event;

/**
 * 计分板更新事件
 * 当计分板更新时触发
 */
public class ScoreboardUpdateEvent extends Event {
    private final Scoreboard scoreboard;
    
    /**
     * 构造方法
     * @param scoreboard 计分板
     */
    public ScoreboardUpdateEvent(Scoreboard scoreboard) {
        this.scoreboard = scoreboard;
    }
    
    /**
     * 获取计分板
     * @return 计分板
     */
    public Scoreboard getScoreboard() {
        return scoreboard;
    }
}