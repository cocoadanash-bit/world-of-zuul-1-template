package cn.edu.whut.sept.zuul;

import cn.edu.whut.sept.zuul.command.CommandHandler;
import cn.edu.whut.sept.zuul.command.GoCommand;
import cn.edu.whut.sept.zuul.command.HelpCommand;
import cn.edu.whut.sept.zuul.command.LookCommand;
import cn.edu.whut.sept.zuul.command.QuitCommand;

import java.util.EnumMap;
import java.util.Map;

/**
 * “World of Zuul”应用程序的主控类。
 *
 * <p>本版本在命令模式重构基础上引入 {@link Item} 物品系统与 {@code look} 指令，
 * 支持房间存放任意数量物品并展示物品详情。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 3.0
 */
public class Game {
    /** 用于读取和解析用户终端输入的解析器。 */
    private final Parser parser;

    /** 存储“命令词枚举 -> 命令处理器”的映射表。 */
    private final Map<CommandWord, CommandHandler> commandHandlers;

    /** 记录玩家当前所在的房间。 */
    private Room currentRoom;

    /**
     * 创建游戏实例，初始化房间地图、物品布置、命令解析器与命令处理器注册表。
     */
    public Game() {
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
        commandHandlers.put(CommandWord.QUIT, new QuitCommand());
    }

    /**
     * 创建所有房间对象、连接各房间出口并在房间内布置初始物品。
     */
    private void createRooms() {
        Room outside = new Room("outside the main entrance of the university");
        Room theater = new Room("in a lecture theater");
        Room pub = new Room("in the campus pub");
        Room lab = new Room("in a computing lab");
        Room office = new Room("in the computing admin office");

        // 初始化房间出口
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);
        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);

        // 为各房间布置可交互物品
        outside.addItem(new Item("map", "a weathered campus map", 100));
        theater.addItem(new Item("notebook", "a thick software engineering notebook", 450));
        pub.addItem(new Item("mug", "a heavy ceramic coffee mug", 350));
        lab.addItem(new Item("usb", "a silver USB flash drive", 50));
        lab.addItem(new Item("manual", "a Java programming manual", 800));
        office.addItem(new Item("key", "a brass master key", 80));

        currentRoom = outside;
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
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type '" + CommandWord.HELP + "' if you need help.");
        System.out.println();
        System.out.println(currentRoom.getLongDescription());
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
     * 获取玩家当前所在的房间。
     *
     * @return 当前 {@link Room} 对象
     */
    public Room getCurrentRoom() {
        return currentRoom;
    }

    /**
     * 更新玩家当前所在的房间。
     *
     * @param currentRoom 新的当前 {@link Room} 对象
     */
    public void setCurrentRoom(Room currentRoom) {
        this.currentRoom = currentRoom;
    }

    /**
     * 输出当前游戏支持的全部合法命令词列表。
     */
    public void showCommands() {
        parser.showCommands();
    }
}
