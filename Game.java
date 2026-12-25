package cn.edu.whut.sept.zuul;

/**
 * “World of Zuul”应用程序的主控类。
 *
 * <p>《World of Zuul》是一款简单的文本冒险游戏，用户可以在若干房间组成的迷宫中探险。
 * 要启动游戏，需创建 {@code Game} 实例并调用 {@link #play()} 方法。</p>
 *
 * <p>{@code Game} 实例负责初始化迷宫中的所有房间与出口连接，创建命令解析器
 * {@link Parser} 接收用户输入，并在主循环中分派和执行各类游戏指令。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Game {
    /** 用于读取和解析用户终端输入的解析器。 */
    private Parser parser;

    /** 记录玩家当前所在的房间。 */
    private Room currentRoom;

    /**
     * 创建游戏实例，初始化房间地图与命令解析器。
     */
    public Game() {
        createRooms();
        parser = new Parser();
    }

    /**
     * 创建所有房间对象并连接各房间出口，构建初始游戏迷宫。
     */
    private void createRooms() {
        Room outside;
        Room theater;
        Room pub;
        Room lab;
        Room office;

        // 创建各个房间实例
        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");

        // 初始化各房间之间的出口连接
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);

        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);

        // 游戏起点设定在大学主入口外
        currentRoom = outside;
    }

    /**
     * 启动游戏主控循环，持续读取并执行用户命令，直到用户输入退出指令。
     */
    public void play() {
        printWelcome();

        // 主命令循环：不断读取并处理命令，直到满足退出条件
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
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(currentRoom.getLongDescription());
    }

    /**
     * 根据解析后的命令对象分派并执行对应的游戏指令。
     *
     * @param command 待处理的游戏指令，由解析器从用户输入内容生成
     * @return 如果执行的是游戏结束指令，则返回 {@code true}，否则返回 {@code false}
     */
    private boolean processCommand(Command command) {
        boolean wantToQuit = false;

        if (command.isUnknown()) {
            System.out.println("I don't know what you mean...");
            return false;
        }

        String commandWord = command.getCommandWord();
        if (commandWord.equals("help")) {
            printHelp();
        } else if (commandWord.equals("go")) {
            goRoom(command);
        } else if (commandWord.equals("quit")) {
            wantToQuit = quit(command);
        }
        return wantToQuit;
    }

    /**
     * 执行 {@code help} 指令，在终端打印游戏背景提示与可用命令列表。
     */
    private void printHelp() {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        parser.showCommands();
    }

    /**
     * 执行 {@code go} 指令，尝试向当前房间的指定方向出口移动。
     *
     * <p>若该方向连接了另一个房间，则更新当前房间并输出新房间描述；
     * 若未指定方向或该方向无出口，则打印相应提示信息。</p>
     *
     * @param command 包含目标移动方向的 {@code go} 命令对象
     */
    private void goRoom(Command command) {
        if (!command.hasSecondWord()) {
            // 若缺少方向参数，则提示用户补充目的地
            System.out.println("Go where?");
            return;
        }

        String direction = command.getSecondWord();

        // 尝试从当前房间离开前往目标方向
        Room nextRoom = currentRoom.getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
        } else {
            currentRoom = nextRoom;
            System.out.println(currentRoom.getLongDescription());
        }
    }

    /**
     * 执行 {@code quit} 指令，判断用户是否确认退出游戏。
     *
     * <p>如果用户在 {@code quit} 后附加了多余参数，则询问用户并取消本次退出。</p>
     *
     * @param command 用户输入的 {@code quit} 命令对象
     * @return 如果确认退出游戏则返回 {@code true}，否则返回 {@code false}
     */
    private boolean quit(Command command) {
        if (command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        } else {
            return true;
        }
    }
}
