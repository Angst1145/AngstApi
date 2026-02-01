package angst.angstapi.coin;

import angst.angstapi.EventBus;
import angst.angstapi.Log;
import angst.angstapi.coin.events.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 金币系统
 * 负责管理所有金币相关的功能
 */
public class CoinSystem {
    private static CoinSystem instance;
    private final Map<UUID, Long> playerBalances = new ConcurrentHashMap<>();
    private final CoinManager coinManager;
    
    /**
     * 私有构造方法
     */
    private CoinSystem() {
        this.coinManager = new CoinManager(this);
        registerEvents();
    }
    
    /**
     * 获取金币系统实例
     * @return CoinSystem实例
     */
    public static CoinSystem getInstance() {
        if (instance == null) {
            instance = new CoinSystem();
        }
        return instance;
    }
    
    /**
     * 注册事件监听器
     */
    private void registerEvents() {
        ServerLifecycleEvents.SERVER_STARTING.register(this::onServerStarting);
        ServerLifecycleEvents.SERVER_STOPPING.register(this::onServerStopping);
    }
    
    /**
     * 服务器启动时调用
     * @param server Minecraft服务器实例
     */
    private void onServerStarting(MinecraftServer server) {
        Log.info("[AngstApi] 金币系统初始化中...");
        coinManager.loadAllBalances();
        Log.info("[AngstApi] 金币系统初始化完成");
    }
    
    /**
     * 服务器停止时调用
     * @param server Minecraft服务器实例
     */
    private void onServerStopping(MinecraftServer server) {
        Log.info("[AngstApi] 金币系统正在保存数据...");
        coinManager.saveAllBalances();
        Log.info("[AngstApi] 金币系统已关闭");
    }
    
    /**
     * 获取玩家金币余额
     * @param player 玩家
     * @return 金币余额
     */
    public long getBalance(ServerPlayerEntity player) {
        return playerBalances.getOrDefault(player.getUuid(), 0L);
    }
    
    /**
     * 获取玩家金币余额
     * @param uuid 玩家UUID
     * @return 金币余额
     */
    public long getBalance(UUID uuid) {
        return playerBalances.getOrDefault(uuid, 0L);
    }
    
    /**
     * 设置玩家金币余额
     * @param player 玩家
     * @param amount 金额
     * @return 是否设置成功
     */
    public boolean setBalance(ServerPlayerEntity player, long amount) {
        if (amount < 0) {
            Log.warn("[AngstApi] 尝试设置负金币余额: {}", amount);
            return false;
        }
        
        UUID uuid = player.getUuid();
        long oldBalance = getBalance(uuid);
        
        // 触发金币设置事件
        CoinSetEvent event = new CoinSetEvent(player, oldBalance, amount);
        EventBus.getInstance().post(event);
        
        if (event.isCancelled()) {
            return false;
        }
        
        playerBalances.put(uuid, amount);
        coinManager.saveBalance(uuid, amount);
        Log.debug("[AngstApi] 玩家 {} 金币余额设置为: {}", player.getName().getString(), amount);
        return true;
    }
    
    /**
     * 增加玩家金币
     * @param player 玩家
     * @param amount 金额
     * @param source 来源
     * @return 是否增加成功
     */
    public boolean addBalance(ServerPlayerEntity player, long amount, String source) {
        if (amount <= 0) {
            Log.warn("[AngstApi] 尝试增加非正金币: {}", amount);
            return false;
        }
        
        // 触发金币增加事件
        CoinAddEvent event = new CoinAddEvent(player, amount, source);
        EventBus.getInstance().post(event);
        
        if (event.isCancelled()) {
            return false;
        }
        
        UUID uuid = player.getUuid();
        long newBalance = getBalance(uuid) + amount;
        playerBalances.put(uuid, newBalance);
        coinManager.saveBalance(uuid, newBalance);
        Log.debug("[AngstApi] 玩家 {} 增加金币: {}, 来源: {}", player.getName().getString(), amount, source);
        return true;
    }
    
    /**
     * 扣除玩家金币
     * @param player 玩家
     * @param amount 金额
     * @param source 来源
     * @return 是否扣除成功
     */
    public boolean removeBalance(ServerPlayerEntity player, long amount, String source) {
        if (amount <= 0) {
            Log.warn("[AngstApi] 尝试扣除非正金币: {}", amount);
            return false;
        }
        
        UUID uuid = player.getUuid();
        long currentBalance = getBalance(uuid);
        
        if (currentBalance < amount) {
            Log.warn("[AngstApi] 玩家 {} 金币不足: 当前 {}, 需要 {}", player.getName().getString(), currentBalance, amount);
            return false;
        }
        
        // 触发金币扣除事件
        CoinRemoveEvent event = new CoinRemoveEvent(player, amount, source);
        EventBus.getInstance().post(event);
        
        if (event.isCancelled()) {
            return false;
        }
        
        long newBalance = currentBalance - amount;
        playerBalances.put(uuid, newBalance);
        coinManager.saveBalance(uuid, newBalance);
        Log.debug("[AngstApi] 玩家 {} 扣除金币: {}, 来源: {}", player.getName().getString(), amount, source);
        return true;
    }
    
    /**
     * 检查玩家是否有足够金币
     * @param player 玩家
     * @param amount 金额
     * @return 是否有足够金币
     */
    public boolean hasBalance(ServerPlayerEntity player, long amount) {
        return getBalance(player) >= amount;
    }
    
    /**
     * 转账金币
     * @param from 发送者
     * @param to 接收者
     * @param amount 金额
     * @return 是否转账成功
     */
    public boolean transferBalance(ServerPlayerEntity from, ServerPlayerEntity to, long amount) {
        if (amount <= 0) {
            Log.warn("[AngstApi] 尝试转账非正金币: {}", amount);
            return false;
        }
        
        if (from.getUuid().equals(to.getUuid())) {
            Log.warn("[AngstApi] 玩家不能给自己转账");
            return false;
        }
        
        if (!hasBalance(from, amount)) {
            return false;
        }
        
        // 触发金币转账事件
        CoinTransferEvent event = new CoinTransferEvent(from, to, amount);
        EventBus.getInstance().post(event);
        
        if (event.isCancelled()) {
            return false;
        }
        
        if (!removeBalance(from, amount, "转账给 " + to.getName().getString())) {
            return false;
        }
        
        if (!addBalance(to, amount, "从 " + from.getName().getString() + " 转账")) {
            // 回滚
            addBalance(from, amount, "转账回滚");
            return false;
        }
        
        Log.info("[AngstApi] 玩家 {} 转账 {} 金币给玩家 {}", from.getName().getString(), amount, to.getName().getString());
        return true;
    }
    
    /**
     * 重置玩家金币
     * @param player 玩家
     * @return 是否重置成功
     */
    public boolean resetBalance(ServerPlayerEntity player) {
        return setBalance(player, 0);
    }
    
    /**
     * 获取金币管理器
     * @return CoinManager实例
     */
    public CoinManager getCoinManager() {
        return coinManager;
    }
    
    /**
     * 加载玩家余额
     * @param uuid 玩家UUID
     * @param balance 余额
     */
    public void loadBalance(UUID uuid, long balance) {
        playerBalances.put(uuid, balance);
    }
    
    /**
     * 清理离线玩家数据
     * @param server Minecraft服务器实例
     */
    public void cleanupOfflinePlayers(MinecraftServer server) {
        // 这里可以实现清理离线玩家数据的逻辑
        // 例如：只保留在线玩家的数据在内存中
    }
}
