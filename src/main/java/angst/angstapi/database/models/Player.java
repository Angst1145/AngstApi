package angst.angstapi.database.models;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 玩家数据模型
 * 对应数据库中的players表
 */
public class Player {
    private UUID uuid;
    private String username;
    private LocalDateTime firstJoin;
    private LocalDateTime lastJoin;
    private long playtime;
    private int deaths;
    private int kills;
    
    /**
     * 构造方法
     */
    public Player() {
    }
    
    /**
     * 构造方法
     * @param uuid 玩家UUID
     * @param username 玩家名称
     */
    public Player(UUID uuid, String username) {
        this.uuid = uuid;
        this.username = username;
        this.firstJoin = LocalDateTime.now();
        this.lastJoin = LocalDateTime.now();
        this.playtime = 0;
        this.deaths = 0;
        this.kills = 0;
    }
    
    /**
     * 获取玩家UUID
     * @return 玩家UUID
     */
    public UUID getUuid() {
        return uuid;
    }
    
    /**
     * 设置玩家UUID
     * @param uuid 玩家UUID
     */
    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }
    
    /**
     * 获取玩家名称
     * @return 玩家名称
     */
    public String getUsername() {
        return username;
    }
    
    /**
     * 设置玩家名称
     * @param username 玩家名称
     */
    public void setUsername(String username) {
        this.username = username;
    }
    
    /**
     * 获取首次加入时间
     * @return 首次加入时间
     */
    public LocalDateTime getFirstJoin() {
        return firstJoin;
    }
    
    /**
     * 设置首次加入时间
     * @param firstJoin 首次加入时间
     */
    public void setFirstJoin(LocalDateTime firstJoin) {
        this.firstJoin = firstJoin;
    }
    
    /**
     * 获取最后加入时间
     * @return 最后加入时间
     */
    public LocalDateTime getLastJoin() {
        return lastJoin;
    }
    
    /**
     * 设置最后加入时间
     * @param lastJoin 最后加入时间
     */
    public void setLastJoin(LocalDateTime lastJoin) {
        this.lastJoin = lastJoin;
    }
    
    /**
     * 获取游戏时间
     * @return 游戏时间（毫秒）
     */
    public long getPlaytime() {
        return playtime;
    }
    
    /**
     * 设置游戏时间
     * @param playtime 游戏时间（毫秒）
     */
    public void setPlaytime(long playtime) {
        this.playtime = playtime;
    }
    
    /**
     * 获取死亡次数
     * @return 死亡次数
     */
    public int getDeaths() {
        return deaths;
    }
    
    /**
     * 设置死亡次数
     * @param deaths 死亡次数
     */
    public void setDeaths(int deaths) {
        this.deaths = deaths;
    }
    
    /**
     * 获取击杀次数
     * @return 击杀次数
     */
    public int getKills() {
        return kills;
    }
    
    /**
     * 设置击杀次数
     * @param kills 击杀次数
     */
    public void setKills(int kills) {
        this.kills = kills;
    }
    
    /**
     * 增加游戏时间
     * @param time 增加的时间（毫秒）
     */
    public void addPlaytime(long time) {
        this.playtime += time;
    }
    
    /**
     * 增加死亡次数
     */
    public void addDeath() {
        this.deaths++;
    }
    
    /**
     * 增加击杀次数
     */
    public void addKill() {
        this.kills++;
    }
}
