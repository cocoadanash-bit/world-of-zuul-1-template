package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.Room;

/**
 * 处理 {@code go} 移动指令的命令处理器。
 *
 * <p>根据命令第二参数指定的方向尝试进入相邻房间；若方向缺失或不存在对应出口，
 * 则输出相应的提示信息。</p>
 *
 * @version 2.0
 */
public class GoCommand implements CommandHandler {

    /**
     * 执行房间移动逻辑。
     *
     * @param game 当前游戏主控对象
     * @param command 包含目标方向参数的 {@code go} 命令
     * @return 恒返回 {@code false}（不退出游戏）
     */
    @Override
    public boolean execute(Game game, Command command) {
        if (!command.hasSecondWord()) {
            System.out.println("Go where?");
            return false;
        }

        String direction = command.getSecondWord();
        Room nextRoom = game.getCurrentRoom().getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
        } else {
            game.setCurrentRoom(nextRoom);
            System.out.println(game.getCurrentRoom().getLongDescription());
        }
        return false;
    }
}
