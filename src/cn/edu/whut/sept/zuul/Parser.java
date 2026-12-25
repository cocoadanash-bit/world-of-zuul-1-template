package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 文本命令解析器类。
 *
 * <p>负责从标准输入流读取用户键入的整行文本，将其拆分为最多两个单词，
 * 并结合 {@link CommandWords} 校验命令合法性，最终构造并返回 {@link Command} 对象。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Parser {
    /** 持有全部合法命令词的字典对象。 */
    private CommandWords commands;

    /** 用于读取控制台用户输入的扫描器。 */
    private Scanner reader;

    /**
     * 创建命令解析器并初始化标准输入读取器。
     */
    public Parser() {
        commands = new CommandWords();
        reader = new Scanner(System.in);
    }

    /**
     * 从终端读取一行用户输入并解析为 {@link Command} 对象。
     *
     * <p>该方法仅提取输入行中的前两个由空白字符分隔的单词，忽略多余单词；
     * 若第一个单词不是合法命令词，则返回主命令词为 {@code null} 的未知命令对象。</p>
     *
     * @return 解析得到的 {@link Command} 对象
     */
    public Command getCommand() {
        String inputLine;
        String word1 = null;
        String word2 = null;

        // 输出命令输入提示符
        System.out.print("> ");

        inputLine = reader.nextLine();

        // 从整行输入中提取前两个单词
        try (Scanner tokenizer = new Scanner(inputLine)) {
            if (tokenizer.hasNext()) {
                word1 = tokenizer.next();
                if (tokenizer.hasNext()) {
                    word2 = tokenizer.next();
                }
            }
        }

        // 校验首词是否为合法命令词，并构造对应的 Command 对象
        if (commands.isCommand(word1)) {
            return new Command(word1, word2);
        } else {
            return new Command(null, word2);
        }
    }

    /**
     * 输出当前游戏支持的所有合法命令词列表。
     */
    public void showCommands() {
        commands.showAll();
    }
}
