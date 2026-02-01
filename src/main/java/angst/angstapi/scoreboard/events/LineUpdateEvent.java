package angst.angstapi.scoreboard.events;

import angst.angstapi.scoreboard.Scoreboard;
import angst.angstapi.utils.Event;

/**
 * 行更新事件
 * 当计分板显示行更新时触发
 */
public class LineUpdateEvent extends Event {
    private final Scoreboard scoreboard;
    private final int position;
    private final String oldLine;
    private final String newLine;
    
    /**
     * 构造方法
     * @param scoreboard 计分板
     * @param position 位置
     * @param oldLine 旧内容
     * @param newLine 新内容
     */
    public LineUpdateEvent(Scoreboard scoreboard, int position, String oldLine, String newLine) {
        this.scoreboard = scoreboard;
        this.position = position;
        this.oldLine = oldLine;
        this.newLine = newLine;
    }
    
    /**
     * 获取计分板
     * @return 计分板
     */
    public Scoreboard getScoreboard() {
        return scoreboard;
    }
    
    /**
     * 获取行位置
     * @return 位置
     */
    public int getPosition() {
        return position;
    }
    
    /**
     * 获取旧内容
     * @return 旧内容
     */
    public String getOldLine() {
        return oldLine;
    }
    
    /**
     * 获取新内容
     * @return 新内容
     */
    public String getNewLine() {
        return newLine;
    }
}