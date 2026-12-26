package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * “World of Zuul”核心模块与扩展功能的 JUnit 5 单元测试类。
 *
 * <p>覆盖命令解析与枚举映射、物品校验与房间多物品管理、玩家多步回退、
 * 背包负重限制、魔法饼干增重、随机传送房间以及命令模式主控分发逻辑。</p>
 *
 * @version 5.0
 */
public class ZuulGameTest {

    private Game game;
    private Parser parser;

    /**
     * 每个测试方法执行前使用固定随机种子初始化游戏实例，保证测试结果可复现。
     */
    @BeforeEach
    public void setUp() {
        game = new Game(new Random(42L));
        parser = new Parser();
    }

    /**
     * 测试合法命令词识别、大小写不敏感解析、未知命令与空输入处理。
     */
    @Test
    public void testCommandWordsAndParser() {
        CommandWords words = new CommandWords();
        assertTrue(words.isCommand("go"));
        assertTrue(words.isCommand("LOOK"));
        assertTrue(words.isCommand("back"));
        assertTrue(words.isCommand("take"));
        assertTrue(words.isCommand("drop"));
        assertTrue(words.isCommand("items"));
        assertTrue(words.isCommand("eat"));
        assertFalse(words.isCommand("fly"));
        assertFalse(words.isCommand(null));

        Command valid = parser.parseLine("go east");
        assertFalse(valid.isUnknown());
        assertEquals(CommandWord.GO, valid.getCommandWord());
        assertEquals("east", valid.getSecondWord());

        Command unknown = parser.parseLine("jump high");
        assertTrue(unknown.isUnknown());
        assertEquals(CommandWord.UNKNOWN, unknown.getCommandWord());

        Command empty = parser.parseLine("   ");
        assertTrue(empty.isUnknown());
        assertFalse(empty.hasSecondWord());
    }

    /**
     * 测试 Item 构造参数校验及详情文本生成。
     */
    @Test
    public void testItemValidationAndDetails() {
        Item book = new Item("book", "a software engineering textbook", 600);
        assertEquals("book", book.getName());
        assertEquals("a software engineering textbook", book.getDescription());
        assertEquals(600, book.getWeight());
        assertTrue(book.getDetailString().contains("book"));
        assertTrue(book.getDetailString().contains("600"));

        assertThrows(IllegalArgumentException.class, () -> new Item("", "invalid", 100));
        assertThrows(IllegalArgumentException.class, () -> new Item("rock", "heavy", -10));
    }

    /**
     * 测试 Room 的出口管理与任意数量物品的增删查及总重量计算。
     */
    @Test
    public void testRoomExitsAndMultipleItems() {
        Room roomA = new Room("in room A");
        Room roomB = new Room("in room B");
        roomA.setExit("north", roomB);

        assertEquals(roomB, roomA.getExit("north"));
        assertNull(roomA.getExit("south"));

        roomA.addItem(new Item("pen", "a blue fountain pen", 30));
        roomA.addItem(new Item("laptop", "a lightweight laptop", 1200));

        assertEquals(2, roomA.getItems().size());
        assertEquals(1230, roomA.getTotalItemWeight());
        assertNotNull(roomA.findItem("PEN"));
        assertTrue(roomA.getLongDescription().contains("laptop"));

        Item removed = roomA.removeItem("pen");
        assertNotNull(removed);
        assertEquals(1, roomA.getItems().size());
        assertEquals(1200, roomA.getTotalItemWeight());
    }

    /**
     * 测试玩家移动历史栈与多步 back 逐层回退至起点，以及起点继续回退的边界情况。
     */
    @Test
    public void testPlayerMultiStepBack() {
        Room start = game.getCurrentRoom();
        assertFalse(game.getPlayer().canGoBack());

        // 依次移动：outside -> south (lab) -> east (office)
        game.processCommand(parser.parseLine("go south"));
        Room lab = game.getCurrentRoom();
        assertTrue(lab.getShortDescription().contains("computing lab"));

        game.processCommand(parser.parseLine("go east"));
        Room office = game.getCurrentRoom();
        assertTrue(office.getShortDescription().contains("admin office"));
        assertEquals(2, game.getPlayer().getHistorySize());

        // 第一次 back 回到 lab
        game.processCommand(parser.parseLine("back"));
        assertEquals(lab, game.getCurrentRoom());

        // 第二次 back 回到起点 outside
        game.processCommand(parser.parseLine("back"));
        assertEquals(start, game.getCurrentRoom());
        assertFalse(game.getPlayer().canGoBack());

        // 起点再次 back 保持原地不动
        game.processCommand(parser.parseLine("back"));
        assertEquals(start, game.getCurrentRoom());
    }

    /**
     * 反向测试：back 命令附带第二参数时不应触发回退。
     */
    @Test
    public void testBackCommandRejectsSecondWord() {
        game.processCommand(parser.parseLine("go east"));
        Room theater = game.getCurrentRoom();

        game.processCommand(parser.parseLine("back west"));
        assertEquals(theater, game.getCurrentRoom());
    }

    /**
     * 测试玩家背包负重限制、take 拾取、超重拒绝、drop 单件丢弃与 drop all 全部丢弃。
     */
    @Test
    public void testPlayerWeightLimitAndTakeDrop() {
        Player player = game.getPlayer();
        assertEquals(Game.DEFAULT_MAX_WEIGHT, player.getMaxWeight());

        // 在起点拾取 map (100g)
        game.processCommand(parser.parseLine("take map"));
        assertEquals(100, player.getCurrentWeight());
        assertNull(game.getCurrentRoom().findItem("map"));

        // 进入 lab，拾取 manual (800g) 与 usb (50g) -> 总重 950g <= 1000g
        game.processCommand(parser.parseLine("go south"));
        game.processCommand(parser.parseLine("take manual"));
        game.processCommand(parser.parseLine("take usb"));
        assertEquals(950, player.getCurrentWeight());

        // 在 lab 放入一件 200g 物品，拾取应因超重（950+200 > 1000）被拒绝
        game.getCurrentRoom().addItem(new Item("brick", "a heavy red brick", 200));
        game.processCommand(parser.parseLine("take brick"));
        assertEquals(950, player.getCurrentWeight());
        assertNotNull(game.getCurrentRoom().findItem("brick"));

        // 丢弃单件物品 map
        game.processCommand(parser.parseLine("drop map"));
        assertEquals(850, player.getCurrentWeight());
        assertNotNull(game.getCurrentRoom().findItem("map"));

        // 丢弃全部物品
        game.processCommand(parser.parseLine("drop all"));
        assertEquals(0, player.getCurrentWeight());
        assertTrue(player.getInventory().isEmpty());
    }

    /**
     * 测试食用魔法饼干（eat cookie）后最大负重提升，原本超重物品变为可拾取。
     */
    @Test
    public void testEatMagicCookieIncreasesMaxWeight() {
        Player player = game.getPlayer();
        Room start = game.getCurrentRoom();

        // 在当前房间放置超重物品与魔法饼干
        start.addItem(new Item("statue", "a bronze statue", 1200));
        start.addItem(new Item("cookie", "a glowing magic cookie", 50));

        // 未吃饼干前无法拾取 1200g 雕像
        game.processCommand(parser.parseLine("take statue"));
        assertEquals(0, player.getCurrentWeight());

        // 吃掉魔法饼干后负重上限由 1000 提升至 1500
        game.processCommand(parser.parseLine("eat cookie"));
        assertEquals(1500, player.getMaxWeight());
        assertNull(start.findItem("cookie"));

        // 再次拾取雕像应成功
        game.processCommand(parser.parseLine("take statue"));
        assertEquals(1200, player.getCurrentWeight());
    }

    /**
     * 测试随机传送房间 TransporterRoom：玩家进入后会被传送到候选普通房间之一。
     */
    @Test
    public void testTransporterRoomTeleportation() {
        List<Room> normalRooms = game.getNormalRooms();

        // 路径：outside -> south (lab) -> east (office) -> south (transporter)
        game.processCommand(parser.parseLine("go south"));
        game.processCommand(parser.parseLine("go east"));
        game.processCommand(parser.parseLine("go south"));

        Room landed = game.getCurrentRoom();
        assertFalse(landed instanceof TransporterRoom);
        assertTrue(normalRooms.contains(landed));

        // 单独测试 TransporterRoom 的 getExit 多态行为
        Room targetA = new Room("target A");
        Room targetB = new Room("target B");
        TransporterRoom transporter = new TransporterRoom(
                "test transporter",
                Arrays.asList(targetA, targetB),
                new Random(1L)
        );
        Room destination = transporter.getExit("north");
        assertTrue(destination == targetA || destination == targetB);
    }

    /**
     * 测试命令模式分派 look、items、help 以及 quit 带/不带参数的退出控制。
     */
    @Test
    public void testCommandPatternDispatchAndQuit() {
        assertFalse(game.processCommand(parser.parseLine("look")));
        assertFalse(game.processCommand(parser.parseLine("items")));
        assertFalse(game.processCommand(parser.parseLine("help")));
        assertFalse(game.processCommand(parser.parseLine("quit now")));
        assertTrue(game.processCommand(parser.parseLine("quit")));
    }

    /**
     * 测试游戏初始化时已在某个房间随机布置了魔法饼干。
     */
    @Test
    public void testGameInitializationHasMagicCookie() {
        boolean foundCookie = false;
        for (Room room : game.getNormalRooms()) {
            if (room.findItem("cookie") != null) {
                foundCookie = true;
                break;
            }
        }
        assertTrue(foundCookie);
    }
}
