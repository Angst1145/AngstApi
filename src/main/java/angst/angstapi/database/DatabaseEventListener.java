package angst.angstapi.database;

import angst.angstapi.database.models.Player;
import angst.angstapi.database.models.PlayerDAO;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 数据库事件监听器
 * 负责监听服务器事件并管理数据库操作
 */
public class DatabaseEventListener {
    private static final PlayerDAO playerDAO = new PlayerDAO();
    private static final Map<ServerPlayerEntity, Long> playerJoinTimes = new HashMap<>();
    
    /**
     * 注册所有数据库相关事件监听器
     */
    public static void register() {
        // 服务器启动事件
        ServerLifecycleEvents.SERVER_STARTING.register(DatabaseEventListener::onServerStarting);
        
        // 服务器停止事件
        ServerLifecycleEvents.SERVER_STOPPING.register(DatabaseEventListener::onServerStopping);
        
        // 玩家连接事件
        ServerPlayConnectionEvents.JOIN.register(DatabaseEventListener::onPlayerJoin);
        
        // 玩家断开连接事件
        ServerPlayConnectionEvents.DISCONNECT.register(DatabaseEventListener::onPlayerLeave);
        
        // 服务器Tick事件（用于更新游戏时间）
        ServerTickEvents.END_SERVER_TICK.register(DatabaseEventListener::onServerTick);
    }
    
    /**
     * 服务器启动时的处理
     */
    private static void onServerStarting(MinecraftServer server) {
        DatabaseManager dbManager = DatabaseManager.getInstance();
        System.out.println("[AngstApi] 服务器启动，数据库状态: " + (dbManager.isConnected() ? "已连接" : "未连接"));
        if (dbManager.isConnected()) {
            System.out.println("[AngstApi] 连接池状态: " + dbManager.getPoolStatus());
        }
    }
    
    /**
     * 服务器停止时的处理
     */
    private static void onServerStopping(MinecraftServer server) {
        System.out.println("[AngstApi] 服务器停止，保存玩家数据...");
        
        // 保存所有在线玩家数据
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            savePlayerOnLeave(player);
        }
    }
    
    /**
     * 玩家加入时的处理
     */
    private static void onPlayerJoin(ServerPlayNetworkHandler handler, PacketSender sender, MinecraftServer server) {
        ServerPlayerEntity player = handler.getPlayer();
        
        if (DatabaseManager.getInstance().isConnected()) {
            System.out.println("[AngstApi] 玩家 " + player.getName().getString() + " 加入，保存数据...");
            
            // 保存玩家加入时间
            playerJoinTimes.put(player, System.currentTimeMillis());
            
            // 保存玩家数据
            Player playerData = new Player();
            playerData.setUuid(player.getUuid());
            playerData.setUsername(player.getName().getString());
            playerData.setFirstJoin(LocalDateTime.now());
            playerData.setLastJoin(LocalDateTime.now());
            playerData.setPlaytime(0);
            playerData.setDeaths(0);
            playerData.setKills(0);
            
            if (playerDAO.save(playerData)) {
                System.out.println("[AngstApi] 玩家 " + player.getName().getString() + " 数据保存成功");
            }
        }
    }
    
    /**
     * 玩家离开时的处理
     */
    private static void onPlayerLeave(ServerPlayNetworkHandler handler, MinecraftServer server) {
        ServerPlayerEntity player = handler.getPlayer();
        savePlayerOnLeave(player);
    }
    
    /**
     * 保存玩家离开时的数据
     */
    private static void savePlayerOnLeave(ServerPlayerEntity player) {
        if (DatabaseManager.getInstance().isConnected()) {
            // 计算游戏时间
            if (playerJoinTimes.containsKey(player)) {
                long joinTime = playerJoinTimes.get(player);
                long playtime = System.currentTimeMillis() - joinTime;
                
                playerDAO.addPlaytime(player.getUuid(), playtime);
                playerJoinTimes.remove(player);
            }
            
            // 更新最后加入时间
            playerDAO.updateLastJoin(player.getUuid());
        }
    }
    
    /**
     * 服务器Tick事件处理
     */
    private static void onServerTick(MinecraftServer server) {
        // 每6000tick（5分钟）保存一次所有在线玩家数据
        if (server.getTicks() % 6000 == 0 && DatabaseManager.getInstance().isConnected()) {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                playerDAO.updateLastJoin(player.getUuid());
            }
        }
    }
    
    /**
     * 手动保存玩家数据
     */
    public static boolean savePlayerData(java.util.UUID uuid, String username) {
        if (!DatabaseManager.getInstance().isConnected()) {
            return false;
        }
        
        Player playerData = new Player();
        playerData.setUuid(uuid);
        playerData.setUsername(username);
        playerData.setFirstJoin(LocalDateTime.now());
        playerData.setLastJoin(LocalDateTime.now());
        playerData.setPlaytime(0);
        playerData.setDeaths(0);
        playerData.setKills(0);
        
        return playerDAO.save(playerData);
    }
    
    /**
     * 手动更新玩家最后加入时间
     */
    public static boolean updatePlayerLastJoin(java.util.UUID uuid) {
        if (!DatabaseManager.getInstance().isConnected()) {
            return false;
        }
        return playerDAO.updateLastJoin(uuid);
    }
}
