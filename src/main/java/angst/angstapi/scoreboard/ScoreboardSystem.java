package angst.angstapi.scoreboard;

import angst.angstapi.scoreboard.events.ScoreboardSetEvent;

import angst.angstapi.utils.EventBus;
import angst.angstapi.utils.Log;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * 计分板系统
 * 负责管理所有计分板相关的功能，包括创建、更新和管理计分板
 */
public class ScoreboardSystem {
    private static ScoreboardSystem instance;
    private final Map<String, Scoreboard> scoreboards = new ConcurrentHashMap<>();
    private final Map<UUID, String> playerScoreboards = new ConcurrentHashMap<>();
    
    /**
     * 私有构造方法
     * 初始化计分板系统
     */
    private ScoreboardSystem() {
        registerEvents();
    }
    
    /**
     * 获取计分板系统实例（单例模式）
     * @return ScoreboardSystem实例
     */
    public static ScoreboardSystem getInstance() {
        if (instance == null) {
            instance = new ScoreboardSystem();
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
        Log.info("[AngstApi] 计分板系统初始化中...");
        Log.info("[AngstApi] 计分板系统初始化完成");
    }
    
    /**
     * 服务器停止时调用
     * @param server Minecraft服务器实例
     */
    private void onServerStopping(MinecraftServer server) {
        Log.info("[AngstApi] 计分板系统正在关闭...");
        scoreboards.clear();
        playerScoreboards.clear();
        Log.info("[AngstApi] 计分板系统已关闭");
    }
    
    /**
     * 创建计分板
     * @param scoreboardId 计分板ID
     * @param title 计分板标题
     * @return 计分板
     */
    public Scoreboard createScoreboard(String scoreboardId, String title) {
        if (scoreboards.containsKey(scoreboardId)) {
            Log.warn("[AngstApi] 计分板ID {} 已存在，将覆盖", scoreboardId);
        }
        
        Scoreboard scoreboard = new Scoreboard(scoreboardId, title);
        scoreboards.put(scoreboardId, scoreboard);
        Log.debug("[AngstApi] 计分板 {} 创建成功", scoreboardId);
        return scoreboard;
    }
    
    /**
     * 设置玩家计分板
     * @param player 玩家
     * @param scoreboardId 计分板ID
     * @return 是否设置成功
     */
    public boolean setPlayerScoreboard(PlayerEntity player, String scoreboardId) {
        Scoreboard scoreboard = scoreboards.get(scoreboardId);
        if (scoreboard == null) {
            Log.warn("[AngstApi] 计分板 {} 不存在", scoreboardId);
            return false;
        }
        
        playerScoreboards.put(player.getUuid(), scoreboardId);
        scoreboard.showToPlayer(player);
        
        // 触发计分板设置事件
        ScoreboardSetEvent event = new ScoreboardSetEvent(player, scoreboard);
        EventBus.getInstance().post(event);
        
        return true;
    }
    
    /**
     * 移除玩家计分板
     * @param player 玩家
     * @return 是否移除成功
     */
    public boolean removePlayerScoreboard(PlayerEntity player) {
        String scoreboardId = playerScoreboards.remove(player.getUuid());
        if (scoreboardId != null) {
            Scoreboard scoreboard = scoreboards.get(scoreboardId);
            if (scoreboard != null) {
                scoreboard.hideFromPlayer(player);
            }
            return true;
        }
        return false;
    }
    
    /**
     * 获取玩家当前计分板
     * @param player 玩家
     * @return 计分板
     */
    public Scoreboard getPlayerScoreboard(PlayerEntity player) {
        String scoreboardId = playerScoreboards.get(player.getUuid());
        if (scoreboardId != null) {
            return scoreboards.get(scoreboardId);
        }
        return null;
    }
    
    /**
     * 获取计分板
     * @param scoreboardId 计分板ID
     * @return 计分板
     */
    public Scoreboard getScoreboard(String scoreboardId) {
        return scoreboards.get(scoreboardId);
    }
    
    /**
     * 注册全局占位符
     * @param placeholder 占位符
     * @param supplier 供应器
     */
    public void registerPlaceholder(String placeholder, Supplier<String> supplier) {
        DynamicLine.registerGlobalPlaceholder(placeholder, supplier);
    }
    
    /**
     * 取消注册全局占位符
     * @param placeholder 占位符
     */
    public void unregisterPlaceholder(String placeholder) {
        DynamicLine.unregisterGlobalPlaceholder(placeholder);
    }
}