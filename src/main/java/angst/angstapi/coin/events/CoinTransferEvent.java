package angst.angstapi.coin.events;

import net.minecraft.server.network.ServerPlayerEntity;

/**
 * 金币转账事件
 * 当玩家之间转账金币时触发
 */
public class CoinTransferEvent {
    private final ServerPlayerEntity from;
    private final ServerPlayerEntity to;
    private final long amount;
    private boolean cancelled = false;
    
    /**
     * 构造方法
     * @param from 发送者
     * @param to 接收者
     * @param amount 转账金额
     */
    public CoinTransferEvent(ServerPlayerEntity from, ServerPlayerEntity to, long amount) {
        this.from = from;
        this.to = to;
        this.amount = amount;
    }
    
    /**
     * 获取发送者
     * @return 发送者
     */
    public ServerPlayerEntity getFrom() {
        return from;
    }
    
    /**
     * 获取接收者
     * @return 接收者
     */
    public ServerPlayerEntity getTo() {
        return to;
    }
    
    /**
     * 获取转账金额
     * @return 转账金额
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
