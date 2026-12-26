package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.Player;
import cn.edu.whut.sept.zuul.Room;

/**
 * 处理 {@code back} 回退指令的命令处理器。
 *
 * <p>基于 {@link Player} 内部维护的历史栈，支持重复输入逐层回退，直至返回游戏起点。</p>
 *
 * @version 4.0
 */
public class BackCommand implements CommandHandler {

    /**
     * 执行单步回退操作；若携带多余参数或已在起点则输出提示。
     *
     * @param game 当前游戏主控对象
     * @param command 用户输入的 {@code back} 命令
     * @return 恒返回 {@code false}（不退出游戏）
     */
    @Override
    public boolean execute(Game game, Command command) {
        if (command.hasSecondWord()) {
            System.out.println("Back does not take a second word.");
            return false;
        }

        Player player = game.getPlayer();
        Room previousRoom = player.goBack();
        if (previousRoom == null) {
            System.out.println("You are already at the starting room and cannot go back further.");
        } else {
            System.out.println("You went back.");
            System.out.println(previousRoom.getLongDescription());
        }
        return false;
    }
}
