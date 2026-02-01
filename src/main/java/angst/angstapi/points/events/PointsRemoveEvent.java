package angst.angstapi.points.events;

import angst.angstapi.utils.Event;
import java.util.UUID;

/**
 * 点卷减少事件
 * 当玩家点卷减少时触发
 */
public class PointsRemoveEvent extends Event {
    private final UUID player;
    private final long amount;
    private final String reason;
    
    /**
     * 构造方法
     * @param player 玩家UUID
     * @param amount 减少的点卷数量
     * @param reason 减少原因
     */
    public PointsRemoveEvent(UUID player, long amount, String reason) {
        this.player = player;
        this.amount = amount;
        this.reason = reason;
    }
    
    /**
     * 获取玩家UUID
     * @return 玩家UUID
     */
    public UUID getPlayer() {
        return player;
    }
    
    /**
     * 获取减少的点卷数量
     * @return 点卷数量
     */
    public long getAmount() {
        return amount;
    }
    
    /**
     * 获取减少原因
     * @return 减少原因
     */
    public String getReason() {
        return reason;
    }
}