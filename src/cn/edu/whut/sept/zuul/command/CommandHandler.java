package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;

/**
 * 游戏命令处理器接口（命令模式抽象）。
 *
 * <p>每一种游戏指令对应一个实现了该接口的处理器类。{@link Game} 通过命令注册表
 * 将 {@link cn.edu.whut.sept.zuul.CommandWord} 映射到具体处理器实例，
 * 从而在新增命令时无需修改核心分发逻辑，符合开闭原则。</p>
 *
 * @version 2.0
 */
@FunctionalInterface
public interface CommandHandler {

    /**
     * 执行具体的游戏指令逻辑。
     *
     * @param game 当前游戏主控上下文对象
     * @param command 解析后的用户输入命令
     * @return 若执行后应终止游戏主循环则返回 {@code true}，否则返回 {@code false}
     */
    boolean execute(Game game, Command command);
}
