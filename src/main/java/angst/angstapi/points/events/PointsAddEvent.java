package angst.angstapi.points.events;

import angst.angstapi.utils.Event;
import java.util.UUID;

/**
 * 点卷增加事件
 * 当玩家点卷增加时触发
 */
public class PointsAddEvent extends Event {
    private final UUID player;
    private final long amount;
    private final String source;
    
    /**
     * 构造方法
     * @param player 玩家UUID
     * @param amount 增加的点卷数量
     * @param source 点卷来源
     */
    public PointsAddEvent(UUID player, long amount, String source) {
        this.player = player;
        this.amount = amount;
        this.source = source;
    }
    
    /**
     * 获取玩家UUID
     * @return 玩家UUID
     */
    public UUID getPlayer() {
        return player;
    }
    
    /**
     * 获取增加的点卷数量
     * @return 点卷数量
     */
    public long getAmount() {
        return amount;
    }
    
    /**
     * 获取点卷来源
     * @return 点卷来源
     */
    public String getSource() {
        return source;
    }
}