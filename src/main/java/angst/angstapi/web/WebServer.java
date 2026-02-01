package angst.angstapi.web;

import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;
import angst.angstapi.config.Config;

public class WebServer {
    private static Javalin app;

    public static void start() {
        int port = Config.getInstance().getInt("web.port");
        
        app = Javalin.create(config -> {
            // 配置静态文件 - 注意路径是从 classpath 根目录开始
            config.staticFiles.add(staticConfig -> {
                staticConfig.hostedPath = "/";           // 托管在根路径
                staticConfig.directory = "/web";         // classpath 中的目录
                staticConfig.location = Location.CLASSPATH;
            });
            
            // 启用 CORS
            config.plugins.enableCors(cors -> {
                cors.add(it -> {
                    it.anyHost();
                });
            });
        }).start(port);

        // 注册 API 路由
        registerRoutes();

        System.out.println("Web server started on port " + port);
    }

    public static void stop() {
        if (app != null) {
            app.stop();
            System.out.println("Web server stopped");
        }
    }

    private static void registerRoutes() {
        // 根路径重定向到 index.html
        app.get("/", ctx -> {
            ctx.redirect("/index.html");
        });
        
        // API 路由
        app.get("/api/server/data", ctx -> {
            ctx.json(ServerDataController.getServerData());
        });

        app.get("/api/players", ctx -> {
            ctx.json(ServerDataController.getPlayers());
        });

        // 经济系统API
        app.get("/api/economy/coins", ctx -> {
            ctx.json(ServerDataController.getCoinData());
        });

        app.get("/api/economy/points", ctx -> {
            ctx.json(ServerDataController.getPointData());
        });

        // 游戏系统API
        app.get("/api/systems/scoreboards", ctx -> {
            ctx.json(ServerDataController.getScoreboardData());
        });

        app.get("/api/systems/tab", ctx -> {
            ctx.json(ServerDataController.getTabData());
        });

        app.get("/api/systems/titles", ctx -> {
            ctx.json(ServerDataController.getTitleData());
        });

        // 数据库API
        app.get("/api/database/status", ctx -> {
            ctx.json(ServerDataController.getDatabaseStatus());
        });

        app.get("/api/database/tables", ctx -> {
            ctx.json(ServerDataController.getDatabaseTables());
        });
    }

    public static Javalin getApp() {
        return app;
    }
}
