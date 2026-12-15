# Doufu's Masa Tool

[简体中文](#zh-cn) · [English](#en)

---

<a id="zh-cn"></a>

## 简体中文

Doufu's Masa Tool 是作者 **B站：买块豆腐撞死算了** 为自己日常使用而制作的常用功能合集工具。目前仅包含 **区域观察者禁用** 这一项功能，将来可能继续增加功能；模组因此以作者命名，而不是以某一项功能命名。

### 前置与安装

- **客户端**：Fabric Loader、Fabric API、**MaLiLib（必需，界面依赖）**；Litematica 为**可选前置**，仅在导入区域时需要。
- **服务端**：Fabric Loader、Fabric API。服务端不需要 MaLiLib 或 Litematica。
- 本模组是双端模组：**客户端和服务端都必须安装本模组**，并使用同一分支对应的 jar。

### 分支与维护

| 分支 | Minecraft | 模组版本 | 维护级别 | 协议 |
|---|---|---|---|---|
| `main` | 26.1.2 | `2.0.0+26.1.2` | **主要维护** | v7 |
| `26.2` | 26.2 | `2.0.0+26.2` | 次要维护 | v6 |
| `1.21.11` | 1.21.11 | `2.0.0+1.21.11` | 次要维护 | v6 |

- 除 `main`（26.1.2）是主要维护版本外，其余分支均为次要维护版本，更新可能滞后。
- **不同协议版本互不兼容**；客户端与服务端的协议必须一致，两端必须一起更新。请勿混用不同分支或不同版本的 jar。

### 默认快捷键

默认按 **`C + F`** 打开模组主菜单；可在游戏内「配置菜单 → 热键」修改，也可编辑客户端配置文件。

### 配置文件

#### 服务端：`config/maikuaidoufu_masa_tool-server.json`

首次启动自动生成；旧配置缺少新增字段时会自动补上默认值并写回。修改后重启服务端生效。

| 参数 | 默认值 | 作用 |
|---|---|---|
| `requiredPermissionLevel` | `4` | 使用全部模组功能所需的最低原版权限等级，可选 `0`–`4`。`0` 所有人；`1` MODERATOR；`2` GAMEMASTER；`3` ADMIN；`4` OWNER（原版 `/op` 默认等级）。高等级满足低等级 |
| `maxGroups` | `256` | 最大分组数量，范围 `1`–`256` |
| `maxEntriesPerGroup` | `256` | 单个分组内最大子区域数量，范围 `1`–`256` |
| `maxTotalEntries` | `8192` | 所有分组内最大子区域总数，范围 `1`–`8192` |

权限不足的玩家无法查看或管理区域；按下打开界面的快捷键时不会进入菜单，而是在聊天框提示红字 `模组Doufu's Masa Tool所需的最低权限为n`（`n` 为当前配置值）。

旧版 `config/maikuaidoufu_masa_tool-permissions.json`、逐功能权限键和 `/masatool reload` 已移除，旧文件不再读取。

#### 客户端：`config/maikuaidoufu_masa_tool.json`

| 参数 | 默认值 | 作用 |
|---|---|---|
| `generic.xrayHighlights` | `false` | 透视渲染：关闭时区域线框被方块遮挡，开启后穿墙显示 |
| `generic.configMenuTab` | `0` | 配置菜单上次停留的标签：`0` 渲染，`1` 热键 |
| `hotkeys.openGui.keys` | `C,F` | 打开主菜单的快捷键，`C,F` 即同时按 `C + F` |
| `hotkeys.openRegions.keys` | 空 | 直接打开区域侦测器禁用分组列表的快捷键；空字符串表示未绑定 |

#### 客户端：`config/maikuaidoufu_masa_tool-highlights.json`

客户端线框显示偏好，按分组/子区域 UUID 保存：`groups` 保存各分组的线框开关，`entries` 保存各子区域的线框开关；缺省为开启。

### 构建与测试

`main` 需要 JDK 25；`1.21.11` 使用 JDK 21 和官方 Mojang mappings。

```
./gradlew clean build
./gradlew test
./gradlew runClient
```

产物位于 `build/libs/`。`main` 当前包含 16 个 JUnit 测试。

### 许可

MIT，见 [LICENSE](LICENSE)。

第三方依赖及资源：

- MaLiLib by masa — LGPLv3
- Litematica by masa — LGPLv3（可选前置）
- 主菜单按钮使用的两枚图标裁自 Litematica 的 `gui_widgets.png`（by masa，LGPLv3）

---

<a id="en"></a>

## English

Doufu's Masa Tool is a collection of utilities that its author (**买块豆腐撞死算了 on Bilibili**) built for their own daily use. It currently contains only one feature — region-scoped observer suppression — and may gain more features later. That is why the mod is named after its author rather than after that single feature.

### Requirements and installation

- **Client**: Fabric Loader, Fabric API and **MaLiLib (required for the GUI)**. Litematica is an **optional** prerequisite, needed only for importing regions.
- **Server**: Fabric Loader and Fabric API. The server does not need MaLiLib or Litematica.
- This is a two-sided mod: **both client and server must install it**, using the jar from the same branch.

### Branches and maintenance

| Branch | Minecraft | Mod version | Maintenance | Protocol |
|---|---|---|---|---|
| `main` | 26.1.2 | `2.0.0+26.1.2` | **Primary** | v7 |
| `26.2` | 26.2 | `2.0.0+26.2` | Secondary | v6 |
| `1.21.11` | 1.21.11 | `2.0.0+1.21.11` | Secondary | v6 |

- `main` (26.1.2) is the primary maintained version; the other branches are secondary and may lag behind.
- **Different protocol versions are incompatible.** Client and server must use the same protocol and be updated together. Do not mix jars from different branches or versions.

### Default hotkey

Press **`C + F`** by default to open the mod's main menu. It can be changed in game under Config Menu → Hotkeys or by editing the client config file.

### Configuration files

#### Server: `config/maikuaidoufu_masa_tool-server.json`

Generated on first start; older configs missing newly added fields get the defaults written back automatically. Restart the server after editing.

| Option | Default | Purpose |
|---|---|---|
| `requiredPermissionLevel` | `4` | Minimum vanilla permission level required to use any mod feature, `0`–`4`: `0` everyone; `1` MODERATOR; `2` GAMEMASTER; `3` ADMIN; `4` OWNER (vanilla `/op` default). Higher levels satisfy lower ones |
| `maxGroups` | `256` | Maximum number of groups, range `1`–`256` |
| `maxEntriesPerGroup` | `256` | Maximum sub-regions per group, range `1`–`256` |
| `maxTotalEntries` | `8192` | Maximum total sub-regions across all groups, range `1`–`8192` |

Players below the required level cannot view or manage regions. Pressing an open-GUI hotkey does not open the menu; a red chat message is shown instead (on a Chinese client: `模组Doufu's Masa Tool所需的最低权限为n`, where `n` is the configured level).

The old `config/maikuaidoufu_masa_tool-permissions.json`, per-feature permission keys and `/masatool reload` have been removed and are no longer read.

#### Client: `config/maikuaidoufu_masa_tool.json`

| Option | Default | Purpose |
|---|---|---|
| `generic.xrayHighlights` | `false` | X-ray rendering: off occludes outlines behind blocks, on draws them through blocks |
| `generic.configMenuTab` | `0` | Last config-menu tab: `0` Rendering, `1` Hotkeys |
| `hotkeys.openGui.keys` | `C,F` | Hotkey for opening the main menu; `C,F` means holding `C + F` |
| `hotkeys.openRegions.keys` | empty | Hotkey that opens the Observer Suppression group list directly; empty means unbound |

#### Client: `config/maikuaidoufu_masa_tool-highlights.json`

Stores client-side wireframe preferences keyed by group/sub-region UUID: `groups` holds each group's wireframe switch and `entries` each sub-region's switch; missing entries default to enabled.

### Build and tests

`main` requires JDK 25; `1.21.11` uses JDK 21 with official Mojang mappings.

```
./gradlew clean build
./gradlew test
./gradlew runClient
```

Artifacts are written to `build/libs/`. `main` currently has 16 JUnit tests.

### License

MIT, see [LICENSE](LICENSE).

Third-party dependencies and assets:

- MaLiLib by masa — LGPLv3
- Litematica by masa — LGPLv3 (optional prerequisite)
- The two main-menu button icons are cropped from Litematica's `gui_widgets.png` (by masa, LGPLv3)
