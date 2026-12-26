package cn.edu.whut.sept.zuul;

/**
 * 定义游戏支持的所有命令词枚举。
 *
 * <p>通过将命令关键字与用户输入字符串封装在枚举中，实现命令文本与游戏核心逻辑解耦。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 4.0
 */
public enum CommandWord {
    /** 向指定方向移动。 */
    GO("go"),
    /** 查看当前房间的详细信息及所有物品。 */
    LOOK("look"),
    /** 沿历史路径回退到上一个房间。 */
    BACK("back"),
    /** 拾取当前房间中的指定物品。 */
    TAKE("take"),
    /** 丢弃随身携带的指定物品或全部物品。 */
    DROP("drop"),
    /** 查看当前房间与玩家随身携带的所有物品及总重量。 */
    ITEMS("items"),
    /** 食用物品（如魔法饼干 {@code eat cookie}）。 */
    EAT("eat"),
    /** 退出当前游戏。 */
    QUIT("quit"),
    /** 查看帮助信息与可用命令列表。 */
    HELP("help"),
    /** 未被识别的未知命令占位值。 */
    UNKNOWN("?");

    /** 与该命令枚举对应的用户输入字符串。 */
    private final String commandString;

    /**
     * 使用对应的命令文本初始化命令词枚举。
     *
     * @param commandString 用户在控制台输入的命令关键字
     */
    CommandWord(String commandString) {
        this.commandString = commandString;
    }

    /**
     * 获取该枚举对应的命令文本字符串。
     *
     * @return 命令关键字字符串
     */
    @Override
    public String toString() {
        return commandString;
    }
}
