package angst.angstapi.tab;

import angst.angstapi.tab.events.TabListSetEvent;

import angst.angstapi.tab.events.PlayerFormatEvent;
import angst.angstapi.utils.EventBus;
import angst.angstapi.utils.Log;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;


import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import net.minecraft.scoreboard.AbstractTeam;
import net.minecraft.scoreboard.ServerScoreboard;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Tab系统
 * 负责管理所有Tab相关的功能，包括创建、更新和管理Tab列表
 */
public class TabSystem {
    private static TabSystem instance;
    private final Map<String, TabList> tabLists = new ConcurrentHashMap<>();
    private final Map<UUID, String> playerTabLists = new ConcurrentHashMap<>();
    private final Map<UUID, PlayerFormat> playerFormats = new ConcurrentHashMap<>();
    
    /**
     * 私有构造方法
     * 初始化Tab系统
     */
    private TabSystem() {
        registerEvents();
    }
    
    /**
     * 获取Tab系统实例（单例模式）
     * @return TabSystem实例
     */
    public static TabSystem getInstance() {
        if (instance == null) {
            instance = new TabSystem();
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
        Log.info("[AngstApi] Tab系统初始化中...");
        Log.info("[AngstApi] Tab系统初始化完成");
    }
    
    /**
     * 服务器停止时调用
     * @param server Minecraft服务器实例
     */
    private void onServerStopping(MinecraftServer server) {
        Log.info("[AngstApi] Tab系统正在关闭...");
        tabLists.clear();
        playerTabLists.clear();
        playerFormats.clear();
        Log.info("[AngstApi] Tab系统已关闭");
    }
    
    /**
     * 创建Tab列表
     * @param tabId Tab列表ID
     * @param header 头部内容
     * @param footer 底部内容
     * @return Tab列表
     */
    public TabList createTabList(String tabId, String header, String footer) {
        if (tabLists.containsKey(tabId)) {
            Log.warn("[AngstApi] Tab列表ID {} 已存在，将覆盖", tabId);
        }
        
        TabList tabList = new TabList(tabId, header, footer);
        tabLists.put(tabId, tabList);
        Log.debug("[AngstApi] Tab列表 {} 创建成功", tabId);
        return tabList;
    }
    
    /**
     * 设置玩家Tab列表
     * @param player 玩家
     * @param tabId Tab列表ID
     * @return 是否设置成功
     */
    public boolean setPlayerTabList(PlayerEntity player, String tabId) {
        TabList tabList = tabLists.get(tabId);
        if (tabList == null) {
            Log.warn("[AngstApi] Tab列表 {} 不存在", tabId);
            return false;
        }
        
        playerTabLists.put(player.getUuid(), tabId);
        tabList.showToPlayer(player);
        
        // 触发Tab列表设置事件
        TabListSetEvent event = new TabListSetEvent(player, tabList);
        EventBus.getInstance().post(event);
        
        return true;
    }
    
    /**
     * 获取玩家当前Tab列表
     * @param player 玩家
     * @return Tab列表
     */
    public TabList getPlayerTabList(PlayerEntity player) {
        String tabId = playerTabLists.get(player.getUuid());
        if (tabId != null) {
            return tabLists.get(tabId);
        }
        return null;
    }
    
    /**
     * 获取Tab列表
     * @param tabId Tab列表ID
     * @return Tab列表
     */
    public TabList getTabList(String tabId) {
        return tabLists.get(tabId);
    }
    
    /**
     * 设置玩家格式
     * @param player 玩家
     * @param prefix 前缀
     * @param suffix 后缀
     * @param color 颜色
     * @return 是否设置成功
     */
    public boolean setPlayerFormat(PlayerEntity player, String prefix, String suffix, Formatting color) {
        PlayerFormat format = new PlayerFormat(prefix, suffix, color);
        playerFormats.put(player.getUuid(), format);
        updatePlayerTab(player);
        
        // 触发玩家格式事件
        PlayerFormatEvent event = new PlayerFormatEvent(player, null, format);
        EventBus.getInstance().post(event);
        
        return true;
    }
    
    /**
     * 更新玩家Tab显示
     * @param player 玩家
     * @return 是否更新成功
     */
    public boolean updatePlayerTab(PlayerEntity player) {
        if (!(player instanceof ServerPlayerEntity)) {
            return false;
        }
        
        PlayerFormat format = playerFormats.get(player.getUuid());
        if (format == null) {
            return false;
        }
        
        // 使用团队来设置玩家格式
        MinecraftServer server = player.getServer();
        if (server == null) {
            return false;
        }
        
        ServerScoreboard scoreboard = server.getScoreboard();
        String teamName = "angstapi_tab_" + player.getUuid().toString().substring(0, 8);
        
        AbstractTeam team = scoreboard.getTeam(teamName);
        if (team == null) {
            team = scoreboard.addTeam(teamName);
        }
        
        // 暂时注释掉团队属性设置，需要使用正确的方法
        // 后续需要实现正确的团队属性设置
        
        if (!team.getPlayerList().contains(player.getName().getString())) {
            team.getPlayerList().add(player.getName().getString());
        }
        
        // 发送玩家列表更新包
        // 暂时注释掉，需要使用正确的构造方法
        // PlayerListS2CPacket packet = new PlayerListS2CPacket(PlayerListS2CPacket.Action.UPDATE_DISPLAY_NAME, serverPlayer);
        // serverPlayer.networkHandler.sendPacket(packet);
        
        return true;
    }
    
    /**
     * 注册Tab占位符
     * @param placeholder 占位符
     * @param supplier 供应器
     */
    public void registerTabPlaceholder(String placeholder, Supplier<String> supplier) {
        // 这里可以实现全局占位符注册
    }
    
    /**
     * 发送Tab头部和底部
     * @param player 玩家
     * @param header 头部
     * @param footer 底部
     */
    public void sendTabHeaderAndFooter(PlayerEntity player, Text header, Text footer) {
        if (player instanceof ServerPlayerEntity) {
            // 这里需要实现发送Tab头部和底部的数据包
            // Fabric API 提供了相应的方法
        }
    }
    
    /**
     * Tab列表类
     * 表示一个完整的Tab列表配置
     */
    public class TabList {
        private final String id;
        private String header;
        private String footer;
        private final Map<String, Supplier<String>> placeholders = new HashMap<>();
        
        /**
         * 构造方法
         * @param id Tab列表ID
         * @param header 头部内容
         * @param footer 底部内容
         */
        public TabList(String id, String header, String footer) {
            this.id = id;
            this.header = header;
            this.footer = footer;
        }
        
        /**
         * 获取Tab列表ID
         * @return Tab列表ID
         */
        public String getId() {
            return id;
        }
        
        /**
         * 获取头部内容
         * @return 头部内容
         */
        public String getHeader() {
            return header;
        }
        
        /**
         * 设置头部内容
         * @param header 新的头部内容
         * @return Tab列表
         */
        public TabList setHeader(String header) {
            this.header = header;
            return this;
        }
        
        /**
         * 获取底部内容
         * @return 底部内容
         */
        public String getFooter() {
            return footer;
        }
        
        /**
         * 设置底部内容
         * @param footer 新的底部内容
         * @return Tab列表
         */
        public TabList setFooter(String footer) {
            this.footer = footer;
            return this;
        }
        
        /**
         * 注册占位符
         * @param placeholder 占位符
         * @param supplier 供应器
         * @return Tab列表
         */
        public TabList registerPlaceholder(String placeholder, Supplier<String> supplier) {
            placeholders.put(placeholder, supplier);
            return this;
        }
        
        /**
         * 显示给玩家
         * @param player 玩家
         */
        public void showToPlayer(PlayerEntity player) {
            if (player instanceof ServerPlayerEntity) {
                String processedHeader = processPlaceholders(header, player);
                String processedFooter = processPlaceholders(footer, player);
                sendTabHeaderAndFooter(player, Text.of(processedHeader), Text.of(processedFooter));
            }
        }
        
        /**
         * 处理占位符
         * @param text 原始文本
         * @param player 玩家
         * @return 处理后的文本
         */
        private String processPlaceholders(String text, PlayerEntity player) {
            String result = text;
            for (Map.Entry<String, Supplier<String>> entry : placeholders.entrySet()) {
                result = result.replace(entry.getKey(), entry.getValue().get());
            }
            return result;
        }
    }
    
    /**
     * 玩家格式类
     * 表示玩家在Tab列表中的显示格式
     */
    public class PlayerFormat {
        private final String prefix;
        private final String suffix;
        private final Formatting color;
        
        /**
         * 构造方法
         * @param prefix 前缀
         * @param suffix 后缀
         * @param color 颜色
         */
        public PlayerFormat(String prefix, String suffix, Formatting color) {
            this.prefix = prefix;
            this.suffix = suffix;
            this.color = color;
        }
        
        /**
         * 获取前缀
         * @return 前缀
         */
        public String getPrefix() {
            return prefix;
        }
        
        /**
         * 获取后缀
         * @return 后缀
         */
        public String getSuffix() {
            return suffix;
        }
        
        /**
         * 获取颜色
         * @return 颜色
         */
        public Formatting getColor() {
            return color;
        }
    }
}