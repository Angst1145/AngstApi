package angst.angstapi.points.events;

import angst.angstapi.utils.Event;
import java.util.UUID;

/**
 * 点卷购买事件
 * 当玩家使用点卷购买商品时触发
 */
public class PointsPurchaseEvent extends Event {
    private final UUID player;
    private final String itemId;
    private final long cost;
    
    /**
     * 构造方法
     * @param player 玩家UUID
     * @param itemId 商品ID
     * @param cost 购买花费的点卷数量
     */
    public PointsPurchaseEvent(UUID player, String itemId, long cost) {
        this.player = player;
        this.itemId = itemId;
        this.cost = cost;
    }
    
    /**
     * 获取玩家UUID
     * @return 玩家UUID
     */
    public UUID getPlayer() {
        return player;
    }
    
    /**
     * 获取商品ID
     * @return 商品ID
     */
    public String getItemId() {
        return itemId;
    }
    
    /**
     * 获取购买花费的点卷数量
     * @return 点卷数量
     */
    public long getCost() {
        return cost;
    }
}