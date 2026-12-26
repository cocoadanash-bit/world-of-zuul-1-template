package cn.edu.whut.sept.zuul;

import cn.edu.whut.sept.zuul.command.BackCommand;
import cn.edu.whut.sept.zuul.command.CommandHandler;
import cn.edu.whut.sept.zuul.command.DropCommand;
import cn.edu.whut.sept.zuul.command.EatCommand;
import cn.edu.whut.sept.zuul.command.GoCommand;
import cn.edu.whut.sept.zuul.command.HelpCommand;
import cn.edu.whut.sept.zuul.command.ItemsCommand;
import cn.edu.whut.sept.zuul.command.LookCommand;
import cn.edu.whut.sept.zuul.command.QuitCommand;
import cn.edu.whut.sept.zuul.command.TakeCommand;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * “World of Zuul”应用程序的主控类。
 *
 * <p>本版本完成了架构重构与核心功能扩展：
 * <ul>
 *   <li>通过 {@link CommandWord} 枚举与 {@link CommandHandler} 注册表解耦命令分发；</li>
 *   <li>引入独立 {@link Player} 类管理玩家位置、多步回退历史栈与背包负重；</li>
 *   <li>新增 {@link Item} 物品系统、魔法饼干与 {@link TransporterRoom} 随机传送房间。</li>
 * </ul></p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 4.0
 */
public class Game {
    /** 玩家默认最大负重上限（单位：克）。 */
    public static final int DEFAULT_MAX_WEIGHT = 1000;

    /** 用于读取和解析用户终端输入的解析器。 */
    private final Parser parser;

    /** 存储“命令词枚举 -> 命令处理器”的映射表。 */
    private final Map<CommandWord, CommandHandler> commandHandlers;

    /** 玩家对象，封装位置、背包、负重与回退历史。 */
    private Player player;

    /** 记录迷宫中所有普通房间的列表。 */
    private List<Room> normalRooms;

    /** 随机数生成器，用于随机放置魔法饼干与驱动传送房间。 */
    private final Random random;

    /**
     * 使用默认随机源创建游戏实例。
     */
    public Game() {
        this(new Random());
    }

    /**
     * 使用指定随机源创建游戏实例（便于单元测试复现确定性场景）。
     *
     * @param random 随机数生成器
     */
    public Game(Random random) {
        this.random = (random == null) ? new Random() : random;
        this.parser = new Parser();
        this.commandHandlers = new EnumMap<>(CommandWord.class);
        createRooms();
        registerCommands();
    }

    /**
     * 注册当前版本支持的全部命令处理器。
     */
    private void registerCommands() {
        commandHandlers.put(CommandWord.HELP, new HelpCommand());
        commandHandlers.put(CommandWord.GO, new GoCommand());
        commandHandlers.put(CommandWord.LOOK, new LookCommand());
        commandHandlers.put(CommandWord.BACK, new BackCommand());
        commandHandlers.put(CommandWord.TAKE, new TakeCommand());
        commandHandlers.put(CommandWord.DROP, new DropCommand());
        commandHandlers.put(CommandWord.ITEMS, new ItemsCommand());
        commandHandlers.put(CommandWord.EAT, new EatCommand());
        commandHandlers.put(CommandWord.QUIT, new QuitCommand());
    }

    /**
     * 创建所有房间（含随机传送房间）、连接出口、布置初始物品与魔法饼干，并初始化玩家。
     */
    private void createRooms() {
        Room outside = new Room("outside the main entrance of the university");
        Room theater = new Room("in a lecture theater");
        Room pub = new Room("in the campus pub");
        Room lab = new Room("in a computing lab");
        Room office = new Room("in the computing admin office");

        normalRooms = Arrays.asList(outside, theater, pub, lab, office);
        TransporterRoom transporter = new TransporterRoom(
                "in a mysterious magic transporter chamber",
                normalRooms,
                random
        );

        // 初始化房间出口
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);
        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);
        office.setExit("south", transporter);

        // 为各房间布置初始物品
        outside.addItem(new Item("map", "a weathered campus map", 100));
        theater.addItem(new Item("notebook", "a thick software engineering notebook", 450));
        pub.addItem(new Item("mug", "a heavy ceramic coffee mug", 350));
        lab.addItem(new Item("usb", "a silver USB flash drive", 50));
        lab.addItem(new Item("manual", "a Java programming manual", 800));
        office.addItem(new Item("key", "a brass master key", 80));

        // 在随机房间中放置魔法饼干（eat cookie 后增加负重能力）
        List<Room> cookieCandidates = Arrays.asList(theater, pub, lab, office);
        Room cookieRoom = cookieCandidates.get(random.nextInt(cookieCandidates.size()));
        cookieRoom.addItem(new Item("cookie", "a glowing magic cookie that boosts max weight", 50));

        // 初始化玩家起点与默认最大负重
        player = new Player("Explorer", outside, DEFAULT_MAX_WEIGHT);
    }

    /**
     * 启动游戏主控循环，持续读取并执行用户命令，直到用户输入退出指令。
     */
    public void play() {
        printWelcome();

        boolean finished = false;
        while (!finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 向用户打印游戏开场欢迎信息及起始房间描述。
     */
    private void printWelcome() {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is an enhanced text adventure game.");
        System.out.println("Player: " + player.getName()
                + " | Max carrying weight: " + player.getMaxWeight());
        System.out.println("Type '" + CommandWord.HELP + "' if you need help.");
        System.out.println();
        System.out.println(player.getCurrentRoom().getLongDescription());
    }

    /**
     * 根据命令注册表分派并执行对应的命令处理器。
     *
     * @param command 待处理的游戏指令
     * @return 如果执行的是游戏结束指令，则返回 {@code true}，否则返回 {@code false}
     */
    public boolean processCommand(Command command) {
        if (command == null || command.isUnknown()) {
            System.out.println("I don't know what you mean...");
            return false;
        }

        CommandHandler handler = commandHandlers.get(command.getCommandWord());
        if (handler == null) {
            System.out.println("I don't know what you mean...");
            return false;
        }
        return handler.execute(this, command);
    }

    /**
     * 获取当前游戏中的玩家对象。
     *
     * @return {@link Player} 实例
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * 获取玩家当前所在的房间。
     *
     * @return 当前 {@link Room} 对象
     */
    public Room getCurrentRoom() {
        return player.getCurrentRoom();
    }

    /**
     * 获取所有普通房间的只读列表。
     *
     * @return 普通房间列表
     */
    public List<Room> getNormalRooms() {
        return Collections.unmodifiableList(normalRooms);
    }

    /**
     * 获取命令解析器实例。
     *
     * @return {@link Parser} 实例
     */
    public Parser getParser() {
        return parser;
    }

    /**
     * 输出当前游戏支持的全部合法命令词列表。
     */
    public void showCommands() {
        parser.showCommands();
    }
}
