# 软件工程实训任务一：World of Zuul 代码规范、重构与功能扩充报告

## 1. 项目概述

本项目基于模板仓库 `wutaise/world-of-zuul-1-template` Fork 而来，在个人仓库 `cocoadanash-bit/world-of-zuul-1-template` 中独立完成。原工程是一个用 Java 编写的文本探险游戏框架，玩家通过命令行输入简单指令在大学校园的 5 个房间之间移动。

本次实训围绕**代码规范标注、面向对象架构重构、游戏功能扩充、单元测试与个人软件过程管理**五个方面对原工程进行了系统改进，所有开发过程均通过 GitHub Issues、功能分支（Feature Branch）、Pull Request 与持续集成（GitHub Actions）完整记录。

---

## 2. 样例工程代码结构分析（重构前）

### 2.1 核心类与职责说明

原始工程位于 `cn.edu.whut.sept.zuul` 包下，共包含 6 个类：

| 类名 | 职责描述 | 存在的主要问题 |
| :--- | :--- | :--- |
| `Main` | 程序入口，实例化 `Game` 并调用 `play()` | 缺少类与方法级 Javadoc 注释 |
| `Game` | 主控循环、房间初始化、维护 `currentRoom`、命令分发与具体指令执行 | 职责过多（内聚度偏低）；`processCommand()` 使用 `if-else` 硬编码分发命令；原注释存在乱码（如 `go令`） |
| `Parser` | 从 `System.in` 读取用户输入并拆分为最多两个单词，校验后生成 `Command` | 未关闭临时 `Scanner`，且紧耦合于标准输入，不利于单元测试 |
| `Command` | 封装用户输入的第一词与第二词 | 直接持有原始字符串，与自然语言关键字耦合 |
| `CommandWords` | 通过静态字符串数组保存合法命令词并打印帮助列表 | 新增命令时容易与 `Game` 中的 `if-else` 产生隐性耦合 |
| `Room` | 维护房间描述与 `HashMap<String, Room>` 出口映射 | 仅支持房间描述与出口，缺少物品承载能力；字符串拼接未用 `StringBuilder` |

### 2.2 样例工程 UML 类图（重构前）

```mermaid
classDiagram
    class Main {
        +main(String[] args)$ void
    }

    class Game {
        -Parser parser
        -Room currentRoom
        +Game()
        +play() void
        -createRooms() void
        -printWelcome() void
        -processCommand(Command) boolean
        -printHelp() void
        -goRoom(Command) void
        -quit(Command) boolean
    }

    class Parser {
        -CommandWords commands
        -Scanner reader
        +Parser()
        +getCommand() Command
        +showCommands() void
    }

    class Command {
        -String commandWord
        -String secondWord
        +Command(String, String)
        +getCommandWord() String
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
    }

    class CommandWords {
        -String[] validCommands$
        +CommandWords()
        +isCommand(String) boolean
        +showAll() void
    }

    class Room {
        -String description
        -HashMap~String, Room~ exits
        +Room(String)
        +setExit(String, Room) void
        +getShortDescription() String
        +getLongDescription() String
        -getExitString() String
        +getExit(String) Room
    }

    Main ..> Game : 创建并启动
    Game --> Parser : 持有
    Game --> Room : currentRoom
    Game ..> Command : 处理
    Parser --> CommandWords : 校验命令
    Parser ..> Command : 创建
    Room --> Room : exits
```

---

## 3. 设计缺陷分析与架构重构

### 3.1 基于 Javadoc 的全层级代码标注（Issue #1）

针对样例工程除 `Game` 类外几乎没有注释的问题，参考 `Game.java` 注释模板完成了以下改进：

1. 新增 `cn.edu.whut.sept.zuul.package-info` 与 `cn.edu.whut.sept.zuul.command.package-info` 包级说明文档。
2. 为所有类、字段、构造方法、公有/私有方法补充符合 Javadoc 规范的中文注释（包含 `@param`、`@return`、`@throws`、`@version` 标记）。
3. 修正了原 `Game.java` 中的字符乱码，将 `Room.getExitString()` 的循环字符串拼接优化为 `StringBuilder`，并用 `try-with-resources` 安全释放 `Parser` 内的临时 `Scanner`。

### 3.2 消除 `Game.processCommand()` 的 `if-else` 紧耦合（Issue #2）

**问题分析**：原 `Game.processCommand()` 通过一连串 `if (commandWord.equals(...))` 分派命令，每新增一条指令都必须修改 `Game` 类内部逻辑，既违背**开闭原则（OCP）**，也导致 `Game` 类不断膨胀。

**重构思路**：结合教材第 7 章“语言无关重构”与**命令模式（Command Pattern）**进行双层解耦：

1. **引入 `CommandWord` 枚举**：将所有合法指令关键字及其对应的自然语言文本封装在枚举中；`CommandWords` 在构造时自动遍历 `CommandWord.values()` 建立映射表，彻底消除命令集合与帮助输出之间的隐性耦合。
2. **引入 `CommandHandler` 接口与 `command` 子包**：定义函数式接口 `CommandHandler#execute(Game, Command)`，将每条指令拆分为独立处理器类（`GoCommand`、`HelpCommand`、`QuitCommand` 等）。
3. **注册表分发替代 `if-else`**：`Game` 使用 `EnumMap<CommandWord, CommandHandler>` 注册各命令处理器，`processCommand()` 只需查表并调用 `handler.execute(this, command)`。此后在 PR #3、PR #4 中连续新增 6 条命令，均未改动 `processCommand()` 一行代码。
4. **可测试性改进**：在 `Parser` 中抽离无 I/O 依赖的 `parseLine(String)` 方法，使单元测试能够直接注入文本命令。

---

## 4. 功能扩充设计与实现

在完成架构解耦后，结合 `README.md` 扩充建议，实现了以下 **4 项**核心功能扩展：

### 4.1 房间多物品系统与 `look` 查看指令（Issue #3）

- 新增 `Item` 实体类，封装物品名称（`name`）、描述（`description`）与非负重量（`weight`），并在构造时校验非法参数。
- 扩展 `Room` 类，使用 `List<Item>` 支持存放任意数量物品，提供 `addItem`、`findItem`、`removeItem`、`getTotalItemWeight`、`getItemsString` 方法，并在 `getLongDescription()` 中自动附带室内物品清单。
- 新增 `LookCommand` 处理器，输入 `look` 可随时重新查看当前房间描述、出口与室内所有物品。

### 4.2 独立 `Player` 类、背包负重与魔法饼干（Issue #4）

- 遵循**责任驱动设计（RDD）**，新建 `Player` 类接管原本放在 `Game` 中的 `currentRoom`，同时维护玩家姓名（`name`）、随身背包（`inventory`）与最大负重上限（`maxWeight`，默认 `1000`）。
- 新增 `TakeCommand`（`take <物品名>`）：拾取前校验物品是否存在及是否超重，超重时拒绝拾取并提示当前负重与上限。
- 新增 `DropCommand`（`drop <物品名>` / `drop all`）：支持丢弃单件或一次性丢弃全部随身物品并放回当前房间。
- 新增 `ItemsCommand`（`items`）：同时列出当前房间内所有物品及总重量、玩家随身携带的所有物品及总重量。
- **魔法饼干机制**：游戏初始化时在房间中随机放置一枚魔法饼干（`cookie`）；新增 `EatCommand`（`eat cookie`），玩家找到并吃掉后最大负重上限增加 `500`。

### 4.3 基于栈的多步 `back` 回退功能（Issue #4）

- 在 `Player` 中引入 `Stack<Room> roomHistory`，每次执行 `moveTo(Room)` 时自动将原房间压栈。
- 新增 `BackCommand`（`back`）：每次执行弹出栈顶房间实现回退，连续输入可逐层回退直至返回游戏起点；若已在起点或错误附加了第二参数（如 `back west`），均给出友好提示且保持状态不变。

### 4.4 随机传送房间 `TransporterRoom`（Issue #4）

- 新增 `TransporterRoom` 继承自 `Room`，体现面向对象的**继承与多态**机制。
- 在 `office` 的南侧连接传送房间，当玩家通过 `go south` 进入该房间时，自动从迷宫普通房间列表中随机挑选一个目标房间并将玩家传送过去；同时支持注入确定性 `Random` 对象以便单元测试。

### 4.5 重构与扩充后 UML 类图

```mermaid
classDiagram
    class Main {
        +main(String[] args)$ void
    }

    class Game {
        -Parser parser
        -Map~CommandWord, CommandHandler~ commandHandlers
        -Player player
        -List~Room~ normalRooms
        -Random random
        +Game()
        +Game(Random)
        +play() void
        +processCommand(Command) boolean
        +getPlayer() Player
        +getCurrentRoom() Room
        +getNormalRooms() List~Room~
    }

    class Player {
        -String name
        -Room currentRoom
        -Stack~Room~ roomHistory
        -List~Item~ inventory
        -int maxWeight
        +moveTo(Room) void
        +goBack() Room
        +canCarry(Item) boolean
        +pickUpItem(Item) boolean
        +dropItem(String) Item
        +dropAllItems() List~Item~
        +eatMagicCookie(int) boolean
        +getInventoryString() String
    }

    class Room {
        -String description
        -HashMap~String, Room~ exits
        -List~Item~ items
        +setExit(String, Room) void
        +getExit(String) Room
        +addItem(Item) void
        +findItem(String) Item
        +removeItem(String) Item
        +getTotalItemWeight() int
        +getLongDescription() String
    }

    class TransporterRoom {
        -List~Room~ destinations
        -Random random
        +getRandomDestination() Room
        +getExit(String) Room
    }

    class Item {
        -String name
        -String description
        -int weight
        +getName() String
        +getDescription() String
        +getWeight() int
        +getDetailString() String
    }

    class Parser {
        -CommandWords commands
        -Scanner reader
        +getCommand() Command
        +parseLine(String) Command
        +showCommands() void
    }

    class CommandWords {
        -Map~String, CommandWord~ validCommands
        +getCommandWord(String) CommandWord
        +isCommand(String) boolean
        +getCommandList() String
    }

    class CommandWord {
        <<enumeration>>
        GO
        LOOK
        BACK
        TAKE
        DROP
        ITEMS
        EAT
        QUIT
        HELP
        UNKNOWN
    }

    class Command {
        -CommandWord commandWord
        -String secondWord
        +getCommandWord() CommandWord
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
    }

    class CommandHandler {
        <<interface>>
        +execute(Game, Command) boolean
    }

    class ConcreteCommands {
        <<Go / Look / Back / Take / Drop / Items / Eat / Help / Quit>>
        +execute(Game, Command) boolean
    }

    Main ..> Game
    Game --> Parser
    Game --> Player
    Game --> CommandHandler : EnumMap 注册表
    Player --> Room : currentRoom & history
    Player o-- Item : inventory
    Room o-- Item : items
    TransporterRoom --|> Room : 继承
    Parser --> CommandWords
    Parser ..> Command
    CommandWords --> CommandWord
    Command --> CommandWord
    ConcreteCommands ..|> CommandHandler : 实现
```

---

## 5. 单元测试与质量保证（Issue #5）

在 `test/cn/edu/whut/sept/zuul/ZuulGameTest.java` 中基于 **JUnit 5** 编写了 10 组单元测试用例，并通过 `.github/workflows/ci-test.yml` 配置了 GitHub Actions 自动化编译、测试与命令行冒烟验证流程：

| 测试方法 | 验证目标 | 覆盖场景 |
| :--- | :--- | :--- |
| `testCommandWordsAndParser` | 命令词字典与文本解析器 | 合法指令、大小写兼容、未知指令、空白输入 |
| `testItemValidationAndDetails` | `Item` 参数校验与展示 | 正常构造、空名称/负重量异常抛出 |
| `testRoomExitsAndMultipleItems` | `Room` 出口与多物品管理 | 多物品增删查、忽略大小写匹配、总重统计 |
| `testPlayerMultiStepBack` | 多步 `back` 回退 | 连续移动后逐层回退至起点、起点再次回退边界 |
| `testBackCommandRejectsSecondWord` | `back` 反向测试 | 输入 `back west` 拒绝非法参数 |
| `testPlayerWeightLimitAndTakeDrop` | 负重控制与拾取/丢弃 | 正常拾取、超重拒绝、`drop` 单件、`drop all` 全部 |
| `testEatMagicCookieIncreasesMaxWeight` | 魔法饼干增重机制 | 未吃前超重失败 → `eat cookie` 增重至 1500 → 拾取成功 |
| `testTransporterRoomTeleportation` | 随机传送房间 | 进入传送房自动传送至普通房间、`getExit` 多态行为 |
| `testCommandPatternDispatchAndQuit` | 命令模式分发与退出 | `look`/`items`/`help`、`quit now` 拒绝、`quit` 退出 |
| `testGameInitializationHasMagicCookie` | 地图初始化校验 | 确认迷宫中已随机布置魔法饼干 |

---

## 6. 个人软件工程过程（PSP）与版本管理记录

本次开发严格遵循个人软件过程规范，采用 **Issue 拆解 → 功能分支开发 → 规范 Commit → Pull Request 合并并自动关闭 Issue** 的闭环迭代流程：

| 日期 | 阶段 | 分支名 | 关联 Issue | 主要交付内容 |
| :--- | :--- | :--- | :--- | :--- |
| 2026-12-24 | 项目初始化与规划 | `master` | `#1`～`#5` | Fork 模板仓库、登记仓库地址、拆解并创建 5 项开发 Issue |
| 2026-12-25 | 规范注释与代码标注 | `docs/javadoc-v2` | `Closes #1` | 补充全部 6 个源码 Javadoc、新增 `package-info.java`、修正乱码 |
| 2026-12-25 | 核心架构重构 | `refactor/command-pattern` | `Closes #2` | 引入 `CommandWord` 枚举、`CommandHandler` 接口与 `command` 子包 |
| 2026-12-25 | 功能扩充（一） | `feat/item-and-look` | `Closes #3` | 新增 `Item` 物品实体、扩展 `Room` 物品管理与 `LookCommand` |
| 2026-12-26 | 功能扩充（二） | `feat/player-back-transporter` | `Closes #4` | 抽离 `Player` 类、实现负重/背包/魔法饼干、多步 `back` 与 `TransporterRoom` |
| 2026-12-26 | 测试、CI 与报告收尾 | `test/unit-tests-and-report` | `Closes #5` | 编写 JUnit 5 单元测试、配置 GitHub Actions CI、完成 `REPORT.md` 与 `v1.0` 发布 |

---

## 7. 实训总结

通过对 `world-of-zuul` 样例工程从源码阅读、规范注释、架构重构到功能扩充与单元测试的全流程改造，可以明显体会到良好类设计（高内聚、低耦合、责任驱动与开闭原则）带来的收益：在完成第 2 阶段命令模式重构之后，后续新增 `look`、`back`、`take`、`drop`、`items`、`eat` 6 条指令时，主控分发方法 `Game.processCommand()` 保持零修改；抽离 `Player` 类后，背包、负重与历史回退逻辑边界清晰，也非常容易编写独立的 JUnit 单元测试。
