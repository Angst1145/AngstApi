package angst.angstapi.points.events;

import net.minecraft.server.network.ServerPlayerEntity;

/**
 * 点卷兑换事件
 * 当玩家兑换点卷码时触发
 */
public class PointRedeemEvent {
    private final ServerPlayerEntity player;
    private final String code;
    private final long amount;
    private boolean cancelled = false;
    
    /**
     * 构造方法
     * @param player 玩家
     * @param code 兑换码
     * @param amount 兑换的点卷数量
     */
    public PointRedeemEvent(ServerPlayerEntity player, String code, long amount) {
        this.player = player;
        this.code = code;
        this.amount = amount;
    }
    
    /**
     * 获取玩家
     * @return ServerPlayerEntity
     */
    public ServerPlayerEntity getPlayer() {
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
     * 获取兑换的点卷数量
     * @return 点卷数量
     */
    public long getAmount() {
        return amount;
    }
    
    /**
     * 检查事件是否被取消
     * @return 是否取消
     */
    public boolean isCancelled() {
        return cancelled;
    }
    
    /**
     * 设置事件是否被取消
     * @param cancelled 是否取消
     */
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }
}
