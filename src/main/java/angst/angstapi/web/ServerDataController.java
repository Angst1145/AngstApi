package angst.angstapi.web;

import angst.angstapi.coin.CoinSystem;
import angst.angstapi.database.DatabaseManager;
import angst.angstapi.database.models.Player;
import angst.angstapi.database.models.PlayerDAO;
import angst.angstapi.points.PointSystem;
import angst.angstapi.scoreboard.ScoreboardSystem;
import angst.angstapi.tab.TabSystem;
import angst.angstapi.title.TitleSystem;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class ServerDataController {
    private static MinecraftServer server;

    // 设置服务器实例（通过事件监听器调用）
    public static void setServer(MinecraftServer minecraftServer) {
        server = minecraftServer;
    }

    public static Map<String, Object> getServerData() {
        Map<String, Object> data = new HashMap<>();
        
        if (server != null) {
            data.put("onlinePlayers", server.getCurrentPlayerCount());
            data.put("maxPlayers", server.getMaxPlayerCount());
            data.put("version", "Minecraft Server"); // 使用固定值
            data.put("motd", "AngstApi Server"); // 使用固定值
        }
        
        // 添加数据库信息
        data.put("databaseConnected", DatabaseManager.getInstance().isConnected());
        
        return data;
    }

    public static List<Map<String, Object>> getPlayers() {
        if (server != null) {
            return server.getPlayerManager().getPlayerList().stream()
                    .map(player -> {
                        Map<String, Object> playerData = new HashMap<>();
                        playerData.put("name", player.getName().getString());
                        playerData.put("uuid", player.getUuid().toString());
                        playerData.put("health", player.getHealth());
                        playerData.put("food", player.getHungerManager().getFoodLevel());
                        playerData.put("level", player.experienceLevel);
                        playerData.put("dimension", player.getWorld().getRegistryKey().getValue().toString());
                        playerData.put("pos", Map.of(
                                "x", player.getX(),
                                "y", player.getY(),
                                "z", player.getZ()
                        ));
                        return playerData;
                    })
                    .collect(Collectors.toList());
        }
        return List.of();
    }

    public static List<Map<String, Object>> getPlayerStats() {
        List<Map<String, Object>> statsList = new ArrayList<>();
        
        if (!DatabaseManager.getInstance().isEnabled()) {
            return statsList;
        }
        
        try (Connection connection = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = connection.prepareStatement("SELECT * FROM players");
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Map<String, Object> stats = new HashMap<>();
                stats.put("uuid", rs.getString("uuid"));
                stats.put("name", rs.getString("username"));
                stats.put("playtime", rs.getLong("playtime"));
                stats.put("deaths", rs.getInt("deaths"));
                stats.put("kills", rs.getInt("kills"));
                statsList.add(stats);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return statsList;
    }

    // 金币系统数据
    public static Map<String, Object> getCoinData() {
        Map<String, Object> data = new HashMap<>();
        CoinSystem coinSystem = CoinSystem.getInstance();
        
        // 获取在线玩家的金币数据
        List<Map<String, Object>> playerCoins = new ArrayList<>();
        if (server != null) {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                Map<String, Object> playerData = new HashMap<>();
                playerData.put("name", player.getName().getString());
                playerData.put("uuid", player.getUuid().toString());
                playerData.put("balance", coinSystem.getBalance(player));
                playerCoins.add(playerData);
            }
        }
        
        data.put("players", playerCoins);
        data.put("systemEnabled", true);
        
        return data;
    }

    // 点卷系统数据
    public static Map<String, Object> getPointData() {
        Map<String, Object> data = new HashMap<>();
        PointSystem pointSystem = PointSystem.getInstance();
        
        // 获取在线玩家的点卷数据
        List<Map<String, Object>> playerPoints = new ArrayList<>();
        if (server != null) {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                Map<String, Object> playerData = new HashMap<>();
                playerData.put("name", player.getName().getString());
                playerData.put("uuid", player.getUuid().toString());
                playerData.put("points", pointSystem.getPoints(player));
                playerPoints.add(playerData);
            }
        }
        
        data.put("players", playerPoints);
        data.put("systemEnabled", true);
        
        return data;
    }

    // 计分板系统数据
    public static Map<String, Object> getScoreboardData() {
        Map<String, Object> data = new HashMap<>();
        ScoreboardSystem scoreboardSystem = ScoreboardSystem.getInstance();
        
        // 这里需要根据实际的ScoreboardSystem实现来获取数据
        data.put("scoreboards", new ArrayList<>());
        data.put("systemEnabled", true);
        
        return data;
    }

    // Tab系统数据
    public static Map<String, Object> getTabData() {
        Map<String, Object> data = new HashMap<>();
        TabSystem tabSystem = TabSystem.getInstance();
        
        // 这里需要根据实际的TabSystem实现来获取数据
        data.put("tabLists", new ArrayList<>());
        data.put("systemEnabled", true);
        
        return data;
    }

    // 称号系统数据
    public static Map<String, Object> getTitleData() {
        Map<String, Object> data = new HashMap<>();
        TitleSystem titleSystem = TitleSystem.getInstance();
        
        // 这里需要根据实际的TitleSystem实现来获取数据
        data.put("titles", new ArrayList<>());
        data.put("systemEnabled", true);
        
        return data;
    }

    // 数据库状态数据
    public static Map<String, Object> getDatabaseStatus() {
        Map<String, Object> data = new HashMap<>();
        DatabaseManager dbManager = DatabaseManager.getInstance();
        
        data.put("enabled", dbManager.isEnabled());
        data.put("connected", dbManager.isConnected());
        data.put("poolStatus", dbManager.getPoolStatus());
        data.put("lastError", dbManager.getLastError());
        
        return data;
    }

    // 数据库表数据
    public static List<Map<String, Object>> getDatabaseTables() {
        List<Map<String, Object>> tables = new ArrayList<>();
        
        if (!DatabaseManager.getInstance().isEnabled()) {
            return tables;
        }
        
        try (Connection connection = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = connection.prepareStatement("SHOW TABLES");
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                String tableName = rs.getString(1);
                Map<String, Object> tableData = new HashMap<>();
                tableData.put("name", tableName);
                tableData.put("rows", 0); // 简化处理
                tableData.put("size", "0 KB"); // 简化处理
                tables.add(tableData);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return tables;
    }
}
