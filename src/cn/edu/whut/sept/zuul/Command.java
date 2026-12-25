package cn.edu.whut.sept.zuul;

/**
 * 表示用户输入的单条游戏命令的数据封装类。
 *
 * <p>每条命令由命令词枚举（{@link CommandWord}）和可选的第二参数词
 * （{@code secondWord}）组成。若输入无法识别，则命令词为 {@link CommandWord#UNKNOWN}。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 2.0
 */
public class Command {
    /** 命令对应的枚举类型；未知命令表示为 {@link CommandWord#UNKNOWN}。 */
    private final CommandWord commandWord;

    /** 命令的附加参数词（如移动方向）；若无第二参数则为 {@code null}。 */
    private final String secondWord;

    /**
     * 构造一个命令对象。
     *
     * @param commandWord 命令词枚举；若传入 {@code null} 将自动归一化为 {@link CommandWord#UNKNOWN}
     * @param secondWord 命令的第二参数词；若没有附加参数，可传入 {@code null}
     */
    public Command(CommandWord commandWord, String secondWord) {
        this.commandWord = (commandWord == null) ? CommandWord.UNKNOWN : commandWord;
        this.secondWord = secondWord;
    }

    /**
     * 获取该命令的主命令词枚举。
     *
     * @return 主命令词 {@link CommandWord}
     */
    public CommandWord getCommandWord() {
        return commandWord;
    }

    /**
     * 获取该命令的第二参数词。
     *
     * @return 第二参数词字符串；若不存在则返回 {@code null}
     */
    public String getSecondWord() {
        return secondWord;
    }

    /**
     * 判断当前命令是否为未知命令。
     *
     * @return 若命令词为 {@link CommandWord#UNKNOWN} 则返回 {@code true}，否则返回 {@code false}
     */
    public boolean isUnknown() {
        return commandWord == CommandWord.UNKNOWN;
    }

    /**
     * 判断当前命令是否包含第二参数词。
     *
     * @return 若存在第二参数词则返回 {@code true}，否则返回 {@code false}
     */
    public boolean hasSecondWord() {
        return secondWord != null;
    }
}
