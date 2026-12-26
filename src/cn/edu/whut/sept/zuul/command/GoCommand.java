package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.Player;
import cn.edu.whut.sept.zuul.Room;
import cn.edu.whut.sept.zuul.TransporterRoom;

/**
 * 处理 {@code go} 移动指令的命令处理器。
 *
 * <p>根据方向参数移动玩家至相邻房间并记录移动历史；若目标房间为
 * {@link TransporterRoom}，则立即触发随机传送机制。</p>
 *
 * @version 4.0
 */
public class GoCommand implements CommandHandler {

    /**
     * 执行房间移动与传送触发逻辑。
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

        Player player = game.getPlayer();
        String direction = command.getSecondWord();
        Room nextRoom = player.getCurrentRoom().getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
            return false;
        }

        // 若进入传送房间，则随机传送到其他目标房间
        if (nextRoom instanceof TransporterRoom) {
            TransporterRoom transporter = (TransporterRoom) nextRoom;
            System.out.println("You entered " + transporter.getShortDescription() + "!");
            System.out.println("A flash of light surrounds you... You have been teleported!");
            nextRoom = transporter.getRandomDestination();
        }

        player.moveTo(nextRoom);
        System.out.println(player.getCurrentRoom().getLongDescription());
        return false;
    }
}
