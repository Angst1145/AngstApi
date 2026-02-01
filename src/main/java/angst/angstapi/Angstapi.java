package angst.angstapi;

import angst.angstapi.config.Config;
import angst.angstapi.database.DatabaseEventListener;
import angst.angstapi.database.DatabaseManager;
import angst.angstapi.database.commands.DatabaseCommand;
import angst.angstapi.web.ServerDataController;
import angst.angstapi.web.WebServer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

/**
 * AngstApi主类
 * 负责初始化所有系统组件
 */
public class Angstapi implements ModInitializer {
    public static final String MOD_ID = "angstapi";
    public static final String MOD_NAME = "AngstApi";
    public static final String VERSION = "1.0.0";

    @Override
    public void onInitialize() {
        System.out.println("========================================");
        System.out.println("[AngstApi] 开始初始化 v" + VERSION);
        System.out.println("========================================");
        
        try {
            // 1. 加载配置（这会输出详细的配置信息）
            Config config = Config.getInstance();
            
            // 2. 初始化数据库（在Web服务器启动前）
            DatabaseManager dbManager = DatabaseManager.getInstance();
            
            // 3. 注册数据库事件监听器
            DatabaseEventListener.register();
            System.out.println("[AngstApi] 数据库事件监听器已注册");
            
            // 4. 注册命令
            CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
                DatabaseCommand.register(dispatcher, registryAccess);
            });
            System.out.println("[AngstApi] 命令已注册");
            
            // 5. 注册服务器生命周期事件
            registerServerEvents();
            
            // 6. 启动Web服务器（如果启用）
            if (config.getBoolean("web.enabled")) {
                int webPort = config.getInt("web.port");
                System.out.println("[AngstApi] 正在启动Web服务器，端口: " + webPort);
                WebServer.start();
                System.out.println("[AngstApi] Web服务器启动成功");
            } else {
                System.out.println("[AngstApi] Web服务器已禁用");
            }
            
            // 输出最终状态
            System.out.println("========================================");
            System.out.println("[AngstApi] 初始化完成!");
            System.out.println("[AngstApi] 数据库状态: " + (dbManager.isConnected() ? "已连接" : "未连接"));
            System.out.println("[AngstApi] Web服务器: " + (config.getBoolean("web.enabled") ? "运行中" : "已禁用"));
            System.out.println("========================================");
            
        } catch (Exception e) {
            System.err.println("[AngstApi] 初始化过程中发生错误!");
            System.err.println("[AngstApi] 错误: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 注册服务器生命周期事件
     */
    private void registerServerEvents() {
        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            System.out.println("[AngstApi] 服务器启动中，设置服务器实例...");
            ServerDataController.setServer(server);
        });
        
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            System.out.println("[AngstApi] 服务器停止中...");
            ServerDataController.setServer(null);
            
            // 关闭数据库连接
            DatabaseManager.getInstance().shutdown();
            
            // 关闭Web服务器
            WebServer.stop();
        });
        
        System.out.println("[AngstApi] 服务器生命周期事件已注册");
    }
}
