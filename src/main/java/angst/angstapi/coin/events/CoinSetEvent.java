package angst.angstapi.coin.events;

import net.minecraft.server.network.ServerPlayerEntity;

/**
 * 金币设置事件
 * 当玩家金币余额被直接设置时触发
 */
public class CoinSetEvent {
    private final ServerPlayerEntity player;
    private final long oldAmount;
    private final long newAmount;
    private boolean cancelled = false;
    
    /**
     * 构造方法
     * @param player 玩家
     * @param oldAmount 旧金额
     * @param newAmount 新金额
     */
    public CoinSetEvent(ServerPlayerEntity player, long oldAmount, long newAmount) {
        this.player = player;
        this.oldAmount = oldAmount;
        this.newAmount = newAmount;
    }
    
    /**
     * 获取玩家
     * @return ServerPlayerEntity
     */
    public ServerPlayerEntity getPlayer() {
        return player;
    }
    
    /**
     * 获取旧金额
     * @return 旧金币余额
     */
    public long getOldAmount() {
        return oldAmount;
    }
    
    /**
     * 获取新金额
     * @return 新金币余额
     */
    public long getNewAmount() {
        return newAmount;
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
