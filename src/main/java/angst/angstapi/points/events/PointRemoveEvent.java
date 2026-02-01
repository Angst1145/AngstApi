package angst.angstapi.points.events;

import net.minecraft.server.network.ServerPlayerEntity;

/**
 * 点卷减少事件
 * 当玩家点卷减少时触发
 */
public class PointRemoveEvent {
    private final ServerPlayerEntity player;
    private final long amount;
    private final String reason;
    private boolean cancelled = false;
    
    /**
     * 构造方法
     * @param player 玩家
     * @param amount 减少的点卷数量
     * @param reason 减少原因
     */
    public PointRemoveEvent(ServerPlayerEntity player, long amount, String reason) {
        this.player = player;
        this.amount = amount;
        this.reason = reason;
    }
    
    /**
     * 获取玩家
     * @return ServerPlayerEntity
     */
    public ServerPlayerEntity getPlayer() {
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
     * @return 原因描述
     */
    public String getReason() {
        return reason;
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
