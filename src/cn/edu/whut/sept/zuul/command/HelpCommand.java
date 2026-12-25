package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;

/**
 * 处理 {@code help} 指令的命令处理器。
 *
 * <p>向玩家展示游戏背景提示与当前支持的全部可用命令列表。</p>
 *
 * @version 2.0
 */
public class HelpCommand implements CommandHandler {

    /**
     * 打印帮助信息并继续游戏。
     *
     * @param game 当前游戏主控对象
     * @param command 用户输入的 {@code help} 命令
     * @return 恒返回 {@code false}（不退出游戏）
     */
    @Override
    public boolean execute(Game game, Command command) {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        game.showCommands();
        return false;
    }
}
