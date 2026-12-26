package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.Player;

/**
 * 处理 {@code eat} 食用指令的命令处理器。
 *
 * <p>当玩家执行 {@code eat cookie} 且背包或当前房间中存在魔法饼干（{@code cookie}）时，
 * 消耗魔法饼干并提升玩家的最大负重能力。</p>
 *
 * @version 4.0
 */
public class EatCommand implements CommandHandler {
    /** 每食用一块魔法饼干增加的负重上限（单位：克）。 */
    public static final int MAGIC_COOKIE_WEIGHT_BONUS = 500;

    /**
     * 执行食用物品逻辑。
     *
     * @param game 当前游戏主控对象
     * @param command 包含目标食物名称的 {@code eat} 命令
     * @return 恒返回 {@code false}（不退出游戏）
     */
    @Override
    public boolean execute(Game game, Command command) {
        if (!command.hasSecondWord()) {
            System.out.println("Eat what?");
            return false;
        }

        String target = command.getSecondWord();
        if (!"cookie".equalsIgnoreCase(target)) {
            System.out.println("You cannot eat '" + target + "'.");
            return false;
        }

        Player player = game.getPlayer();
        if (player.eatMagicCookie(MAGIC_COOKIE_WEIGHT_BONUS)) {
            System.out.println("You ate the magic cookie! Your max carrying weight increased to "
                    + player.getMaxWeight() + ".");
        } else {
            System.out.println("There is no magic cookie in your bag or in this room.");
        }
        return false;
    }
}
