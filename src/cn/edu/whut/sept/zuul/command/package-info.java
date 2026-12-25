/**
 * 游戏命令处理器包（基于命令模式）。
 *
 * <p>本包将原本集中于 {@link cn.edu.whut.sept.zuul.Game} 中的各类指令执行逻辑拆分为
 * 独立的命令处理器实现类，统一实现 {@link cn.edu.whut.sept.zuul.command.CommandHandler} 接口，
 * 以消除冗长的 {@code if-else} 分支并提升新指令的扩展性。</p>
 *
 * @version 2.0
 */
package cn.edu.whut.sept.zuul.command;
