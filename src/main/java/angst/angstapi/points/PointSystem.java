package angst.angstapi.points;

import angst.angstapi.EventBus;
import angst.angstapi.Log;
import angst.angstapi.points.events.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 点卷系统
 * 负责管理所有点卷相关的功能
 */
public class PointSystem {
    private static PointSystem instance;
    private final Map<UUID, Long> playerPoints = new ConcurrentHashMap<>();
    private final PointManager pointManager;
    private final RedeemCodeManager redeemCodeManager;
    
    /**
     * 私有构造方法
     */
    private PointSystem() {
        this.pointManager = new PointManager(this);
        this.redeemCodeManager = new RedeemCodeManager();
        registerEvents();
    }
    
    /**
     * 获取点卷系统实例
     * @return PointSystem实例
     */
    public static PointSystem getInstance() {
        if (instance == null) {
            instance = new PointSystem();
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
        Log.info("[AngstApi] 点卷系统初始化中...");
        pointManager.loadAllPoints();
        redeemCodeManager.loadCodes();
        Log.info("[AngstApi] 点卷系统初始化完成");
    }
    
    /**
     * 服务器停止时调用
     * @param server Minecraft服务器实例
     */
    private void onServerStopping(MinecraftServer server) {
        Log.info("[AngstApi] 点卷系统正在保存数据...");
        pointManager.saveAllPoints();
        redeemCodeManager.saveCodes();
        Log.info("[AngstApi] 点卷系统已关闭");
    }
    
    /**
     * 获取玩家点卷余额
     * @param player 玩家
     * @return 点卷余额
     */
    public long getPoints(ServerPlayerEntity player) {
        return playerPoints.getOrDefault(player.getUuid(), 0L);
    }
    
    /**
     * 获取玩家点卷余额
     * @param uuid 玩家UUID
     * @return 点卷余额
     */
    public long getPoints(UUID uuid) {
        return playerPoints.getOrDefault(uuid, 0L);
    }
    
    /**
     * 设置玩家点卷余额
     * @param player 玩家
     * @param amount 金额
     * @return 是否设置成功
     */
    public boolean setPoints(ServerPlayerEntity player, long amount) {
        if (amount < 0) {
            Log.warn("[AngstApi] 尝试设置负点卷余额: {}", amount);
            return false;
        }
        
        UUID uuid = player.getUuid();
        long oldPoints = getPoints(uuid);
        
        // 触发点卷设置事件
        PointSetEvent event = new PointSetEvent(player, oldPoints, amount);
        EventBus.getInstance().post(event);
        
        if (event.isCancelled()) {
            return false;
        }
        
        playerPoints.put(uuid, amount);
        pointManager.savePoints(uuid, amount);
        Log.debug("[AngstApi] 玩家 {} 点卷余额设置为: {}", player.getName().getString(), amount);
        return true;
    }
    
    /**
     * 增加玩家点卷
     * @param player 玩家
     * @param amount 金额
     * @param source 来源
     * @return 是否增加成功
     */
    public boolean addPoints(ServerPlayerEntity player, long amount, String source) {
        if (amount <= 0) {
            Log.warn("[AngstApi] 尝试增加非正点卷: {}", amount);
            return false;
        }
        
        // 触发点卷增加事件
        PointAddEvent event = new PointAddEvent(player, amount, source);
        EventBus.getInstance().post(event);
        
        if (event.isCancelled()) {
            return false;
        }
        
        UUID uuid = player.getUuid();
        long newPoints = getPoints(uuid) + amount;
        playerPoints.put(uuid, newPoints);
        pointManager.savePoints(uuid, newPoints);
        Log.debug("[AngstApi] 玩家 {} 增加点卷: {}, 来源: {}", player.getName().getString(), amount, source);
        return true;
    }
    
    /**
     * 减少玩家点卷
     * @param player 玩家
     * @param amount 金额
     * @param reason 原因
     * @return 是否减少成功
     */
    public boolean removePoints(ServerPlayerEntity player, long amount, String reason) {
        if (amount <= 0) {
            Log.warn("[AngstApi] 尝试减少非正点卷: {}", amount);
            return false;
        }
        
        UUID uuid = player.getUuid();
        long currentPoints = getPoints(uuid);
        
        if (currentPoints < amount) {
            Log.warn("[AngstApi] 玩家 {} 点卷不足: 当前 {}, 需要 {}", player.getName().getString(), currentPoints, amount);
            return false;
        }
        
        // 触发点卷减少事件
        PointRemoveEvent event = new PointRemoveEvent(player, amount, reason);
        EventBus.getInstance().post(event);
        
        if (event.isCancelled()) {
            return false;
        }
        
        long newPoints = currentPoints - amount;
        playerPoints.put(uuid, newPoints);
        pointManager.savePoints(uuid, newPoints);
        Log.debug("[AngstApi] 玩家 {} 减少点卷: {}, 原因: {}", player.getName().getString(), amount, reason);
        return true;
    }
    
    /**
     * 检查玩家是否有足够点卷
     * @param player 玩家
     * @param amount 金额
     * @return 是否有足够点卷
     */
    public boolean hasPoints(ServerPlayerEntity player, long amount) {
        return getPoints(player) >= amount;
    }
    
    /**
     * 兑换点卷码
     * @param player 玩家
     * @param code 兑换码
     * @return 是否兑换成功
     */
    public boolean redeemCode(ServerPlayerEntity player, String code) {
        RedeemCodeManager.RedeemResult result = redeemCodeManager.redeemCode(player, code);
        
        if (result.isSuccess()) {
            // 触发点卷兑换事件
            PointRedeemEvent event = new PointRedeemEvent(player, code, result.getAmount());
            EventBus.getInstance().post(event);
            
            if (!event.isCancelled()) {
                addPoints(player, result.getAmount(), "兑换码: " + code);
                Log.info("[AngstApi] 玩家 {} 兑换了点卷码 {}，获得 {} 点卷", player.getName().getString(), code, result.getAmount());
                return true;
            }
        }
        
        Log.warn("[AngstApi] 玩家 {} 兑换点卷码 {} 失败: {}", player.getName().getString(), code, result.getMessage());
        return false;
    }
    
    /**
     * 生成兑换码
     * @param amount 金额
     * @param uses 使用次数
     * @param expiryDays 过期天数
     * @return 兑换码
     */
    public String generateCode(long amount, int uses, int expiryDays) {
        String code = redeemCodeManager.generateCode(amount, uses, expiryDays);
        Log.info("[AngstApi] 生成了点卷兑换码: {}，金额: {}，使用次数: {}，过期天数: {}", code, amount, uses, expiryDays);
        return code;
    }
    
    /**
     * 重置玩家点卷
     * @param player 玩家
     * @return 是否重置成功
     */
    public boolean resetPoints(ServerPlayerEntity player) {
        return setPoints(player, 0);
    }
    
    /**
     * 获取点卷管理器
     * @return PointManager实例
     */
    public PointManager getPointManager() {
        return pointManager;
    }
    
    /**
     * 获取兑换码管理器
     * @return RedeemCodeManager实例
     */
    public RedeemCodeManager getRedeemCodeManager() {
        return redeemCodeManager;
    }
    
    /**
     * 加载玩家点卷
     * @param uuid 玩家UUID
     * @param points 点卷数量
     */
    public void loadPoints(UUID uuid, long points) {
        playerPoints.put(uuid, points);
    }
}
