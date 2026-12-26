# 精妙背包：潜影背包附属

**Sophisticated Backpacks: Shulker Backpack Addon**

| 游戏版本 | 加载器 | 分支 | 状态 |
|---|---|---|---|
| 1.18.2 | Forge 40.3.11 | `1.18.2`（默认分支） | ✅ 正式版 1.0.1 |

- 下载走 [Releases](https://github.com/YicIbeet/shulker_backpack/releases)，当前正式版：
  [`v1.0.1-1.18.2`](https://github.com/YicIbeet/shulker_backpack/releases/tag/v1.0.1-1.18.2)。
- 本仓库目前只有 1.18.2 / Forge 一条线；默认分支即 `1.18.2`，分支根目录就是完整工程。
- 安装说明：[docs_release/安装说明.md](docs_release/安装说明.md)；状态：[docs/当前状态.md](docs/当前状态.md)。

**Minecraft 1.18.2 / Forge 40.3.11** 的精妙背包（Sophisticated Backpacks）附属。
`1.0.1` 提供两个可放置、可升级的自定义大小背包：
**潜影背包（Shulker Backpack）**与**大潜影背包（Large Shulker Backpack）**，
GUI 使用精妙背包默认的 9 列布局。

- `mod_id`：`shulker_backpack`
- Java 包：`org.ibeet.shulkerbackpack`
- 版本：`1.0.1`（最新正式版）
- 依赖：精妙背包 `1.18.2-3.20.3.1063`、精妙核心 `1.18.2-0.6.4.604`；可选 Curios `1.18.2-5.0.9.2`

## 内容

| 物品 | 物品栏 | 升级槽 | 布局 | 配方 |
|---|---:|---:|---|---|
| `shulker_backpack:shulker_backpack`（潜影背包） | 45 | 4 | 9 × 5（默认 9 列） | 上/下潜影壳 + 中间 3 皮革 |
| `shulker_backpack:large_shulker_backpack`（大潜影背包） | 72 | 6 | 9 × 8（默认 9 列） | 8 潜影壳 + 1 潜影背包 |

- 1.0.1 新增：在 GUI 中右键背包物品直接打开（玩家物品栏 / Curios 功能槽 / 嵌套背包；光标为空且未按 Shift）；方块容器自己的槽位不生效
- 两个物品都可防火；方块爆炸抗性均为 `12000`
- 支持精妙背包的升级配方、染料配方、拆方块保留内容物（`copy_backpack_data`）
- 已加入 Curios 背部槽位标签；安装 Curios 时两个背包还会注册 Curios renderer 和物品能力
- 方块实体类型与背上模型入口通过 mixin 接入精妙背包（`BackpackTileTypeMixin` /
  `BackpackModelManagerMixin`），不再占用客户端物品索引表；GUI 使用精妙背包默认 9 列
- 两个潜影背包都使用三层染色独立模型（main / accent / no_tint，tint 0 / 1 / 无色），不再使用精妙背包 `backpack` 加载器
- 两个方块共用一个带形状参数的子类，各自贴合模型的自定义碰撞 / 选中形状；两个背包都登记 `cutout`，且都有自定义背上模型（共用 `ThreeLayerBackpackModel` 基类），通过 mixin 拦截，不替换 VH 等附属的模型 provider
- 小号当前模型 19 元素 / 114 面（main 12 / accent 6 / no_tint 1），大号 12 元素 / 72 面（main 7 / accent 2 / no_tint 3）；无颜色 NBT 时默认主色 / 点缀色 tint 均为 `#D091D0`，已有自定义颜色不受影响
- 两个 accent 贴图已统一明暗度（非透明像素平均亮度 124）
- 小号烘焙 6 个 180° 旋转元素、大号烘焙 2 个；背上模型用 `PartPose` 子部件保留源 UV 与朝向；大号源模型的贴图 id 错位与缺失 `uv_offset` 已在规范化副本中修正

## 构建

JDK 17 + ForgeGradle 6；`build.cmd` 复用本机已解包的 Gradle 8.14.2，并把
`GRADLE_USER_HOME` 指向工程内 `.gradle-home`。

```powershell
cd projects\shulker_backpack
.\build.cmd build
python -X utf8 tools\test_offline.py
```

产物：`build/libs/shulker_backpack-1.0.1.jar`。

正式发布只走 `tools\release\make_release.ps1`（`release.json` + `docs_release/安装说明.md`）；
手工 zip 不许发布。

## 安装

见 [docs_release/安装说明.md](docs_release/安装说明.md)。需要同时安装：

1. `sophisticatedcore-1.18.2-0.6.4.604.jar`
2. `sophisticatedbackpacks-1.18.2-3.20.3.1063.jar`
3. 本模组 `shulker_backpack-1.0.1.jar`

可选：`curios-forge-1.18.2-5.0.9.2.jar`（需要 Curios 背部槽显示时安装）。
本工程只依赖精妙背包 / 精妙核心，不打包它们，也不打包 Curios。

## 文档

- [当前状态](docs/当前状态.md)
- [需求文档](docs/需求文档.md)
- [测试规范](docs/测试规范.md)
- [交接文档](docs/交接文档.md)
- [安装说明](docs_release/安装说明.md)

## License

GPL-3.0-only — 见 [LICENSE](LICENSE)。本模组使用 GPLv3 的 Sophisticated Backpacks /
Sophisticated Core 作为运行依赖。
