# maikuaidoufu_masa_tool

[简体中文](#zh-cn) · [English](#en)

---

<a id="zh-cn"></a>

## 简体中文

Doufu's Masa Tool 是一个 Fabric 模组：**在指定区域内阻止观察者（侦测器）发出脉冲**。区域按「组 → 子区域」管理，数据保存在服务端；界面基于 MaLiLib，区域高亮由客户端渲染，也可以从 Litematica 的投影或选区导入区域。

2.0.0 起项目只保留区域观察者禁用功能。地狱门日志、区块加载检测、原理图验证导出（techutils 集成）和客户端日志缓存均已移除。

### 使用

- 默认按 `C+F` 打开主菜单；页面左上角用「模组名 v版本号 主菜单 => 页面名」显示当前位置（主菜单只显示 `v2.0.0`，省略 `+26.1.2` 目标版本后缀），作者信息位于主菜单左下角。各级菜单都可用 `Esc` 返回上一层，不再提供返回按钮。
- 打开「配置菜单」后，顶部横排的「渲染」「热键」标签用于切换分类；菜单会记住上次离开时选中的标签，下次打开或重启后直接回到该标签，初始默认是「渲染」。搜索框默认隐藏，点击放大镜才展开；右侧还可以点热键按钮并按下按键，用该热键作为搜索条件（未绑定时显示「无」）。在「热键」标签里可以修改「打开界面」的热键（默认 `C+F`），以及新增的「打开区域侦测器禁用」热键（默认不绑定，点一下后按想设置的按键即可），按下它会直接进入区域侦测器禁用分组列表。
- 主菜单点击「区域侦测器禁用」进入分组列表：左上是灰色的「共 n 个分组」，右上是「从投影导入…」。创建分组后进入分组配置页，左上角同样显示灰色的「共 n 个区域」，右上角只保留「新建区域」按钮；两页的列表都紧贴顶部按钮下方。
- 分组和子区域的开关只影响自身；只有同时启用的分组和子区域会生效。服务端判定并持久化，所有改动会同步给有权限的客户端。
- 「配置菜单」的「渲染」标签里有「透视渲染」选项：关闭时区域框会被方块遮挡，开启后能穿墙看到。分组和子区域上可以用「线框：是/否」单独切换各自的线框显示。
- 需要 Litematica 才能导入区域；不安装时其余功能仍可使用。

### 权限等级

服务端只有一个权限配置项，位于 `config/maikuaidoufu_masa_tool-server.json`（首次启动自动生成；旧版配置缺少该项时会自动补为默认值 4 并写回）：

```json
{
  "requiredPermissionLevel": 4,
  "maxGroups": 256,
  "maxEntriesPerGroup": 256,
  "maxTotalEntries": 8192
}
```

`requiredPermissionLevel` 是**使用全部模组功能所需的最低权限等级**（查看区域列表/线框、创建与管理分组和子区域、导入等都会检查这一项）。默认为 `4`，可选 `0`～`4`，超出范围会被限制到该区间：

| 值 | 对应权限 |
|---|---|
| `0` | 所有人（包括普通玩家） |
| `1` | MODERATOR（命令权限等级 1） |
| `2` | GAMEMASTER（等级 2） |
| `3` | ADMIN（等级 3） |
| `4` | OWNER（等级 4，默认） |

高等级自动满足低等级要求。原版服务器的 `/op` 默认给的是等级 **4**（`op-permission-level=4`），与默认要求一致：只有拥有等级 4 权限的玩家（例如默认 OP）才能使用模组功能。把该值改为 3，则等级 3 的管理员和等级 4 的所有者都可以使用，以此类推；设为 0 则所有玩家都可以使用。

- 修改该文件后**重启服务端**生效。旧版的逐功能权限文件 `maikuaidoufu_masa_tool-permissions.json`、`ownerBypass` 和 `/masatool reload` 已全部移除；旧的权限文件不再读取，可以自行删除。
- 不满足等级的玩家不会收到区域列表或线框数据，服务端也不会执行其操作请求。在游戏内按打开界面的快捷键时不会进入菜单，而是直接在聊天框显示红字：`模组Doufu's Masa Tool所需的最低权限为n`（`n` 为当前配置的所需等级）。服务端仍会重新校验每一次操作。
- 观察者抑制本身仍由服务端执行，即使玩家没有权限管理区域，区域内的观察者禁用依然生效。
- 协议当前为 **v7**（单一权限等级快照；区域改动增量同步、快照请求限流）。与旧版本客户端或服务端不兼容，两端必须一起更新。

### 构建与测试

需要 JDK 25。

```
./gradlew build
./gradlew test
```

产物在 `build/libs/`，`./gradlew runClient` 启动开发客户端。

### 许可

MIT，见 [LICENSE](LICENSE)。

`libs/` 里两个 jar 是第三方依赖，各有独立许可：

- `malilib` 0.28.12 by masa — LGPLv3
- `litematica` 0.27.14 by masa — LGPLv3

主菜单「区域侦测器禁用」和「配置菜单」按钮左侧的图标取自 Litematica 的 `gui_widgets.png`（by masa，LGPLv3），仅截取了对应的两个 14×14 图标条。

---

<a id="en"></a>

## English

Doufu's Masa Tool is a Fabric mod that **stops observers from pulsing inside chosen regions**. Regions are organised as groups and sub-regions and stored on the server. The interface runs on MaLiLib, highlights are rendered on the client, and regions can also be imported from Litematica placements or area selections.

Since 2.0.0 the project only keeps region-scoped observer suppression. The nether portal log, chunk load watcher, schematic verifier export (techutils integration) and client-side log cache have been removed.

### Usage

- Press `C+F` by default to open the main menu. The top-left title shows the breadcrumb "mod name vversion Main Menu => page name" (the main menu shows only `v2.0.0`, without the `+26.1.2` target suffix), and the author credit sits at the lower left. In every menu, `Esc` returns to the previous level; there are no Back buttons.
- In "Config Menu", the "Rendering" and "Hotkeys" tabs sit in a row at the top and switch categories. The menu remembers the tab you last left it on and reopens there (also across restarts); it starts on "Rendering" until changed. The search box is hidden by default and opens when the magnifier is clicked; the button on its right captures a hotkey to use as a search parameter (showing "NONE" when unbound). Under "Hotkeys" you can change "Open GUI" (default `C+F`) and the new "Open Observer Suppression" hotkey (unbound by default; click it and press a key to assign one), which opens the group list directly.
- Click "Observer Suppression" in the main menu to open the group list: the grey group count sits at the upper left and "Import from placement..." at the upper right. Inside a group's configuration page, the grey region count is at the upper left and only the "New Sub-region" button remains at the upper right; both lists sit right below the top buttons.
- Group and sub-region switches only affect themselves; only a sub-region whose group is also enabled takes effect. The server decides and persists everything, and broadcasts changes to clients that are allowed to see them.
- The X-ray rendering option lives under the "Rendering" tab of "Config Menu": with it off, region outlines are hidden behind blocks; with it on, they render through walls. Wireframes can also be toggled per group and per sub-region with "Wireframe: Yes/No".
- Litematica is only needed for importing regions; everything else works without it.

### Permission level

The server has a single permission setting in `config/maikuaidoufu_masa_tool-server.json` (generated on first start; older files missing the key get it added automatically with the default value 4):

```json
{
  "requiredPermissionLevel": 4,
  "maxGroups": 256,
  "maxEntriesPerGroup": 256,
  "maxTotalEntries": 8192
}
```

`requiredPermissionLevel` is the **minimum permission level required to use any mod feature** (viewing the region list/outlines, creating and managing groups and sub-regions, importing, and so on are all gated by this one value). It defaults to `4` and accepts `0`–`4`; out-of-range values are clamped:

| Value | Permission |
|---|---|
| `0` | Everyone, including ordinary players |
| `1` | MODERATOR (command permission level 1) |
| `2` | GAMEMASTER (level 2) |
| `3` | ADMIN (level 3) |
| `4` | OWNER (level 4, default) |

Higher levels automatically satisfy lower ones. Vanilla's `/op` grants level **4** by default (`op-permission-level=4`), which matches the default requirement: only players with level 4 permission (such as normal OPs) can use mod features. Setting the value to 3 lets level-3 admins and level-4 owners use them, and so on; setting it to 0 allows every player.

- **Restart the server** after editing the file. The old per-feature `maikuaidoufu_masa_tool-permissions.json`, `ownerBypass` and `/masatool reload` were all removed; the old permissions file is no longer read and may be deleted.
- Players below the required level receive no region list or outline data, and the server rejects their action requests. Pressing a GUI-opening hotkey in game does not open the menu; a red chat message appears instead: `模组Doufu's Masa Tool所需的最低权限为n` (`n` is the configured required level, shown in Chinese; the English client uses an English translation of the same message). The server still re-checks every operation.
- Observer suppression itself still runs on the server, so suppression inside regions keeps working even for players who cannot manage regions.
- The protocol is now **v7** (single permission-level snapshot, incremental region changes and rate-limited snapshot requests). It is incompatible with older clients or servers; update both together.

### Build and tests

Requires JDK 25.

```
./gradlew build
./gradlew test
```

The jar lands in `build/libs/`. `./gradlew runClient` starts a development client.

### License

MIT, see [LICENSE](LICENSE).

The two jars in `libs/` are third-party dependencies with separate licenses:

- `malilib` 0.28.12 by masa — LGPLv3
- `litematica` 0.27.14 by masa — LGPLv3

The icons on the left of the main menu's "Observer Suppression" and "Config Menu" buttons are taken from Litematica's `gui_widgets.png` (by masa, LGPLv3): only the two 14×14 three-state icon strips were cropped.
