package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.Item;
import cn.edu.whut.sept.zuul.Player;

import java.util.List;

/**
 * 处理 {@code drop} 丢弃物品指令的命令处理器。
 *
 * <p>支持按名称丢弃随身携带的单件物品（例如 {@code drop book}），
 * 也支持通过 {@code drop all} 一次性丢弃全部随身物品到当前房间。</p>
 *
 * @version 4.0
 */
public class DropCommand implements CommandHandler {

    /**
     * 执行单件或全部物品的丢弃操作。
     *
     * @param game 当前游戏主控对象
     * @param command 包含物品名称或 {@code all} 的 {@code drop} 命令
     * @return 恒返回 {@code false}（不退出游戏）
     */
    @Override
    public boolean execute(Game game, Command command) {
        if (!command.hasSecondWord()) {
            System.out.println("Drop what? Specify an item name or 'all'.");
            return false;
        }

        String target = command.getSecondWord();
        Player player = game.getPlayer();

        if ("all".equalsIgnoreCase(target)) {
            List<Item> dropped = player.dropAllItems();
            if (dropped.isEmpty()) {
                System.out.println("You are not carrying any items.");
            } else {
                System.out.println("You dropped all " + dropped.size() + " item(s) in this room.");
            }
            return false;
        }

        Item droppedItem = player.dropItem(target);
        if (droppedItem == null) {
            System.out.println("You are not carrying '" + target + "'.");
        } else {
            System.out.println("You dropped: " + droppedItem.getDetailString());
        }
        return false;
    }
}
