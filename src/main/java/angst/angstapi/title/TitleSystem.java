package angst.angstapi.title;

import angst.angstapi.EventBus;
import angst.angstapi.Log;
import angst.angstapi.title.events.TitleEquipEvent;
import angst.angstapi.title.events.TitleUnequipEvent;
import angst.angstapi.utils.MessageUtils;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.*;
import net.minecraft.util.Formatting;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 称号系统
 * 支持自定义颜色和渐变效果
 */
public class TitleSystem {
    private static TitleSystem instance;
    private final Map<String, Title> titles = new ConcurrentHashMap<>();
    private final Map<UUID, Title> playerTitles = new ConcurrentHashMap<>();
    
    /**
     * 私有构造方法
     */
    private TitleSystem() {
        registerEvents();
    }
    
    /**
     * 获取称号系统实例
     * @return TitleSystem实例
     */
    public static TitleSystem getInstance() {
        if (instance == null) {
            instance = new TitleSystem();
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
        Log.info("[AngstApi] 称号系统初始化中...");
        Log.info("[AngstApi] 称号系统初始化完成");
    }
    
    /**
     * 服务器停止时调用
     * @param server Minecraft服务器实例
     */
    private void onServerStopping(MinecraftServer server) {
        Log.info("[AngstApi] 称号系统正在关闭...");
        titles.clear();
        playerTitles.clear();
        Log.info("[AngstApi] 称号系统已关闭");
    }
    
    /**
     * 创建称号
     * @param titleId 称号ID
     * @param name 称号名称
     * @param color 称号颜色
     * @return 称号对象
     */
    public Title createTitle(String titleId, String name, Formatting color) {
        Title title = new Title(titleId, name, color);
        titles.put(titleId, title);
        return title;
    }
    
    /**
     * 创建渐变称号
     * @param titleId 称号ID
     * @param name 称号名称
     * @param startColor 起始颜色
     * @param endColor 结束颜色
     * @return 称号对象
     */
    public Title createGradientTitle(String titleId, String name, int startColor, int endColor) {
        Title title = new Title(titleId, name, startColor, endColor);
        titles.put(titleId, title);
        return title;
    }
    
    /**
     * 注册称号
     * @param title 称号对象
     * @return 是否注册成功
     */
    public boolean registerTitle(Title title) {
        if (titles.containsKey(title.getId())) {
            Log.warn("[AngstApi] 称号ID {} 已存在", title.getId());
            return false;
        }
        titles.put(title.getId(), title);
        Log.info("[AngstApi] 称号 {} 注册成功", title.getId());
        return true;
    }
    
    /**
     * 获取称号
     * @param titleId 称号ID
     * @return 称号对象
     */
    public Title getTitle(String titleId) {
        return titles.get(titleId);
    }
    
    /**
     * 给予玩家称号
     * @param player 玩家
     * @param titleId 称号ID
     * @return 是否给予成功
     */
    public boolean giveTitle(ServerPlayerEntity player, String titleId) {
        Title title = titles.get(titleId);
        if (title == null) {
            Log.warn("[AngstApi] 称号 {} 不存在", titleId);
            return false;
        }
        playerTitles.put(player.getUuid(), title);
        Log.info("[AngstApi] 玩家 {} 获得称号 {}", player.getName().getString(), titleId);
        return true;
    }
    
    /**
     * 装备称号
     * @param player 玩家
     * @param titleId 称号ID
     * @return 是否装备成功
     */
    public boolean equipTitle(ServerPlayerEntity player, String titleId) {
        Title title = titles.get(titleId);
        if (title == null) {
            Log.warn("[AngstApi] 称号 {} 不存在", titleId);
            return false;
        }
        
        Title oldTitle = playerTitles.put(player.getUuid(), title);
        
        // 触发称号装备事件
        TitleEquipEvent event = new TitleEquipEvent(player, oldTitle, title);
        EventBus.getInstance().post(event);
        
        Log.info("[AngstApi] 玩家 {} 装备了称号 {}", player.getName().getString(), titleId);
        return true;
    }
    
    /**
     * 卸下称号
     * @param player 玩家
     * @return 是否卸下成功
     */
    public boolean unequipTitle(ServerPlayerEntity player) {
        Title oldTitle = playerTitles.remove(player.getUuid());
        if (oldTitle != null) {
            // 触发称号卸下事件
            TitleUnequipEvent event = new TitleUnequipEvent(player, oldTitle);
            EventBus.getInstance().post(event);
            
            Log.info("[AngstApi] 玩家 {} 卸下了称号 {}", player.getName().getString(), oldTitle.getId());
            return true;
        }
        return false;
    }
    
    /**
     * 获取玩家当前称号
     * @param player 玩家
     * @return 称号对象
     */
    public Title getPlayerTitle(ServerPlayerEntity player) {
        return playerTitles.get(player.getUuid());
    }
    
    /**
     * 获取玩家当前称号的显示文本
     * @param player 玩家
     * @return 称号显示文本
     */
    public Text getPlayerTitleText(ServerPlayerEntity player) {
        Title title = playerTitles.get(player.getUuid());
        if (title != null) {
            return title.getDisplayText();
        }
        return null;
    }
    
    /**
     * 称号类
     */
    public static class Title {
        private final String id;
        private final String name;
        private final Formatting color;
        private final int startColor;
        private final int endColor;
        private final boolean isGradient;
        
        /**
         * 普通称号构造方法
         * @param id 称号ID
         * @param name 称号名称
         * @param color 称号颜色
         */
        public Title(String id, String name, Formatting color) {
            this.id = id;
            this.name = name;
            this.color = color;
            this.startColor = 0;
            this.endColor = 0;
            this.isGradient = false;
        }
        
        /**
         * 渐变称号构造方法
         * @param id 称号ID
         * @param name 称号名称
         * @param startColor 起始颜色
         * @param endColor 结束颜色
         */
        public Title(String id, String name, int startColor, int endColor) {
            this.id = id;
            this.name = name;
            this.color = null;
            this.startColor = startColor;
            this.endColor = endColor;
            this.isGradient = true;
        }
        
        /**
         * 获取称号ID
         * @return 称号ID
         */
        public String getId() {
            return id;
        }
        
        /**
         * 获取称号名称
         * @return 称号名称
         */
        public String getName() {
            return name;
        }
        
        /**
         * 获取显示文本
         * @return 显示文本
         */
        public Text getDisplayText() {
            if (isGradient) {
                return createGradientText(name, startColor, endColor);
            } else {
                return MessageUtils.colored(name, color);
            }
        }
        
        /**
         * 创建渐变文本
         * @param text 文本内容
         * @param startColor 起始颜色
         * @param endColor 结束颜色
         * @return 渐变文本
         */
        private Text createGradientText(String text, int startColor, int endColor) {
            MutableText result = Text.empty();
            char[] chars = text.toCharArray();
            
            for (int i = 0; i < chars.length; i++) {
                float progress = (float) i / (chars.length - 1);
                int color = interpolateColor(startColor, endColor, progress);
                
                MutableText charText = Text.literal(String.valueOf(chars[i]))
                        .styled(style -> style.withColor(TextColor.fromRgb(color)));
                result.append(charText);
            }
            
            return result;
        }
        
        /**
         * 颜色插值
         * @param startColor 起始颜色
         * @param endColor 结束颜色
         * @param progress 进度
         * @return 插值后的颜色
         */
        private int interpolateColor(int startColor, int endColor, float progress) {
            int r1 = (startColor >> 16) & 0xFF;
            int g1 = (startColor >> 8) & 0xFF;
            int b1 = startColor & 0xFF;
            
            int r2 = (endColor >> 16) & 0xFF;
            int g2 = (endColor >> 8) & 0xFF;
            int b2 = endColor & 0xFF;
            
            int r = (int) (r1 + (r2 - r1) * progress);
            int g = (int) (g1 + (g2 - g1) * progress);
            int b = (int) (b1 + (b2 - b1) * progress);
            
            return (r << 16) | (g << 8) | b;
        }
    }
}
