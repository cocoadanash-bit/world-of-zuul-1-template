package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;

/**
 * 处理 {@code look} 查看指令的命令处理器。
 *
 * <p>向玩家重新展示当前所在房间的完整描述、所有可用出口以及房间内的全部物品信息。</p>
 *
 * @version 3.0
 */
public class LookCommand implements CommandHandler {

    /**
     * 打印当前房间的完整信息与室内物品列表。
     *
     * @param game 当前游戏主控对象
     * @param command 用户输入的 {@code look} 命令
     * @return 恒返回 {@code false}（不退出游戏）
     */
    @Override
    public boolean execute(Game game, Command command) {
        System.out.println(game.getCurrentRoom().getLongDescription());
        return false;
    }
}
