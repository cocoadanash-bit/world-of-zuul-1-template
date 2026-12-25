package cn.edu.whut.sept.zuul;

/**
 * “World of Zuul”应用程序的启动入口类。
 *
 * <p>负责创建 {@link Game} 实例并启动游戏主循环。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Main {

    /**
     * 应用程序主入口方法。
     *
     * @param args 命令行启动参数（当前版本未使用）
     */
    public static void main(String[] args) {
        // 创建游戏核心对象并进入命令交互循环
        Game game = new Game();
        game.play();
    }
}
