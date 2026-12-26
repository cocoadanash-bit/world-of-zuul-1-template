# World of Zuul — 软件工程实践一

基于 `wutaise/world-of-zuul-1-template` 改进与扩充的 Java 文本探险游戏，完成了全层级 Javadoc 注释标注、基于命令模式与枚举的架构重构、4 项游戏功能扩充、JUnit 5 单元测试、GitHub Actions 持续集成以及实训报告编写。

> 详细的代码结构分析、重构前后 UML 类图、功能实现说明与个人软件过程记录请参见根目录下的 **[REPORT.md](./REPORT.md)**。

## 项目结构

```text
├── .github/workflows/
│   ├── linter.yml                # Super-Linter 代码规范检查工作流
│   └── ci-test.yml               # JDK 17 自动编译、JUnit 5 单元测试与 CLI 冒烟测试
├── src/cn/edu/whut/sept/zuul/
│   ├── Main.java                 # 程序入口
│   ├── Game.java                 # 游戏主控类（基于 EnumMap 命令注册表分发）
│   ├── Player.java               # 玩家类（当前位置、多步回退历史栈、背包与负重上限）
│   ├── Room.java                 # 房间类（出口映射与多物品管理）
│   ├── TransporterRoom.java      # 随机传送房间（继承自 Room）
│   ├── Item.java                 # 物品类（名称、描述、重量）
│   ├── Parser.java               # 命令解析器（支持无 I/O 的 parseLine 便于单测）
│   ├── Command.java              # 命令对象封装
│   ├── CommandWord.java          # 语言无关的命令词枚举
│   ├── CommandWords.java         # 命令词映射字典
│   ├── package-info.java         # 核心包 Javadoc 说明
│   └── command/                  # 命令模式处理器子包
│       ├── package-info.java
│       ├── CommandHandler.java   # 命令处理器接口
│       ├── GoCommand.java        # 移动与传送触发
│       ├── LookCommand.java      # 查看当前房间与物品
│       ├── BackCommand.java      # 多步逐层回退
│       ├── TakeCommand.java      # 拾取物品（含负重校验）
│       ├── DropCommand.java      # 丢弃单件或全部物品（drop all）
│       ├── ItemsCommand.java     # 展示房间与玩家随身物品及总重
│       ├── EatCommand.java       # 食用魔法饼干提升负重（eat cookie）
│       ├── HelpCommand.java      # 帮助信息
│       └── QuitCommand.java      # 退出游戏
├── test/cn/edu/whut/sept/zuul/
│   └── ZuulGameTest.java         # JUnit 5 单元测试套件（10 组用例）
├── REPORT.md                     # 实训任务报告（含 Mermaid UML 类图）
└── README.md                     # 项目说明文档
```

## 支持的游戏指令

| 指令 | 示例 | 功能说明 |
| :--- | :--- | :--- |
| `go <方向>` | `go south` | 向指定方向移动；进入传送房间会自动随机传送 |
| `look` | `look` | 查看当前房间描述、出口及房间内所有物品 |
| `back` | `back` | 沿历史路径回退一步，可连续使用直至返回起点 |
| `take <物品>` | `take map` | 拾取当前房间中的指定物品（受玩家最大负重上限约束） |
| `drop <物品\|all>` | `drop map` / `drop all` | 丢弃指定随身物品或一次性丢弃全部随身物品 |
| `items` | `items` | 打印当前房间内所有物品及总重、玩家背包所有物品及总重 |
| `eat cookie` | `eat cookie` | 食用背包或当前房间中的魔法饼干，最大负重上限 +500 |
| `help` | `help` | 显示游戏帮助与当前全部可用指令 |
| `quit` | `quit` | 退出游戏 |

## 编译与运行

需要 JDK 8 及以上版本（推荐 JDK 17）：

```bash
# 编译源码
mkdir -p out/main
javac -encoding UTF-8 -d out/main $(find src -name "*.java")

# 运行游戏
java -cp out/main cn.edu.whut.sept.zuul.Main
```

单元测试由 `.github/workflows/ci-test.yml` 在每次提交和 Pull Request 时自动通过 JUnit 5 运行验证。
