package cn.edu.whut.sept.zuul;

/**
 * 定义游戏支持的所有命令词枚举。
 *
 * <p>通过将命令关键字与对应的用户输入字符串绑定在枚举中，使游戏核心逻辑与
 * 具体自然语言文本解耦；未来修改命令语言或新增命令时，只需调整枚举定义与注册表，
 * 无需修改主控分发流程。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 2.0
 */
public enum CommandWord {
    /** 向指定方向移动。 */
    GO("go"),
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
