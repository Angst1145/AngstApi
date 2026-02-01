# AngstApi API 文档

## 简介

AngstApi 是一个功能丰富的 Minecraft Fabric 服务器插件，提供了多种游戏系统和 Web API 接口，用于监控和管理服务器状态、经济系统、玩家数据等。

本文档详细说明了 AngstApi 提供的所有 HTTP API 端点，帮助开发者和管理员集成和使用这些接口。

## 快速开始

### 服务器要求

- Minecraft 1.21.1
- Fabric Loader 0.15.0+
- Fabric API 0.116.8+
- MySQL 数据库（可选，用于存储玩家数据）

### 安装

1. 将 AngstApi mod 文件放入服务器的 `mods` 目录
2. 启动服务器，生成配置文件
3. 编辑 `config/angstapi.json` 配置文件（可选）
4. 重启服务器

### Web 服务器配置

默认情况下，Web 服务器在端口 8080 上运行。可以在配置文件中修改：

```json
{
  "web": {
    "port": 8080
  }
}
```

## API 参考

所有 API 端点都返回 JSON 格式的数据。

### 服务器信息

#### GET /api/server/data

获取服务器基本信息。

**响应示例：**

```json
{
  "onlinePlayers": 10,
  "maxPlayers": 100,
  "version": "Minecraft Server",
  "motd": "AngstApi Server",
  "databaseConnected": true
}
```

### 玩家信息

#### GET /api/players

获取在线玩家列表及其详细信息。

**响应示例：**

```json
[
  {
    "name": "Player1",
    "uuid": "123e4567-e89b-12d3-a456-426614174000",
    "health": 20.0,
    "food": 20,
    "level": 10,
    "dimension": "minecraft:overworld",
    "pos": {
      "x": 100.5,
      "y": 64.0,
      "z": -200.7
    }
  }
]
```

### 经济系统

#### GET /api/economy/coins

获取金币系统数据，包括在线玩家的金币余额。

**响应示例：**

```json
{
  "players": [
    {
      "name": "Player1",
      "uuid": "123e4567-e89b-12d3-a456-426614174000",
      "balance": 1000.5
    }
  ],
  "systemEnabled": true
}
```

#### GET /api/economy/points

获取点卷系统数据，包括在线玩家的点卷余额。

**响应示例：**

```json
{
  "players": [
    {
      "name": "Player1",
      "uuid": "123e4567-e89b-12d3-a456-426614174000",
      "points": 50
    }
  ],
  "systemEnabled": true
}
```

### 游戏系统

#### GET /api/systems/scoreboards

获取计分板系统数据。

**响应示例：**

```json
{
  "scoreboards": [],
  "systemEnabled": true
}
```

#### GET /api/systems/tab

获取 Tab 列表系统数据。

**响应示例：**

```json
{
  "tabLists": [],
  "systemEnabled": true
}
```

#### GET /api/systems/titles

获取称号系统数据。

**响应示例：**

```json
{
  "titles": [],
  "systemEnabled": true
}
```

### 数据库

#### GET /api/database/status

获取数据库连接状态。

**响应示例：**

```json
{
  "enabled": true,
  "connected": true,
  "poolStatus": "活跃=1, 空闲=4, 等待=0, 总计=5",
  "lastError": null
}
```

#### GET /api/database/tables

获取数据库表信息。

**响应示例：**

```json
[
  {
    "name": "players",
    "rows": 0,
    "size": "0 KB"
  },
  {
    "name": "player_coins",
    "rows": 0,
    "size": "0 KB"
  },
  {
    "name": "player_points",
    "rows": 0,
    "size": "0 KB"
  },
  {
    "name": "titles",
    "rows": 0,
    "size": "0 KB"
  },
  {
    "name": "player_titles",
    "rows": 0,
    "size": "0 KB"
  }
]
```

## 数据模型

### 玩家数据

| 字段 | 类型 | 描述 |
|------|------|------|
| name | String | 玩家名称 |
| uuid | String | 玩家 UUID |
| health | Double | 玩家生命值 |
| food | Integer | 玩家饥饿值 |
| level | Integer | 玩家经验等级 |
| dimension | String | 玩家所在维度 |
| pos | Object | 玩家坐标 |
| pos.x | Double | X 坐标 |
| pos.y | Double | Y 坐标 |
| pos.z | Double | Z 坐标 |

### 经济数据

| 字段 | 类型 | 描述 |
|------|------|------|
| name | String | 玩家名称 |
| uuid | String | 玩家 UUID |
| balance | Double | 金币余额（仅金币系统） |
| points | Integer | 点卷余额（仅点卷系统） |

### 数据库表结构

#### players 表

| 字段 | 类型 | 描述 |
|------|------|------|
| uuid | VARCHAR(36) | 玩家 UUID（主键） |
| username | VARCHAR(16) | 玩家名称 |
| first_join | TIMESTAMP | 首次加入时间 |
| last_join | TIMESTAMP | 最后加入时间 |
| playtime | BIGINT | 游戏时间（秒） |
| deaths | INT | 死亡次数 |
| kills | INT | 击杀次数 |

#### player_coins 表

| 字段 | 类型 | 描述 |
|------|------|------|
| uuid | VARCHAR(36) | 玩家 UUID（主键，外键） |
| balance | DOUBLE | 金币余额 |
| last_update | TIMESTAMP | 最后更新时间 |

#### player_points 表

| 字段 | 类型 | 描述 |
|------|------|------|
| uuid | VARCHAR(36) | 玩家 UUID（主键，外键） |
| points | INT | 点卷余额 |
| last_update | TIMESTAMP | 最后更新时间 |

#### titles 表

| 字段 | 类型 | 描述 |
|------|------|------|
| id | VARCHAR(50) | 称号 ID（主键） |
| name | VARCHAR(100) | 称号名称 |
| description | TEXT | 称号描述 |
| rarity | VARCHAR(20) | 称号稀有度 |
| cost | INT | 称号价格 |
| created_at | TIMESTAMP | 创建时间 |

#### player_titles 表

| 字段 | 类型 | 描述 |
|------|------|------|
| uuid | VARCHAR(36) | 玩家 UUID（联合主键，外键） |
| title_id | VARCHAR(50) | 称号 ID（联合主键，外键） |
| equipped | BOOLEAN | 是否装备 |
| acquired_at | TIMESTAMP | 获得时间 |

## 错误处理

当 API 调用失败时，服务器会返回适当的 HTTP 状态码和错误信息。

| 状态码 | 描述 |
|--------|------|
| 200 | 请求成功 |
| 404 | 端点不存在 |
| 500 | 服务器内部错误 |

## 示例

### 使用 curl 测试 API

```bash
# 获取服务器状态
curl http://localhost:8080/api/server/data

# 获取在线玩家
curl http://localhost:8080/api/players

# 获取经济数据
curl http://localhost:8080/api/economy/coins
```

### 使用 JavaScript 调用 API

```javascript
// 获取服务器数据
fetch('http://localhost:8080/api/server/data')
  .then(response => response.json())
  .then(data => {
    console.log('在线玩家:', data.onlinePlayers);
    console.log('最大玩家:', data.maxPlayers);
  });

// 获取玩家列表
fetch('http://localhost:8080/api/players')
  .then(response => response.json())
  .then(players => {
    console.log('在线玩家数量:', players.length);
    players.forEach(player => {
      console.log(`${player.name} (${player.uuid})`);
    });
  });
```

## 配置说明

### 主要配置项

| 配置项 | 类型 | 默认值 | 描述 |
|--------|------|--------|------|
| web.port | Integer | 8080 | Web 服务器端口 |
| database.enabled | Boolean | false | 是否启用数据库 |
| database.host | String | "localhost" | 数据库主机 |
| database.port | Integer | 3306 | 数据库端口 |
| database.database | String | "minecraft" | 数据库名称 |
| database.username | String | "root" | 数据库用户名 |
| database.password | String | "" | 数据库密码 |
| database.maxPoolSize | Integer | 10 | 数据库连接池最大连接数 |
| database.minIdle | Integer | 5 | 数据库连接池最小空闲连接数 |
| database.maxLifetime | Long | 1800000 | 连接最大生命周期（毫秒） |
| database.connectionTimeout | Long | 5000 | 连接超时时间（毫秒） |

## 系统功能

AngstApi 提供了多种游戏系统：

### 1. 经济系统

- 金币系统：用于服务器内交易
- 点卷系统：用于兑换特殊物品和权限

### 2. 计分板系统

- 动态计分板：显示服务器信息、玩家数据等
- 可自定义行内容和更新频率

### 3. Tab 列表系统

- 自定义 Tab 列表头部和底部
- 玩家名称格式化

### 4. 称号系统

- 可购买和装备的称号
- 称号稀有度和价格设置

### 5. GUI 系统

- 自定义菜单和界面
- 支持图标和分页

## 事件系统

AngstApi 提供了丰富的事件系统，允许其他插件监听和响应各种游戏事件：

- 金币变动事件
- 点卷变动事件
- 玩家加入/离开事件
- 计分板更新事件
- Tab 列表更新事件
- 称号装备/卸下事件

## 性能优化

- 使用 HikariCP 连接池管理数据库连接
- 异步处理 Web 请求
- 缓存常用数据
- 优化事件触发机制

## 安全注意事项

- 默认情况下，Web 服务器允许所有来源的请求（CORS 已启用）
- 建议在生产环境中配置防火墙，限制对 Web 服务器的访问
- 不要在公网直接暴露 Web 服务器端口
- 考虑使用反向代理（如 Nginx）添加认证和 HTTPS

## 故障排除

### 常见问题

1. **Web 服务器无法启动**
   - 检查端口是否被占用
   - 检查配置文件是否正确

2. **数据库连接失败**
   - 检查数据库服务是否运行
   - 检查数据库配置是否正确
   - 检查网络连接是否正常

3. **API 返回空数据**
   - 检查服务器是否有在线玩家
   - 检查相关系统是否已启用

### 日志文件

- 服务器日志：`logs/latest.log`
- 错误信息会在控制台和日志文件中显示

## 更新日志

### 1.0.0

- 初始版本
- 实现基本 Web API
- 集成经济系统
- 添加数据库支持
- 实现计分板、Tab 列表和称号系统

## 许可证

MIT License

## 联系方式

- 作者：Angst Team
- 邮箱：support@angstapi.com
- GitHub：https://github.com/angstapi/angstapi

---

**注意：** 本文档基于 AngstApi 1.0.0 版本。如有功能变更，请参考最新版本的文档。