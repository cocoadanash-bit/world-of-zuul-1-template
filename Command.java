package cn.edu.whut.sept.zuul;

/**
 * 表示用户输入的单条游戏命令的数据封装类。
 *
 * <p>每条命令由两个字符串组成：命令词（{@code commandWord}）和可选的第二参数词
 * （{@code secondWord}）。例如输入 {@code "go east"} 时，命令词为 {@code "go"}，
 * 第二参数词为 {@code "east"}。若用户输入的命令未被识别，则 {@code commandWord} 为 {@code null}。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Command {
    /** 命令的主动词；若为非法或未识别命令，则该值为 {@code null}。 */
    private String commandWord;

    /** 命令的附加参数词（如移动方向）；若未输入第二个词，则为 {@code null}。 */
    private String secondWord;

    /**
     * 构造一个命令对象，保存主命令词与可选的第二参数词。
     *
     * @param firstWord 命令的第一个词；若命令不被游戏识别，应传入 {@code null}
     * @param secondWord 命令的第二个词；若没有附加参数，可传入 {@code null}
     */
    public Command(String firstWord, String secondWord) {
        this.commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 获取该命令的主命令词。
     *
     * @return 主命令词字符串；若为未知命令则返回 {@code null}
     */
    public String getCommandWord() {
        return commandWord;
    }

    /**
     * 获取该命令的第二参数词。
     *
     * @return 第二参数词字符串；若命令不包含第二个词则返回 {@code null}
     */
    public String getSecondWord() {
        return secondWord;
    }

    /**
     * 判断当前命令是否为未知（无效）命令。
     *
     * @return 若主命令词为 {@code null} 则返回 {@code true}，否则返回 {@code false}
     */
    public boolean isUnknown() {
        return commandWord == null;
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
