# 机械动力：车次终端 (Create Train Terminal)

给 **机械动力（Create）的列车时刻表** 加上可编辑的「车次」。

| 项目 | 值 |
|---|---|
| mod id | `create_train_terminal` |
| 显示名 | `create:train_terminal` |
| 版本 | 0.1.0-alpha1-build.1 |
| MC / 加载器 | 1.21.1 / NeoForge 21.1.x |
| 依赖 | Create `[6.0.10,6.1.0)` |

---

## 玩法

### 1. 车次终端物品

新增物品 **车次终端**（`create_train_terminal:train_terminal`），合成：

```
黄铜板      (空)      黄铜板
精密构件  列车时刻表   精密构件
黄铜板      (空)      黄铜板
```

也能在机械动力的创造模式页签里找到。**右键**（对空气或方块都行）打开终端界面。

界面用 Create 的时刻表同款面板做底：

- 左侧是车次列表，点一行即可选中并把车次填进输入框；
- 底部输入框 + 三个按钮：**添加**（绿色加号）、**保存修改**（对勾）、**删除**（垃圾桶）；
- 右下角对勾 = 关闭界面；
- 右侧是用法提示。

### 2. 车次格式

**字母 + 数字，或纯数字**：

- 允许 0~4 个字母（自动转大写）+ 1~4 位数字，总长不超过 8；
- 合法：`G1`、`D23`、`K1234`、`1461`、`1234`、`G1234`；
- 非法：`G`（没有数字）、`G12345`（数字超过 4 位）、`123A`（数字在前）、`G 123`（有空格）。

规则写在 `TrainNumberRules` 里，终端和时刻表共用同一套判断。

车次列表是**这个世界共用的**（存在主世界的 SavedData 里），所有车次终端看到的是同一份列表，上限 64 个。

### 3. 在列车时刻表里选用车次

用 Create 原生的方式打开 **列车时刻表** 编辑界面（手持时刻表右键空气）。

1. 点「+」新增一条时刻表条目，或点已有条目修改；
2. 顶部「指令类型」滚动条里，新增了一项 **车次**（位于列表末尾）；
3. 选中「车次」后，下方会出现「选择车次」滚动条，选项就是终端里编辑的车次列表；
4. 滚到想要的车次，点对勾确认；
5. 像平常一样把时刻表交给车上的列车员应用。

列车运行到这条「车次」指令时，会像原生「修改名称」指令一样把当前车次切过去：

- Create 原生的翻牌显示屏 / 时刻表预测会显示该车次；
- 装了 **机械动力：铁路导航（CRN）** 时，CRN 的 `JourneyParser` 通过
  `instanceof ChangeTitleInstruction` 识别分段标题，所以车次会作为旅程标题显示；
- **不改列车名**（`train.name` 保持原样）。

### 4. Xaero 世界地图上的交路

Create 自带列车地图集成（Xaero 世界地图 / JourneyMap）。本模组往列车悬停提示末尾追加一行：

```
交路：G1/D23/K1234
```

「交路」= 该列车时刻表里所有车次/标题按顺序用 `/` 连接（去重）。服务端每 20 tick 检查一次并同步给客户端。

---

## 实现要点

| 位置 | 作用 |
|---|---|
| `TrainTerminalItem` | 右键打开终端；服务端发 `NumbersPayload` 让客户端开界面 |
| `TrainTerminalScreen` | 用 `AllGuiTextures.SCHEDULE` 面板 + `IconButton` 的 Create 风格界面 |
| `TrainNumberStore` / `TrainNumberRules` | 世界级车次库 + 格式校验 |
| `TrainNumberInstruction` | 继承 `ChangeTitleInstruction` 的「车次」指令；`Number` 存车次文本，`Text` 存列表下标供编辑滚动条定位 |
| `TrainNumberCache` | 服务端 / 客户端共用的车次列表缓存，用于解析下标 |
| `TrainTerminalNetworking` + payload | 同步车次列表、终端操作、列车交路 |
| `TrainMapManagerMixin` | `listTrainDetails` 返回前追加 `交路：...` 行 |
| `ServerEvents` | 登录同步、每 20 tick 同步交路、处理终端操作 |

注册方式：在模组构造时把 `TrainNumberInstruction` 追加进 `Schedule.INSTRUCTION_TYPES`，所以它和原生时刻表指令走同一套 NBT 与网络序列化。

---

## 已知限制 / 待验证

- **运行时未验证**：本机访问不了 `maven.neoforged.net`（`runServer` 拉不到
  `neoforge-21.1.230-moddev-config.json`），所以没能在真实游戏里启动测试。
  编译通过；`TrainMapManagerMixin` 的目标 `listTrainDetails(Train)` 已对照 Create 6.0.10
  字节码确认存在；时刻表指令继承链上的接口也已对照反编译源码核对。
- 终端里**改名 / 删除**车次只影响车次库；已经写进某张时刻表的旧车次是快照字符串，
  不会跟着改。需要更新时在时刻表界面里重新选一次。
- 交路显示依赖 Create 的列车地图叠加层（客户端配置里开启后，在 Xaero 世界地图上
  悬停列车才会出现）。
- 车次库是全局共享的，不是每个终端物品各自一份。
- 对 CRN 的兼容只是“被它当作 Rename 指令解析”，没有直接调用 CRN 的 API，所以不
  强制依赖 CRN。

---

## 构建

```powershell
$env:JAVA_HOME="C:\Users\lishi\.jdks\ms-21.0.11"   # 必须是 JDK 21
cd D:\idea\mod\train-terminal
.\gradlew.bat build
# 产物：build/libs/create_train_terminal-<version>.jar
```

`libs/` 里的 Create / Flywheel / Ponder / Registrate 是 `compileOnly`（不打进产物），
`localRuntime` 供本地 `runClient` / `runServer` 使用。

工程结构：

```
src/main/java/com/mtycreate/traintterminal/
├── TrainTerminal.java                 主类，注册物品/网络/时刻表指令/事件
├── TrainTerminalItems.java            物品注册与创造页签
├── TrainNumberRules.java              车次格式规则
├── TrainNumberStore.java              世界级车次库 (SavedData)
├── TrainNumberCache.java              车次列表缓存
├── item/TrainTerminalItem.java        终端物品
├── schedule/TrainNumberInstruction.java  时刻表「车次」指令
├── net/                               payload 与服务端/客户端同步
├── server/ServerEvents.java           登录同步、交路同步、终端操作
├── client/TrainTerminalScreen.java    车次终端界面
├── client/ClientTrainData.java        客户端数据缓存
└── mixin/TrainMapManagerMixin.java    地图提示追加「交路」
```
