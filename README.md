# maikuaidoufu_masa_tool

[简体中文](#zh-cn) · [English](#en)

---

> 本分支适用于 **Minecraft 1.21.11**；26.1.2 请使用 `main` 分支。
> This branch targets **Minecraft 1.21.11**; use `main` for 26.1.2.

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

### 权限配置

服务端权限放在 `config/maikuaidoufu_masa_tool-permissions.json`，首次启动时自动生成。**每一项默认都是 `OPS`。** 修改后执行 `/masatool reload`（或重启服务器）即可生效。

```json
// 区域功能权限配置：每一项控制一个区域操作所需的权限，默认全部 OPS。
// 可选值：EVERYONE（所有人）/ MODERATOR / OPS / ADMIN / OWNER（对应命令权限 1~4 级，高档满足低档）/ NOBODY（禁用，连 OP 也不能用）。
// OPS = 命令权限等级 2。修改后执行 /masatool reload 或重启服务器生效；手写注释在自动重写时会被保留。
{
  // 查看区域列表；设为 EVERYONE 可让所有玩家看到区域框
  "viewRegions": "OPS",
  // 创建新的区域组
  "createGroup": "OPS",
  // 向内置默认组添加子区域（默认组无 owner）
  "addDefaultRegion": "OPS",
  // 启用/禁用、重命名组
  "editGroup": "OPS",
  // 删除组（默认组不可删除）
  "deleteGroup": "OPS",
  // 清空组内所有子区域（默认组仍需本权限）
  "clearGroup": "OPS",
  // 向普通组添加子区域
  "addRegion": "OPS",
  // 启用/禁用、删除子区域
  "editRegion": "OPS",
  // 执行 /masatool reload 热重载本配置
  "reloadConfig": "OPS",
  // 允许玩家管理自己创建的组/子区域，即使没有对应权限（默认关）；默认组无 owner，清空仍需 clearGroup 权限
  "ownerBypass": false
}
```

可选值：

| 值 | 含义 |
|---|---|
| `EVERYONE` | 所有玩家 |
| `MODERATOR` / `OPS` / `ADMIN` / `OWNER` | 对应 Minecraft 命令权限等级 1 / 2 / 3 / 4，高等级自动满足低等级要求 |
| `NOBODY` | 对所有人禁用该操作，包括 OP |

- 默认 `viewRegions: OPS` 意味着普通玩家拿到的是**空的区域列表，也看不到高亮框**。想让所有人都能看到就设为 `EVERYONE`。观察者抑制本身由服务端判定，不受影响。
- 权限文件支持 `//` 行注释和 `/* ... */` 块注释；自动重写时会保留手写在对应键上方的注释。
- 旧版本权限文件里的 `portalLog`、`chunkMonitor` 已不再使用，加载时会被自动移除。
- 服务端会重新校验每一次操作，改客户端也绕不过去。协议当前为 **v6**（增量同步与快照限流），与旧版本客户端或服务端不兼容，两端必须一起更新。
- 服务端数量限额仍在 `config/maikuaidoufu_masa_tool-server.json`（分组数、每组子区域数、总子区域数）。

### 构建与测试

需要 JDK 21。

```
./gradlew build
./gradlew test
```

产物在 `build/libs/`，`./gradlew runClient` 启动开发客户端。

### 许可

MIT，见 [LICENSE](LICENSE)。

`libs/` 里两个 jar 是第三方依赖，各有独立许可：

- `malilib` 0.27.20 by masa — LGPLv3
- `litematica` 0.26.16 by masa — LGPLv3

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

### Permissions

Server-side permissions live in `config/maikuaidoufu_masa_tool-permissions.json`, created on the first server start. **Every entry defaults to `OPS`.** Edit the file, then run `/masatool reload` (or restart the server) to apply the changes.

```json
// 区域功能权限配置：每一项控制一个区域操作所需的权限，默认全部 OPS。
// 可选值：EVERYONE（所有人）/ MODERATOR / OPS / ADMIN / OWNER（对应命令权限 1~4 级，高档满足低档）/ NOBODY（禁用，连 OP 也不能用）。
// OPS = 命令权限等级 2。修改后执行 /masatool reload 或重启服务器生效；手写注释在自动重写时会被保留。
{
  // 查看区域列表；设为 EVERYONE 可让所有玩家看到区域框
  "viewRegions": "OPS",
  // 创建新的区域组
  "createGroup": "OPS",
  // 向内置默认组添加子区域（默认组无 owner）
  "addDefaultRegion": "OPS",
  // 启用/禁用、重命名组
  "editGroup": "OPS",
  // 删除组（默认组不可删除）
  "deleteGroup": "OPS",
  // 清空组内所有子区域（默认组仍需本权限）
  "clearGroup": "OPS",
  // 向普通组添加子区域
  "addRegion": "OPS",
  // 启用/禁用、删除子区域
  "editRegion": "OPS",
  // 执行 /masatool reload 热重载本配置
  "reloadConfig": "OPS",
  // 允许玩家管理自己创建的组/子区域，即使没有对应权限（默认关）；默认组无 owner，清空仍需 clearGroup 权限
  "ownerBypass": false
}
```

Allowed values:

| Value | Meaning |
|---|---|
| `EVERYONE` | any player |
| `MODERATOR` / `OPS` / `ADMIN` / `OWNER` | Minecraft command permission levels 1 / 2 / 3 / 4; a higher level also satisfies a lower one |
| `NOBODY` | operation disabled for everyone, including OPs |

- With the default `viewRegions: OPS`, ordinary players get an **empty region list and no outlines**. Set it to `EVERYONE` if everyone should see the regions. Observer suppression itself is server-authoritative and still works.
- The permissions file accepts `//` line comments and `/* ... */` block comments. Hand-written comments above a key survive automatic rewrites.
- `portalLog` and `chunkMonitor` from older permissions files are no longer used and are removed when the file is loaded.
- The server re-checks every action, so a modified client cannot bypass these rules. The protocol is now **v6** (incremental sync and rate-limited snapshot requests) and is incompatible with older clients or servers; update both together.
- Server-side limits still live in `config/maikuaidoufu_masa_tool-server.json` (groups, sub-regions per group, total sub-regions).

### Build and tests

Requires JDK 21.

```
./gradlew build
./gradlew test
```

The jar lands in `build/libs/`. `./gradlew runClient` starts a development client.

### License

MIT, see [LICENSE](LICENSE).

The two jars in `libs/` are third-party dependencies with separate licenses:

- `malilib` 0.27.20 by masa — LGPLv3
- `litematica` 0.26.16 by masa — LGPLv3

The icons on the left of the main menu's "Observer Suppression" and "Config Menu" buttons are taken from Litematica's `gui_widgets.png` (by masa, LGPLv3): only the two 14×14 three-state icon strips were cropped.
