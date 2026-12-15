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

- 默认按 `C+F` 打开界面，可在「热键」页签修改。
- 在「区域侦测器禁用」页签创建分组，再在分组里新建子区域（维度 + 坐标框），或用「从投影导入…」从 Litematica 导入。
- 分组和子区域的开关只影响自身；只有同时启用的分组和子区域会生效。服务端判定并持久化，所有改动会同步给有权限的客户端。
- 通用页有「透视渲染」开关：关闭时区域框会被方块遮挡，开启后能穿墙看到。区域列表和详情里也可以单独切换高亮。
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
- 服务端会重新校验每一次操作，改客户端也绕不过去。协议当前为 **v5**，与 1.1.0（v4）及更早版本不兼容，客户端与服务端必须一起更新。
- 服务端数量限额仍在 `config/maikuaidoufu_masa_tool-server.json`（分组数、每组子区域数、总子区域数）。

### 构建

需要 JDK 21。

```
./gradlew build
```

产物在 `build/libs/`，`./gradlew runClient` 启动开发客户端。

### 许可

MIT，见 [LICENSE](LICENSE)。

`libs/` 里两个 jar 是第三方依赖，各有独立许可：

- `malilib` 0.27.20 by masa — LGPLv3
- `litematica` 0.26.16 by masa — LGPLv3

---

<a id="en"></a>

## English

Doufu's Masa Tool is a Fabric mod that **stops observers from pulsing inside chosen regions**. Regions are organised as groups and sub-regions and stored on the server. The interface runs on MaLiLib, highlights are rendered on the client, and regions can also be imported from Litematica placements or area selections.

Since 2.0.0 the project only keeps region-scoped observer suppression. The nether portal log, chunk load watcher, schematic verifier export (techutils integration) and client-side log cache have been removed.

### Usage

- Press `C+F` by default to open the GUI; the key can be changed in the Hotkeys tab.
- Create a group in the Observer Suppression tab, then add sub-regions (dimension + coordinate box) to it, or use "Import from placement..." to import from Litematica.
- Group and sub-region switches only affect themselves; only a sub-region whose group is also enabled takes effect. The server decides and persists everything, and broadcasts changes to clients that are allowed to see them.
- The General tab has an X-ray rendering switch: with it off, region outlines are hidden behind blocks; with it on, they render through walls. Highlights can also be toggled per group and per sub-region.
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
- The server re-checks every action, so a modified client cannot bypass these rules. The protocol is now **v5** and is incompatible with 1.1.0 (v4) and older versions; update client and server together.
- Server-side limits still live in `config/maikuaidoufu_masa_tool-server.json` (groups, sub-regions per group, total sub-regions).

### Build

Requires JDK 21.

```
./gradlew build
```

The jar lands in `build/libs/`. `./gradlew runClient` starts a development client.

### License

MIT, see [LICENSE](LICENSE).

The two jars in `libs/` are third-party dependencies with separate licenses:

- `malilib` 0.27.20 by masa — LGPLv3
- `litematica` 0.26.16 by masa — LGPLv3
