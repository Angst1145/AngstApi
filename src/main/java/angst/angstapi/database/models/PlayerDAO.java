package angst.angstapi.database.models;

import angst.angstapi.Log;
import angst.angstapi.database.DatabaseManager;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 玩家数据访问对象
 * 负责玩家数据的数据库操作
 */
public class PlayerDAO {
    /**
     * 保存玩家数据
     * @param player 玩家对象
     * @return 是否保存成功
     */
    public boolean save(Player player) {
        if (!DatabaseManager.getInstance().isEnabled()) {
            return false;
        }
        
        String sql = "INSERT INTO players (uuid, username, first_join, last_join, playtime, deaths, kills) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE " +
                     "username = ?, last_join = ?, playtime = ?, deaths = ?, kills = ?";
        
        try (Connection connection = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            // 设置参数
            stmt.setString(1, player.getUuid().toString());
            stmt.setString(2, player.getUsername());
            stmt.setTimestamp(3, Timestamp.valueOf(player.getFirstJoin()));
            stmt.setTimestamp(4, Timestamp.valueOf(player.getLastJoin()));
            stmt.setLong(5, player.getPlaytime());
            stmt.setInt(6, player.getDeaths());
            stmt.setInt(7, player.getKills());
            
            // 更新参数
            stmt.setString(8, player.getUsername());
            stmt.setTimestamp(9, Timestamp.valueOf(player.getLastJoin()));
            stmt.setLong(10, player.getPlaytime());
            stmt.setInt(11, player.getDeaths());
            stmt.setInt(12, player.getKills());
            
            stmt.executeUpdate();
            return true;
            
        } catch (SQLException e) {
            Log.error("[AngstApi] 保存玩家数据失败: {}", e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * 根据UUID获取玩家数据
     * @param uuid 玩家UUID
     * @return 玩家对象
     */
    public Player getByUuid(UUID uuid) {
        if (!DatabaseManager.getInstance().isEnabled()) {
            return null;
        }
        
        String sql = "SELECT * FROM players WHERE uuid = ?";
        
        try (Connection connection = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setString(1, uuid.toString());
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Player player = new Player();
                    player.setUuid(UUID.fromString(rs.getString("uuid")));
                    player.setUsername(rs.getString("username"));
                    player.setFirstJoin(rs.getTimestamp("first_join").toLocalDateTime());
                    player.setLastJoin(rs.getTimestamp("last_join").toLocalDateTime());
                    player.setPlaytime(rs.getLong("playtime"));
                    player.setDeaths(rs.getInt("deaths"));
                    player.setKills(rs.getInt("kills"));
                    return player;
                }
            }
            
        } catch (SQLException e) {
            Log.error("[AngstApi] 获取玩家数据失败: {}", e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * 根据用户名获取玩家数据
     * @param username 玩家名称
     * @return 玩家对象
     */
    public Player getByUsername(String username) {
        if (!DatabaseManager.getInstance().isEnabled()) {
            return null;
        }
        
        String sql = "SELECT * FROM players WHERE username = ?";
        
        try (Connection connection = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Player player = new Player();
                    player.setUuid(UUID.fromString(rs.getString("uuid")));
                    player.setUsername(rs.getString("username"));
                    player.setFirstJoin(rs.getTimestamp("first_join").toLocalDateTime());
                    player.setLastJoin(rs.getTimestamp("last_join").toLocalDateTime());
                    player.setPlaytime(rs.getLong("playtime"));
                    player.setDeaths(rs.getInt("deaths"));
                    player.setKills(rs.getInt("kills"));
                    return player;
                }
            }
            
        } catch (SQLException e) {
            Log.error("[AngstApi] 获取玩家数据失败: {}", e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * 更新玩家最后加入时间
     * @param uuid 玩家UUID
     * @return 是否更新成功
     */
    public boolean updateLastJoin(UUID uuid) {
        if (!DatabaseManager.getInstance().isEnabled()) {
            return false;
        }
        
        String sql = "UPDATE players SET last_join = ? WHERE uuid = ?";
        
        try (Connection connection = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setString(2, uuid.toString());
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            Log.error("[AngstApi] 更新玩家最后加入时间失败: {}", e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * 增加玩家游戏时间
     * @param uuid 玩家UUID
     * @param time 增加的时间（毫秒）
     * @return 是否更新成功
     */
    public boolean addPlaytime(UUID uuid, long time) {
        if (!DatabaseManager.getInstance().isEnabled()) {
            return false;
        }
        
        String sql = "UPDATE players SET playtime = playtime + ? WHERE uuid = ?";
        
        try (Connection connection = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setLong(1, time);
            stmt.setString(2, uuid.toString());
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            Log.error("[AngstApi] 增加玩家游戏时间失败: {}", e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * 增加玩家死亡次数
     * @param uuid 玩家UUID
     * @return 是否更新成功
     */
    public boolean addDeath(UUID uuid) {
        if (!DatabaseManager.getInstance().isEnabled()) {
            return false;
        }
        
        String sql = "UPDATE players SET deaths = deaths + 1 WHERE uuid = ?";
        
        try (Connection connection = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setString(1, uuid.toString());
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            Log.error("[AngstApi] 增加玩家死亡次数失败: {}", e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * 增加玩家击杀次数
     * @param uuid 玩家UUID
     * @return 是否更新成功
     */
    public boolean addKill(UUID uuid) {
        if (!DatabaseManager.getInstance().isEnabled()) {
            return false;
        }
        
        String sql = "UPDATE players SET kills = kills + 1 WHERE uuid = ?";
        
        try (Connection connection = DatabaseManager.getInstance().getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setString(1, uuid.toString());
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            Log.error("[AngstApi] 增加玩家击杀次数失败: {}", e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
