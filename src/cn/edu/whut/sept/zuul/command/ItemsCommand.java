package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.Player;

/**
 * 处理 {@code items} 指令的命令处理器。
 *
 * <p>同时输出当前房间内所有物品及其总重量，以及玩家随身携带的所有物品及其总重量。</p>
 *
 * @version 4.0
 */
public class ItemsCommand implements CommandHandler {

    /**
     * 打印当前房间物品清单与玩家背包物品清单。
     *
     * @param game 当前游戏主控对象
     * @param command 用户输入的 {@code items} 命令
     * @return 恒返回 {@code false}（不退出游戏）
     */
    @Override
    public boolean execute(Game game, Command command) {
        Player player = game.getPlayer();
        System.out.println("=== Room Items ===");
        System.out.println(player.getCurrentRoom().getItemsString());
        System.out.println("=== Player Inventory ===");
        System.out.println(player.getInventoryString());
        return false;
    }
}
