package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 文本命令解析器类。
 *
 * <p>负责从标准输入流读取用户键入的整行文本，拆分为最多两个单词，
 * 并借助 {@link CommandWords} 将首词映射为 {@link CommandWord} 枚举，
 * 最终构造并返回 {@link Command} 对象。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 2.0
 */
public class Parser {
    /** 持有全部合法命令词映射的字典对象。 */
    private final CommandWords commands;

    /** 用于读取控制台用户输入的扫描器。 */
    private final Scanner reader;

    /**
     * 创建命令解析器并初始化标准输入读取器。
     */
    public Parser() {
        this.commands = new CommandWords();
        this.reader = new Scanner(System.in);
    }

    /**
     * 从终端读取一行用户输入并解析为 {@link Command} 对象。
     *
     * @return 解析得到的 {@link Command} 对象
     */
    public Command getCommand() {
        System.out.print("> ");
        String inputLine = reader.nextLine();
        return parseLine(inputLine);
    }

    /**
     * 将单行文本解析为 {@link Command} 对象，便于脱离控制台进行单元测试。
     *
     * @param inputLine 用户输入的一行原始命令文本
     * @return 解析得到的 {@link Command} 对象
     */
    public Command parseLine(String inputLine) {
        String word1 = null;
        String word2 = null;

        if (inputLine != null) {
            try (Scanner tokenizer = new Scanner(inputLine)) {
                if (tokenizer.hasNext()) {
                    word1 = tokenizer.next();
                    if (tokenizer.hasNext()) {
                        word2 = tokenizer.next();
                    }
                }
            }
        }

        return new Command(commands.getCommandWord(word1), word2);
    }

    /**
     * 获取当前游戏支持的所有合法命令词列表字符串。
     *
     * @return 所有合法命令词拼接而成的字符串
     */
    public String getCommandsString() {
        return commands.getCommandList();
    }

    /**
     * 在标准输出流打印当前游戏支持的所有合法命令词列表。
     */
    public void showCommands() {
        commands.showAll();
    }
}
