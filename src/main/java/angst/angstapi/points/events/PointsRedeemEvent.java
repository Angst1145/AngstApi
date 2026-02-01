package angst.angstapi.points.events;

import angst.angstapi.utils.Event;
import java.util.UUID;

/**
 * 点卷兑换事件
 * 当玩家使用兑换码兑换点卷时触发
 */
public class PointsRedeemEvent extends Event {
    private final UUID player;
    private final String code;
    private final long amount;
    
    /**
     * 构造方法
     * @param player 玩家UUID
     * @param code 兑换码
     * @param amount 获得的点卷数量
     */
    public PointsRedeemEvent(UUID player, String code, long amount) {
        this.player = player;
        this.code = code;
        this.amount = amount;
    }
    
    /**
     * 获取玩家UUID
     * @return 玩家UUID
     */
    public UUID getPlayer() {
        return player;
    }
    
    /**
     * 获取兑换码
     * @return 兑换码
     */
    public String getCode() {
        return code;
    }
    
    /**
     * 获取获得的点卷数量
     * @return 点卷数量
     */
    public long getAmount() {
        return amount;
    }
}