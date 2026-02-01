package angst.angstapi.scoreboard;

import angst.angstapi.EventBus;
import angst.angstapi.scoreboard.events.LineUpdateEvent;


import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ServerScoreboard;

import net.minecraft.text.Text;


import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * 计分板类
 * 负责单个计分板的具体实现，包括创建目标、添加行、显示给玩家等功能
 */
public class Scoreboard {
    private final String id;
    private String title;
    private final List<String> lines = new ArrayList<>();
    private final List<DynamicLine> dynamicLines = new ArrayList<>();
    private ScoreboardObjective objective;
    private final List<UUID> viewers = new ArrayList<>();
    
    /**
     * 构造方法
     * @param id 计分板ID
     * @param title 计分板标题
     */
    public Scoreboard(String id, String title) {
        this.id = id;
        this.title = title;
    }
    
    /**
     * 获取计分板ID
     * @return 计分板ID
     */
    public String getId() {
        return id;
    }
    
    /**
     * 获取计分板标题
     * @return 计分板标题
     */
    public String getTitle() {
        return title;
    }
    
    /**
     * 更新计分板标题
     * @param title 新标题
     * @return 是否更新成功
     */
    public boolean updateTitle(String title) {
        this.title = title;
        if (objective != null) {
            objective.setDisplayName(Text.of(title));
        }
        return true;
    }
    
    /**
     * 添加显示行
     * @param line 行内容
     * @param position 位置
     * @return 是否添加成功
     */
    public boolean addLine(String line, int position) {
        if (position >= 0 && position <= lines.size()) {
            lines.add(position, line);
            updateScoreboard();
            return true;
        }
        return false;
    }
    
    /**
     * 添加显示行到末尾
     * @param line 行内容
     * @return 是否添加成功
     */
    public boolean addLine(String line) {
        lines.add(line);
        updateScoreboard();
        return true;
    }
    
    /**
     * 更新显示行
     * @param position 位置
     * @param newLine 新内容
     * @return 是否更新成功
     */
    public boolean updateLine(int position, String newLine) {
        if (position >= 0 && position < lines.size()) {
            String oldLine = lines.get(position);
            lines.set(position, newLine);
            
            // 触发行更新事件
            LineUpdateEvent event = new LineUpdateEvent(this, position, oldLine, newLine);
            EventBus.getInstance().post(event);
            
            updateScoreboard();
            return true;
        }
        return false;
    }
    
    /**
     * 移除显示行
     * @param position 位置
     * @return 是否移除成功
     */
    public boolean removeLine(int position) {
        if (position >= 0 && position < lines.size()) {
            lines.remove(position);
            updateScoreboard();
            return true;
        }
        return false;
    }
    
    /**
     * 添加动态行
     * @param placeholder 占位符
     * @param supplier 供应器
     * @return 是否添加成功
     */
    public boolean addDynamicLine(String placeholder, Supplier<String> supplier) {
        DynamicLine dynamicLine = new DynamicLine(placeholder, supplier);
        dynamicLines.add(dynamicLine);
        return true;
    }
    
    /**
     * 设置更新间隔
     * @param interval 间隔（毫秒）
     * @return 是否设置成功
     */
    public boolean setUpdateInterval(long interval) {
        if (interval > 0) {
            // 暂时跳过实现
            return true;
        }
        return false;
    }
    
    /**
     * 显示给玩家
     * @param player 玩家
     */
    public void showToPlayer(PlayerEntity player) {
        MinecraftServer server = player.getServer();
        if (server == null) return;
        
        ServerScoreboard scoreboard = server.getScoreboard();
        
        // 创建或获取目标
        if (objective == null) {
            // 暂时跳过目标创建，直接返回
            return;
        }
        
        // 设置显示位置
        scoreboard.setObjectiveSlot(net.minecraft.scoreboard.ScoreboardDisplaySlot.SIDEBAR, objective);
        
        // 添加到观众列表
        viewers.add(player.getUuid());
        
        // 更新计分板
        updateScoreboard();
    }
    
    /**
     * 从玩家隐藏
     * @param player 玩家
     */
    public void hideFromPlayer(PlayerEntity player) {
        MinecraftServer server = player.getServer();
        if (server == null) return;
        
        ServerScoreboard scoreboard = server.getScoreboard();
        scoreboard.setObjectiveSlot(net.minecraft.scoreboard.ScoreboardDisplaySlot.SIDEBAR, null);
        viewers.remove(player.getUuid());
    }
    
    /**
     * 更新计分板
     */
    public void updateScoreboard() {
        if (objective == null) return;
        
        // 从第一个观众获取服务器实例
        if (viewers.isEmpty()) return;
        
        // 暂时跳过实现，直接返回
        // 后续需要实现正确的服务器获取和计分板更新逻辑
    }
    
    /**
     * 获取计分板大小
     * @return 行数
     */
    public int getSize() {
        return lines.size();
    }
    
    /**
     * 清空计分板
     */
    public void clear() {
        lines.clear();
        dynamicLines.clear();
        updateScoreboard();
    }
    
    /**
     * 获取观众列表
     * @return 观众UUID列表
     */
    public List<UUID> getViewers() {
        return new ArrayList<>(viewers);
    }
}