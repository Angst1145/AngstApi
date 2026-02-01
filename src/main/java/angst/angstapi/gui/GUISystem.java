package angst.angstapi.gui;

import angst.angstapi.gui.events.MenuOpenEvent;
import angst.angstapi.gui.events.MenuCloseEvent;

import angst.angstapi.utils.EventBus;
import angst.angstapi.utils.Log;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;

import net.minecraft.screen.ScreenHandlerType;

import net.minecraft.item.ItemStack;


import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * GUI系统
 * 负责管理所有GUI相关的功能，包括菜单创建、管理和事件处理
 */
public class GUISystem {
    private static GUISystem instance;
    private final Map<String, Menu> menus = new HashMap<>();
    private final Map<UUID, Menu> openMenus = new HashMap<>();
    private final IconRegistry iconRegistry;
    
    /**
     * 私有构造方法
     * 初始化图标注册表
     */
    private GUISystem() {
        this.iconRegistry = new IconRegistry();
        registerEvents();
    }
    
    /**
     * 获取GUI系统实例（单例模式）
     * @return GUISystem实例
     */
    public static GUISystem getInstance() {
        if (instance == null) {
            instance = new GUISystem();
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
        Log.info("[AngstApi] GUI系统初始化中...");
        iconRegistry.initialize();
        Log.info("[AngstApi] GUI系统初始化完成");
    }
    
    /**
     * 服务器停止时调用
     * @param server Minecraft服务器实例
     */
    private void onServerStopping(MinecraftServer server) {
        Log.info("[AngstApi] GUI系统正在关闭...");
        menus.clear();
        openMenus.clear();
        Log.info("[AngstApi] GUI系统已关闭");
    }
    
    /**
     * 创建菜单
     * @param menuId 菜单ID
     * @param title 菜单标题
     * @param size 菜单大小 (9, 18, 27, 36, 45, 54)
     * @return 菜单构建器
     */
    public MenuBuilder createMenu(String menuId, String title, int size) {
        if (menus.containsKey(menuId)) {
            Log.warn("[AngstApi] 菜单ID {} 已存在，将覆盖", menuId);
        }
        return new MenuBuilder(menuId, title, size);
    }
    
    /**
     * 打开菜单
     * @param player 玩家
     * @param menuId 菜单ID
     * @return 是否打开成功
     */
    public boolean openMenu(PlayerEntity player, String menuId) {
        Menu menu = menus.get(menuId);
        if (menu == null) {
            Log.warn("[AngstApi] 菜单 {} 不存在", menuId);
            return false;
        }
        
        // 关闭之前打开的菜单
        closeMenu(player);
        
        // 创建屏幕处理器
        // 暂时注释掉，需要使用NamedScreenHandlerFactory
        // GenericContainerScreenHandler handler = new GenericContainerScreenHandler(
        //         getScreenHandlerType(menu.getSize()),
        //         player.playerScreenHandler.syncId,
        //         player.getInventory(),
        //         menu.getInventory(),
        //         menu.getSize() / 9
        // );
        
        // 设置菜单标题
        // 暂时注释掉，需要使用正确的方法
        // player.openHandledScreen(handler);
        
        // 记录打开的菜单
        openMenus.put(player.getUuid(), menu);
        
        // 触发菜单打开事件
        MenuOpenEvent event = new MenuOpenEvent(player, menu);
        EventBus.getInstance().post(event);
        
        return true;
    }
    
    /**
     * 关闭菜单
     * @param player 玩家
     * @return 是否关闭成功
     */
    public boolean closeMenu(PlayerEntity player) {
        Menu menu = openMenus.remove(player.getUuid());
        if (menu != null) {
            // 触发菜单关闭事件
            MenuCloseEvent event = new MenuCloseEvent(player, menu);
            EventBus.getInstance().post(event);
            return true;
        }
        return false;
    }
    
    /**
     * 注册图标
     * @param icon 图标
     * @return 图标ID
     */
    public String registerIcon(Icon icon) {
        return iconRegistry.registerIcon(icon);
    }
    
    /**
     * 获取图标
     * @param iconId 图标ID
     * @return 图标
     */
    public Icon getIcon(String iconId) {
        return iconRegistry.getIcon(iconId);
    }
    
    /**
     * 获取屏幕处理器类型
     * @param size 菜单大小
     * @return 屏幕处理器类型
     */
    private ScreenHandlerType<?> getScreenHandlerType(int size) {
        switch (size) {
            case 9:
                return ScreenHandlerType.GENERIC_9X1;
            case 18:
                return ScreenHandlerType.GENERIC_9X2;
            case 27:
                return ScreenHandlerType.GENERIC_9X3;
            case 36:
                return ScreenHandlerType.GENERIC_9X4;
            case 45:
                return ScreenHandlerType.GENERIC_9X5;
            case 54:
                return ScreenHandlerType.GENERIC_9X6;
            default:
                return ScreenHandlerType.GENERIC_9X3;
        }
    }
    
    /**
     * 菜单构建器
     */
    public class MenuBuilder {
        private final String menuId;
        private final String title;
        private final int size;
        private final Menu menu;
        
        /**
         * 构造方法
         * @param menuId 菜单ID
         * @param title 菜单标题
         * @param size 菜单大小
         */
        public MenuBuilder(String menuId, String title, int size) {
            this.menuId = menuId;
            this.title = title;
            this.size = size;
            this.menu = new Menu(menuId, title, size);
        }
        
        /**
         * 设置菜单项
         * @param slot 槽位
         * @param item 物品
         * @param action 点击动作
         * @return 菜单构建器
         */
        public MenuBuilder setItem(int slot, ItemStack item, MenuAction action) {
            menu.setItem(slot, new MenuItem(item, action));
            return this;
        }
        
        /**
         * 设置菜单项
         * @param slot 槽位
         * @param item 物品
         * @return 菜单构建器
         */
        public MenuBuilder setItem(int slot, ItemStack item) {
            menu.setItem(slot, new MenuItem(item));
            return this;
        }
        
        /**
         * 构建菜单
         * @return 菜单
         */
        public Menu build() {
            menus.put(menuId, menu);
            return menu;
        }
    }
    
    /**
     * 菜单动作接口
     */
    @FunctionalInterface
    public interface MenuAction {
        void onClick(PlayerEntity player, Menu menu, int slot);
    }
}