package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.Item;
import cn.edu.whut.sept.zuul.Player;
import cn.edu.whut.sept.zuul.Room;

/**
 * 处理 {@code take} 拾取物品指令的命令处理器。
 *
 * <p>从当前房间拾取指定名称的物品放入玩家背包；若物品不存在或超出玩家最大负重上限，
 * 则拒绝拾取并给出明确提示。</p>
 *
 * @version 4.0
 */
public class TakeCommand implements CommandHandler {

    /**
     * 执行物品拾取与负重校验逻辑。
     *
     * @param game 当前游戏主控对象
     * @param command 包含目标物品名称的 {@code take} 命令
     * @return 恒返回 {@code false}（不退出游戏）
     */
    @Override
    public boolean execute(Game game, Command command) {
        if (!command.hasSecondWord()) {
            System.out.println("Take what?");
            return false;
        }

        String itemName = command.getSecondWord();
        Player player = game.getPlayer();
        Room room = player.getCurrentRoom();
        Item item = room.findItem(itemName);

        if (item == null) {
            System.out.println("There is no item named '" + itemName + "' in this room.");
            return false;
        }

        if (!player.canCarry(item)) {
            System.out.println("Cannot pick up '" + item.getName() + "' (weight: "
                    + item.getWeight() + "). Exceeds max carrying weight ("
                    + player.getCurrentWeight() + " / " + player.getMaxWeight() + ").");
            return false;
        }

        room.removeItem(itemName);
        player.pickUpItem(item);
        System.out.println("You picked up: " + item.getDetailString());
        System.out.println("Current carrying weight: " + player.getCurrentWeight()
                + " / " + player.getMaxWeight());
        return false;
    }
}
