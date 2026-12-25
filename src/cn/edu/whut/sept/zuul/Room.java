package cn.edu.whut.sept.zuul;

import java.util.HashMap;
import java.util.Set;

/**
 * 表示游戏迷宫中单个房间的实体类。
 *
 * <p>每个房间包含一段场景描述以及通往相邻房间的出口映射表。
 * 通过使用 {@link HashMap} 存储“方向名 -> 相邻房间”的映射，房间可以灵活支持任意数量与名称的出口。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Room {
    /** 房间的简短场景描述文本。 */
    private String description;

    /** 存储房间出口的映射表，键为方向名称（如 "north"），值为该方向对应的相邻房间。 */
    private HashMap<String, Room> exits;

    /**
     * 创建一个指定描述的房间对象，初始状态下不包含任何出口。
     *
     * @param description 房间的场景描述（例如 {@code "in a computing lab"}）
     */
    public Room(String description) {
        this.description = description;
        this.exits = new HashMap<>();
    }

    /**
     * 为当前房间定义一个通往相邻房间的出口。
     *
     * @param direction 出口方向名称（例如 {@code "north"}、{@code "east"}）
     * @param neighbor 该方向所连接的相邻 {@link Room} 对象
     */
    public void setExit(String direction, Room neighbor) {
        exits.put(direction, neighbor);
    }

    /**
     * 获取房间的简短描述（构造时传入的原始描述文本）。
     *
     * @return 房间的简短描述字符串
     */
    public String getShortDescription() {
        return description;
    }

    /**
     * 获取房间的完整描述信息，包括当前位置说明与所有可用出口列表。
     *
     * <p>返回格式示例：
     * <pre>
     * You are in a computing lab.
     * Exits: north east
     * </pre></p>
     *
     * @return 包含房间描述及出口信息的完整字符串
     */
    public String getLongDescription() {
        return "You are " + description + ".\n" + getExitString();
    }

    /**
     * 拼接当前房间所有可用出口方向的字符串表示。
     *
     * @return 形如 {@code "Exits: north east"} 的出口信息字符串
     */
    private String getExitString() {
        StringBuilder returnString = new StringBuilder("Exits:");
        Set<String> keys = exits.keySet();
        for (String exit : keys) {
            returnString.append(" ").append(exit);
        }
        return returnString.toString();
    }

    /**
     * 根据指定方向获取相邻房间。
     *
     * @param direction 移动方向名称
     * @return 该方向对应的相邻 {@link Room} 对象；若该方向不存在出口则返回 {@code null}
     */
    public Room getExit(String direction) {
        return exits.get(direction);
    }
}
