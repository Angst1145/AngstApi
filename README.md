# AngstApi 项目说明文档

## 1. 项目概述

AngstApi 是一个 Minecraft 服务器插件，提供了丰富的 API 接口和 Web 监控面板，用于管理和监控服务器的各种功能和系统。

### 1.1 主要功能模块

- **经济系统**：金币和点卷管理
- **游戏系统**：计分板、Tab 列表、称号系统
- **数据管理**：数据库连接和管理
- **Web 监控**：实时服务器状态监控
- **API 接口**：提供丰富的接口供外部调用

## 2. API 接口用途说明

AngstApi 提供了一系列 RESTful API 接口，用于获取服务器的各种数据和状态信息。这些接口可以被外部应用程序、监控工具或其他插件调用，以实现对服务器的远程监控和管理。

### 2.1 API 接口使用方法例子

#### 2.1.1 使用 cURL 调用 API

```bash
# 获取服务器基本信息
curl http://服务器IP:68006/api/server/data

# 获取在线玩家列表
curl http://服务器IP:68006/api/players

# 获取金币系统数据
curl http://服务器IP:68006/api/economy/coins

# 获取点卷系统数据
curl http://服务器IP:68006/api/economy/points

# 获取计分板系统数据
curl http://服务器IP:68006/api/systems/scoreboards

# 获取 Tab 系统数据
curl http://服务器IP:68006/api/systems/tab

# 获取称号系统数据
curl http://服务器IP:68006/api/systems/titles

# 获取数据库状态
curl http://服务器IP:68006/api/database/status

# 获取数据库表信息
curl http://服务器IP:68006/api/database/tables
```

#### 2.1.2 使用 Python 调用 API

```python
import requests

# 基础 URL
base_url = "http://服务器IP:68006/api"

# 获取服务器基本信息
def get_server_data():
    response = requests.get(f"{base_url}/server/data")
    return response.json()

# 获取在线玩家列表
def get_players():
    response = requests.get(f"{base_url}/players")
    return response.json()

# 获取金币系统数据
def get_coin_data():
    response = requests.get(f"{base_url}/economy/coins")
    return response.json()

# 获取点卷系统数据
def get_point_data():
    response = requests.get(f"{base_url}/economy/points")
    return response.json()

# 示例用法
if __name__ == "__main__":
    server_data = get_server_data()
    print(f"在线玩家数: {server_data.get('onlinePlayers', 0)}")
    
    players = get_players()
    print(f"在线玩家: {len(players)}")
    for player in players:
        print(f"- {player['name']} (UUID: {player['uuid']})")
```

#### 2.1.3 使用 JavaScript (Node.js) 调用 API

```javascript
const axios = require('axios');

// 基础 URL
const baseUrl = "http://服务器IP:68006/api";

// 获取服务器基本信息
async function getServerData() {
    try {
        const response = await axios.get(`${baseUrl}/server/data`);
        return response.data;
    } catch (error) {
        console.error('获取服务器数据失败:', error);
        return null;
    }
}

// 获取在线玩家列表
async function getPlayers() {
    try {
        const response = await axios.get(`${baseUrl}/players`);
        return response.data;
    } catch (error) {
        console.error('获取玩家数据失败:', error);
        return [];
    }
}

// 示例用法
async function main() {
    const serverData = await getServerData();
    console.log(`在线玩家数: ${serverData?.onlinePlayers || 0}`);
    
    const players = await getPlayers();
    console.log(`在线玩家: ${players.length}`);
    players.forEach(player => {
        console.log(`- ${player.name} (UUID: ${player.uuid})`);
    });
}

main();
```

#### 2.1.4 使用 Java 调用 API

```java
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class ApiExample {
    private static final String BASE_URL = "http://服务器IP:68006/api";
    
    // 发送 GET 请求
    private static String sendGetRequest(String endpoint) throws Exception {
        URL url = new URL(BASE_URL + endpoint);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("GET");
        
        BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
        String inputLine;
        StringBuilder content = new StringBuilder();
        while ((inputLine = in.readLine()) != null) {
            content.append(inputLine);
        }
        in.close();
        con.disconnect();
        
        return content.toString();
    }
    
    // 获取服务器基本信息
    public static String getServerData() throws Exception {
        return sendGetRequest("/server/data");
    }
    
    // 获取在线玩家列表
    public static String getPlayers() throws Exception {
        return sendGetRequest("/players");
    }
    
    // 示例用法
    public static void main(String[] args) {
        try {
            String serverData = getServerData();
            System.out.println("服务器数据: " + serverData);
            
            String playersData = getPlayers();
            System.out.println("玩家数据: " + playersData);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
```

### 2.2 服务器基础信息接口

| 接口路径 | 方法 | 功能描述 | 返回数据 |
|---------|------|---------|---------|
| `/api/server/data` | GET | 获取服务器基本信息 | 在线玩家数、最大玩家数、版本信息、数据库连接状态 |
| `/api/players` | GET | 获取在线玩家列表 | 玩家名称、UUID、健康值、饥饿值、等级、维度、位置 |

### 2.2 经济系统接口

| 接口路径 | 方法 | 功能描述 | 返回数据 |
|---------|------|---------|---------|
| `/api/economy/coins` | GET | 获取金币系统数据 | 在线玩家的金币余额、系统启用状态 |
| `/api/economy/points` | GET | 获取点卷系统数据 | 在线玩家的点卷余额、系统启用状态 |

### 2.3 游戏系统接口

| 接口路径 | 方法 | 功能描述 | 返回数据 |
|---------|------|---------|---------|
| `/api/systems/scoreboards` | GET | 获取计分板系统数据 | 计分板列表、系统启用状态 |
| `/api/systems/tab` | GET | 获取 Tab 系统数据 | Tab 列表数据、系统启用状态 |
| `/api/systems/titles` | GET | 获取称号系统数据 | 称号列表、系统启用状态 |

### 2.4 数据库接口

| 接口路径 | 方法 | 功能描述 | 返回数据 |
|---------|------|---------|---------|
| `/api/database/status` | GET | 获取数据库状态 | 数据库连接状态、连接池状态 |
| `/api/database/tables` | GET | 获取数据库表信息 | 表名、行数、大小等信息 |

### 2.5 API 接口实现细节

- **WebServer.java**：负责启动和管理 Web 服务器，注册所有 API 路由
- **ServerDataController.java**：实现所有 API 接口的数据处理逻辑
- **端口**：默认使用 68006 端口
- **CORS**：支持跨域请求，方便前端或其他应用调用
- **数据格式**：所有接口返回 JSON 格式数据

## 3. Web 监控面板用途说明

AngstApi 提供了一个功能丰富的 Web 监控面板，用于实时查看和管理服务器的各种状态和数据。

### 3.1 主要功能模块

#### 3.1.1 仪表盘
- **服务器状态**：在线玩家数、最大玩家数、服务器版本
- **数据库状态**：连接状态、连接池状态
- **系统负载**：服务器资源使用情况
- **数据图表**：玩家在线趋势图、系统资源使用图

#### 3.1.2 在线玩家
- **玩家列表**：显示所有在线玩家的详细信息
- **搜索功能**：支持按玩家名称搜索
- **玩家统计**：玩家数据统计图表
- **玩家分布**：玩家在不同维度的分布情况

#### 3.1.3 经济系统
- **金币系统**：玩家金币余额排行、金币交易统计
- **点卷系统**：玩家点卷余额排行、兑换码统计
- **经济趋势**：经济数据变化趋势图表

#### 3.1.4 游戏系统
- **计分板系统**：计分板列表、状态和配置信息
- **Tab 系统**：Tab 列表配置和状态信息
- **称号系统**：称号列表、使用情况统计

#### 3.1.5 数据库
- **连接状态**：数据库连接状态、类型、连接池大小
- **性能统计**：查询响应时间、今日查询数、缓存命中率
- **存储信息**：数据库大小、表数量、索引大小
- **表管理**：数据库表列表、行数、大小、最后修改时间

### 3.2 Web 技术实现

- **前端框架**：纯 HTML5 + CSS3 + JavaScript
- **CSS 框架**：Tailwind CSS v3
- **图表库**：Chart.js v4.4.0
- **图标库**：Font Awesome 4.7.0
- **响应式设计**：支持桌面端、平板和移动设备
- **实时数据**：支持手动刷新和自动定时刷新（每 30 秒）
- **动画效果**：页面切换和数据加载动画

### 3.3 Web 访问方式

- **访问地址**：`http://服务器IP:68006`
- **默认页面**：`index.html`
- **数据加载**：页面加载时自动获取数据，支持手动刷新
- **导航方式**：侧边栏导航，支持快速切换不同功能模块

## 4. 系统集成与使用场景

### 4.1 API 接口使用场景

1. **外部监控工具**：通过 API 接口获取服务器状态，集成到监控系统中
2. **管理面板**：开发自定义管理面板，通过 API 获取数据
3. **第三方插件**：其他插件通过 API 接口获取 AngstApi 管理的数据
4. **数据分析**：定期调用 API 获取数据，进行数据分析和统计
5. **自动化脚本**：编写脚本定期检查服务器状态，实现自动化管理

### 4.2 Web 监控面板使用场景

1. **服务器管理员**：实时查看服务器状态，快速了解服务器运行情况
2. **游戏管理员**：监控玩家活动，管理经济系统和游戏系统
3. **技术支持**：快速诊断服务器问题，查看数据库状态
4. **团队协作**：多个管理员可以同时访问监控面板，共同管理服务器
5. **远程监控**：可以从任何网络环境访问，实现远程服务器管理

## 5. 配置与部署

### 5.1 数据库配置

AngstApi 支持通过配置文件自定义数据库连接参数，配置文件位于 `config/angstapi.json`。

#### 5.1.1 数据库配置参数

| 配置项 | 类型 | 默认值 | 描述 |
|-------|------|-------|------|
| `database.enabled` | boolean | true | 是否启用数据库功能 |
| `database.host` | string | localhost | 数据库服务器地址 |
| `database.port` | integer | 3306 | 数据库服务器端口 |
| `database.database` | string | angstapi | 数据库名称 |
| `database.username` | string | root | 数据库用户名 |
| `database.password` | string | "" | 数据库密码 |

#### 5.1.2 配置文件示例

```json
{
  "database": {
    "enabled": true,
    "host": "localhost",
    "port": 3306,
    "database": "angstapi",
    "username": "root",
    "password": ""
  },
  "web": {
    "port": 8080,
    "enabled": true
  },
  "cache": {
    "enabled": true,
    "size": 1000
  },
  "sync": {
    "interval": 60000
  }
}
```

### 5.2 每种系统对应的数据库表名

| 系统名称 | 表名 | 用途 | 字符集 | 排序规则 |
|---------|------|------|--------|----------|
| 玩家系统 | `players` | 存储玩家基本信息，如 UUID、用户名、加入时间、游戏时间、死亡次数、击杀次数 | utf8mb4 | utf8mb4_unicode_ci |
| 金币系统 | `player_coins` | 存储玩家金币余额 | utf8mb4 | utf8mb4_unicode_ci |
| 点卷系统 | `player_points` | 存储玩家点卷余额 | utf8mb4 | utf8mb4_unicode_ci |
| 称号系统 | `titles` | 存储称号定义，如 ID、名称、描述、稀有度、价格 | utf8mb4 | utf8mb4_unicode_ci |
| 称号系统 | `player_titles` | 存储玩家拥有的称号和装备状态 | utf8mb4 | utf8mb4_unicode_ci |

### 5.3 Web 服务器配置

- **端口配置**：默认使用 68006 端口，可以在 WebServer.java 中修改
- **静态文件**：Web 前端文件位于 `src/main/resources/web/` 目录
- **启动方式**：服务器启动时自动启动 Web 服务器

### 5.4 API 接口安全

- **CORS 配置**：默认允许所有来源的跨域请求
- **访问控制**：当前版本未实现访问控制，建议在生产环境中添加
- **数据限制**：API 接口返回的数据量适中，不会造成性能问题

## 6. 常见问题与解决方案

### 6.1 API 接口相关

**问题**：API 接口返回 404 错误
**解决方案**：检查服务器是否正在运行，确保 Web 服务器已启动

**问题**：API 接口返回空数据
**解决方案**：检查服务器是否有在线玩家，确保相关系统已启用

### 6.2 Web 监控面板相关

**问题**：Web 页面无法加载
**解决方案**：检查服务器 IP 和端口是否正确，确保防火墙已开放端口

**问题**：数据不实时更新
**解决方案**：点击页面上的"刷新"按钮，或等待自动刷新（每 30 秒）

**问题**：图表不显示数据
**解决方案**：确保服务器有足够的历史数据，或检查浏览器控制台是否有错误

## 7. 总结

AngstApi 提供了丰富的 API 接口和功能强大的 Web 监控面板，为 Minecraft 服务器的管理和监控提供了全方位的支持。通过这些工具，服务器管理员可以：

1. **实时监控**：实时了解服务器的运行状态和各种系统数据
2. **远程管理**：从任何网络环境访问服务器管理界面
3. **数据分析**：通过图表和统计数据，分析服务器运行情况
4. **系统集成**：通过 API 接口与其他系统集成，实现自动化管理
5. **问题诊断**：快速识别和解决服务器问题

AngstApi 的 API 接口和 Web 监控面板是服务器管理的重要工具，它们不仅提高了管理效率，也为服务器的稳定运行提供了有力保障。
