package cn.edu.whut.sept.zuul;

/**
 * 维护游戏所有合法命令词的字典类。
 *
 * <p>该类集中定义了当前版本支持的全部命令关键字，并提供命令合法性校验与
 * 可用命令列表展示功能，供 {@link Parser} 在解析用户输入时调用。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class CommandWords {
    /** 保存所有合法命令词的常量数组。 */
    private static final String[] VALID_COMMANDS = {
        "go", "quit", "help"
    };

    /**
     * 构造命令词管理器实例。
     */
    public CommandWords() {
        // 当前版本命令词为静态常量数组，无需额外初始化操作
    }

    /**
     * 检查给定字符串是否为合法的游戏命令词。
     *
     * @param aString 待校验的命令词字符串
     * @return 如果该字符串属于合法命令词则返回 {@code true}，否则返回 {@code false}
     */
    public boolean isCommand(String aString) {
        // 顺序比对合法命令表
        for (int i = 0; i < VALID_COMMANDS.length; i++) {
            if (VALID_COMMANDS[i].equals(aString)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 将当前支持的所有合法命令词打印输出到标准输出流。
     */
    public void showAll() {
        for (String command : VALID_COMMANDS) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
