package cn.edu.whut.sept.zuul;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 维护所有合法命令文本与 {@link CommandWord} 枚举映射关系的字典类。
 *
 * <p>构造时自动遍历 {@link CommandWord#values()} 注册除 {@link CommandWord#UNKNOWN}
 * 外的所有有效命令，从而避免命令定义与帮助文本之间的隐性耦合。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 2.0
 */
public class CommandWords {
    /** 存储“用户输入字符串 -> 命令词枚举”的有序映射表。 */
    private final Map<String, CommandWord> validCommands;

    /**
     * 构造命令词字典并自动注册所有合法命令。
     */
    public CommandWords() {
        validCommands = new LinkedHashMap<>();
        for (CommandWord command : CommandWord.values()) {
            if (command != CommandWord.UNKNOWN) {
                validCommands.put(command.toString(), command);
            }
        }
    }

    /**
     * 根据用户输入字符串查找对应的 {@link CommandWord} 枚举值。
     *
     * @param commandWord 用户输入的命令关键字
     * @return 匹配到的 {@link CommandWord}；若未匹配则返回 {@link CommandWord#UNKNOWN}
     */
    public CommandWord getCommandWord(String commandWord) {
        if (commandWord == null) {
            return CommandWord.UNKNOWN;
        }
        CommandWord command = validCommands.get(commandWord.toLowerCase());
        return (command != null) ? command : CommandWord.UNKNOWN;
    }

    /**
     * 检查给定字符串是否为合法的游戏命令词。
     *
     * @param aString 待校验的命令词字符串
     * @return 若属于合法命令词则返回 {@code true}，否则返回 {@code false}
     */
    public boolean isCommand(String aString) {
        return aString != null && validCommands.containsKey(aString.toLowerCase());
    }

    /**
     * 生成包含所有合法命令词的格式化字符串，供帮助界面展示使用。
     *
     * @return 以双空格分隔的所有合法命令词字符串
     */
    public String getCommandList() {
        StringBuilder builder = new StringBuilder();
        for (String command : validCommands.keySet()) {
            builder.append(command).append("  ");
        }
        return builder.toString().trim();
    }

    /**
     * 将所有合法命令词输出到标准输出流。
     */
    public void showAll() {
        System.out.println(getCommandList());
    }
}
