package angst.angstapi.database.commands;

import angst.angstapi.Log;
import angst.angstapi.database.DatabaseManager;
import angst.angstapi.database.models.Player;
import angst.angstapi.database.models.PlayerDAO;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.UuidArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.time.LocalDateTime;

/**
 * 数据库测试命令
 * 用于测试数据库功能和手动写入数据
 */
public class DatabaseCommand {
    private static final PlayerDAO playerDAO = new PlayerDAO();
    
    /**
     * 注册数据库相关命令
     * @param dispatcher 命令调度器
     * @param registryAccess 命令注册表访问
     */
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher, CommandRegistryAccess registryAccess) {
        dispatcher.register(CommandManager.literal("database")
            .requires(source -> source.hasPermissionLevel(2))
            .then(CommandManager.literal("status")
                .executes(context -> executeStatus(context.getSource()))
            )
            .then(CommandManager.literal("test")
                .executes(context -> executeTest(context.getSource()))
            )
            .then(CommandManager.literal("save")
                .then(CommandManager.argument("player", StringArgumentType.string())
                    .executes(context -> executeSave(context.getSource(), StringArgumentType.getString(context, "player")))
                )
            )
            .then(CommandManager.literal("get")
                .then(CommandManager.argument("uuid", UuidArgumentType.uuid())
                    .executes(context -> executeGet(context.getSource(), UuidArgumentType.getUuid(context, "uuid")))
                )
            )
        );
    }
    
    /**
     * 执行数据库状态命令
     * @param source 命令源
     * @return 命令执行结果
     */
    private static int executeStatus(ServerCommandSource source) {
        if (DatabaseManager.getInstance().isEnabled()) {
            source.sendFeedback(() -> Text.literal("[AngstApi] 数据库状态: 已启用"), false);
            source.sendFeedback(() -> Text.literal("[AngstApi] 连接池状态: " + DatabaseManager.getInstance().getPoolStatus()), false);
        } else {
            source.sendFeedback(() -> Text.literal("[AngstApi] 数据库状态: 已禁用"), false);
        }
        return 1;
    }
    
    /**
     * 执行数据库测试命令
     * @param source 命令源
     * @return 命令执行结果
     */
    private static int executeTest(ServerCommandSource source) {
        if (!DatabaseManager.getInstance().isEnabled()) {
            source.sendFeedback(() -> Text.literal("[AngstApi] 数据库功能已禁用，无法测试"), false);
            return 0;
        }
        
        try {
            // 测试连接
            var connection = DatabaseManager.getInstance().getConnection();
            source.sendFeedback(() -> Text.literal("[AngstApi] 数据库连接测试成功"), false);
            connection.close();
            
            // 测试连接池状态
            source.sendFeedback(() -> Text.literal("[AngstApi] 连接池状态: " + DatabaseManager.getInstance().getPoolStatus()), false);
            
        } catch (Exception e) {
            source.sendFeedback(() -> Text.literal("[AngstApi] 数据库测试失败: " + e.getMessage()), false);
            Log.error("[AngstApi] 数据库测试失败: {}", e.getMessage());
            e.printStackTrace();
            return 0;
        }
        
        return 1;
    }
    
    /**
     * 执行保存玩家数据命令
     * @param source 命令源
     * @param playerName 玩家名称
     * @return 命令执行结果
     */
    private static int executeSave(ServerCommandSource source, String playerName) {
        if (!DatabaseManager.getInstance().isEnabled()) {
            source.sendFeedback(() -> Text.literal("[AngstApi] 数据库功能已禁用，无法保存数据"), false);
            return 0;
        }
        
        // 查找玩家
        ServerPlayerEntity foundPlayer = null;
        for (var serverPlayer : source.getServer().getPlayerManager().getPlayerList()) {
            if (serverPlayer.getName().getString().equals(playerName)) {
                foundPlayer = serverPlayer;
                break;
            }
        }
        
        if (foundPlayer == null) {
            source.sendFeedback(() -> Text.literal("[AngstApi] 玩家不存在: " + playerName), false);
            return 0;
        }
        
        final ServerPlayerEntity targetPlayer = foundPlayer;
        
        // 创建玩家数据
        Player playerData = new Player();
        playerData.setUuid(targetPlayer.getUuid());
        playerData.setUsername(targetPlayer.getName().getString());
        playerData.setFirstJoin(LocalDateTime.now());
        playerData.setLastJoin(LocalDateTime.now());
        playerData.setPlaytime(0);
        playerData.setDeaths(0);
        playerData.setKills(0);
        
        // 保存数据
        if (playerDAO.save(playerData)) {
            source.sendFeedback(() -> Text.literal("[AngstApi] 玩家数据保存成功: " + targetPlayer.getName().getString()), false);
            Log.info("[AngstApi] 手动保存玩家数据: {}", targetPlayer.getName().getString());
        } else {
            source.sendFeedback(() -> Text.literal("[AngstApi] 玩家数据保存失败: " + targetPlayer.getName().getString()), false);
        }
        
        return 1;
    }
    
    /**
     * 执行获取玩家数据命令
     * @param source 命令源
     * @param uuid 玩家UUID
     * @return 命令执行结果
     */
    private static int executeGet(ServerCommandSource source, java.util.UUID uuid) {
        if (!DatabaseManager.getInstance().isEnabled()) {
            source.sendFeedback(() -> Text.literal("[AngstApi] 数据库功能已禁用，无法获取数据"), false);
            return 0;
        }
        
        Player player = playerDAO.getByUuid(uuid);
        if (player != null) {
            source.sendFeedback(() -> Text.literal("[AngstApi] 玩家数据: "), false);
            source.sendFeedback(() -> Text.literal("  UUID: " + player.getUuid()), false);
            source.sendFeedback(() -> Text.literal("  名称: " + player.getUsername()), false);
            source.sendFeedback(() -> Text.literal("  首次加入: " + player.getFirstJoin()), false);
            source.sendFeedback(() -> Text.literal("  最后加入: " + player.getLastJoin()), false);
            source.sendFeedback(() -> Text.literal("  游戏时间: " + player.getPlaytime() + "ms"), false);
            source.sendFeedback(() -> Text.literal("  死亡次数: " + player.getDeaths()), false);
            source.sendFeedback(() -> Text.literal("  击杀次数: " + player.getKills()), false);
        } else {
            source.sendFeedback(() -> Text.literal("[AngstApi] 未找到玩家数据: " + uuid), false);
        }
        
        return 1;
    }
}
