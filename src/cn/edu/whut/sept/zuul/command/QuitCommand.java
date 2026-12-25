package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;

/**
 * 处理 {@code quit} 退出指令的命令处理器。
 *
 * <p>当且仅当 {@code quit} 命令不带多余参数时触发游戏结束。</p>
 *
 * @version 2.0
 */
public class QuitCommand implements CommandHandler {

    /**
     * 校验退出命令参数并返回是否退出游戏的标志。
     *
     * @param game 当前游戏主控对象
     * @param command 用户输入的 {@code quit} 命令
     * @return 无多余参数时返回 {@code true} 结束游戏，否则提示并返回 {@code false}
     */
    @Override
    public boolean execute(Game game, Command command) {
        if (command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        return true;
    }
}
