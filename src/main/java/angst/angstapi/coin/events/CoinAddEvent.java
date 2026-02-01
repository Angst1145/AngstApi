package angst.angstapi.coin.events;

import net.minecraft.server.network.ServerPlayerEntity;

/**
 * 金币增加事件
 * 当玩家金币增加时触发
 */
public class CoinAddEvent {
    private final ServerPlayerEntity player;
    private final long amount;
    private final String source;
    private boolean cancelled = false;
    
    /**
     * 构造方法
     * @param player 玩家
     * @param amount 增加的金币数量
     * @param source 金币来源
     */
    public CoinAddEvent(ServerPlayerEntity player, long amount, String source) {
        this.player = player;
        this.amount = amount;
        this.source = source;
    }
    
    /**
     * 获取玩家
     * @return ServerPlayerEntity
     */
    public ServerPlayerEntity getPlayer() {
        return player;
    }
    
    /**
     * 获取增加的金币数量
     * @return 金币数量
     */
    public long getAmount() {
        return amount;
    }
    
    /**
     * 获取金币来源
     * @return 来源描述
     */
    public String getSource() {
        return source;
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
