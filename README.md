# 卓越前线:载具组件（Superb Warfare: Vehicle Addons）

版本：**1.0.0**（第一个正式版）  
适用：Minecraft 1.20.1 / Forge 47.4.x / Java 17  
必需依赖：**Superb Warfare（卓越前线）0.8.9.2 或更高、低于 0.9.0**

这是 Superb Warfare 的非官方附属模组，新增载具组件、雷达、安全模式和标记分享等功能。它不包含 Superb Warfare 的类文件或美术资源，Superb Warfare 作为独立依赖在运行时加载。

项目图标：`icon.png`（512×512，原创绘制：载具、雷达扫描与维修标识）；同时作为 jar 内 `logoFile` 与 CurseForge 项目头像使用。

## 功能概览

- **安全模式**：按玩家独立控制安全爆破、安全撞击、安全子弹。
- **远程打击标记**：标记目标、F7 列表查看、向同队 / 所有在线 / 指定在线玩家分享。指定玩家界面提供在线玩家 ▼ 下拉选择与 Tab 自动补全（玩家名/UUID）。
- **载具雷达**：作为载具组件安装；被动/主动扫描、扫描设置、三种组件独立黑名单；扫描时过滤掉落物、经验球与 Superb Warfare 的 projectile 类弹药实体。
- **主动防御**：拦截无人机（10 点爆炸伤害）、空中 C4，并让白名单弹药空中起爆；范围 = 载具碰撞箱包围盒外扩 6 格；消耗载具物品栏拦截弹或使用创造模式弹药盒。冷却、持续时间、是否耗弹、拦截白名单和安装黑名单可配置。
- **维修工具**：安装后按维修键，在配置的维修时长内恢复耐久（默认 8 秒、25%、单次上限 150 点，冷却 30 秒）；重型/轻型/飞行三类维修材料；可按配置决定是否耗材、受击打断、组件互斥。创造模式弹药盒可替代任意维修材料。
- **骑乘 HUD**：显示主动防御/维修工具生效与冷却；标记、雷达、冷却信息共用可配置的位置和字号（默认 Page Up 打开 HUD 设置，写入客户端配置）。
- **创造模式专属页签**：「卓越前线:载具组件」，包含本模组全部 7 个物品。
- **完整合成配方**：全部 7 个物品均可只使用原版工作台合成，详见 [RECIPES.md](RECIPES.md)。

## 物品

| 物品 ID | 名称 |
|---|---|
| `superbwarfare_vehicle_addons:vehicle_radar` | 载具雷达 |
| `superbwarfare_vehicle_addons:active_defense` | 主动防御 |
| `superbwarfare_vehicle_addons:interceptor` | 拦截弹 |
| `superbwarfare_vehicle_addons:repair_tool` | 维修工具 |
| `superbwarfare_vehicle_addons:heavy_armor_repair_material` | 重型装甲维修材料 |
| `superbwarfare_vehicle_addons:light_armor_repair_material` | 轻型装甲维修材料 |
| `superbwarfare_vehicle_addons:flight_vehicle_repair_material` | 飞行载具维修材料 |

## 默认键位（统一在「卓越前线:载具组件」分类中，可在控制设置中修改）

- 标记目标：`Z`
- 取消标记：`X`
- 标记列表 / 分享：`F7`
- 载具雷达模式：`F8`
- 载具雷达扫描：`Y`
- 安全模式菜单：`B`
- 载具组件界面：`]`
- 主动防御：`[`
- 维修工具：`End`
- HUD 显示设置：`Page Up`

物品 tooltip 中涉及的主动防御/维修键位会实时显示玩家当前绑定的键位，而不是固定默认键。

## 配置

- 服务端：`config/superbwarfare_vehicle_addons-server.toml`
  - `remote_strike.*`：标记/雷达显示、范围等
  - `vehicle_radar.radarBlacklist`：雷达安装黑名单
  - `active_defense.activeDefenseBlacklist`、`interceptionWhitelist`、`cooldownSeconds`、`durationSeconds`、`consumeInterceptors`
  - `repair_tool.repairToolBlacklist`、`cooldownSeconds`、`durationSeconds`、`healPercent`、`maxHealAmount`、`consumeMaterials`、`interruptOnDamage`
  - `components.activeDefenseRepairMutuallyExclusive`
- 客户端：`config/superbwarfare_vehicle_addons-client.toml`
  - `hud.x`、`hud.y`（0–2000）、`hud.scale`（0.5–3.0）；也可在游戏内 Page Up 界面修改。

## 许可与来源

- 本模组代码及自制资源：**GPL-3.0-only**，完整许可文本见 [LICENSE](LICENSE)。
- 第三方归属及 Superb Warfare 权利声明见 [NOTICE](NOTICE)。
- **对应源码**：每个本版本 jar 的 `META-INF/gpl-source/` 内嵌完整源码工程（Java 源码、资源、配方、Gradle 构建脚本、PROGRESS/RECIPES/README 等）；同时在 CurseForge 项目文件提供同版本 `superbwarfare_vehicle_addons-1.0.0-source.zip`。
- 本模组不是 Superb Warfare 官方发布，也未获得其官方背书。Superb Warfare 的代码部分为 GPL-3.0-only，美术资源版权归原团队所有；本模组未包含其美术资源。


