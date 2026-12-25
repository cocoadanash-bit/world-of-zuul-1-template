package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Set;

/**
 * 表示游戏迷宫中单个房间的实体类。
 *
 * <p>每个房间维护自身的场景描述、通往相邻房间的出口映射表，
 * 以及当前房间内存放的任意数量 {@link Item} 物品列表。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 3.0
 */
public class Room {
    /** 房间的简短场景描述文本。 */
    private final String description;

    /** 存储房间出口的映射表，键为方向名称，值为该方向对应的相邻房间。 */
    private final HashMap<String, Room> exits;

    /** 存放在当前房间中的所有物品列表。 */
    private final List<Item> items;

    /**
     * 创建一个指定描述的房间对象，初始状态下不包含任何出口和物品。
     *
     * @param description 房间的场景描述（例如 {@code "in a computing lab"}）
     */
    public Room(String description) {
        this.description = description;
        this.exits = new HashMap<>();
        this.items = new ArrayList<>();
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
     * 向当前房间添加一件物品。
     *
     * @param item 待放入房间的 {@link Item} 对象；若为 {@code null} 则忽略
     */
    public void addItem(Item item) {
        if (item != null) {
            items.add(item);
        }
    }

    /**
     * 按名称（忽略大小写）查找当前房间中的物品。
     *
     * @param itemName 物品名称
     * @return 匹配到的 {@link Item} 对象；若不存在则返回 {@code null}
     */
    public Item findItem(String itemName) {
        if (itemName == null) {
            return null;
        }
        for (Item item : items) {
            if (item.getName().equalsIgnoreCase(itemName)) {
                return item;
            }
        }
        return null;
    }

    /**
     * 按名称（忽略大小写）从当前房间移除一件物品并返回该物品。
     *
     * @param itemName 待移除的物品名称
     * @return 被移除的 {@link Item} 对象；若房间内无此物品则返回 {@code null}
     */
    public Item removeItem(String itemName) {
        Item target = findItem(itemName);
        if (target != null) {
            items.remove(target);
        }
        return target;
    }

    /**
     * 获取当前房间内所有物品的只读列表。
     *
     * @return 不可修改的 {@link Item} 列表
     */
    public List<Item> getItems() {
        return Collections.unmodifiableList(items);
    }

    /**
     * 计算当前房间内所有物品的总重量。
     *
     * @return 室内物品总重量
     */
    public int getTotalItemWeight() {
        int total = 0;
        for (Item item : items) {
            total += item.getWeight();
        }
        return total;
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
     * 获取房间的完整描述信息，包括位置描述、可用出口列表与室内物品清单。
     *
     * @return 包含房间描述、出口与物品信息的完整字符串
     */
    public String getLongDescription() {
        return "You are " + description + ".\n" + getExitString() + "\n" + getItemsString();
    }

    /**
     * 生成当前房间内所有物品的可读清单字符串。
     *
     * @return 房间物品信息字符串；若无物品则返回 {@code "Items: none"}
     */
    public String getItemsString() {
        if (items.isEmpty()) {
            return "Items: none";
        }
        StringBuilder builder = new StringBuilder("Items:");
        for (Item item : items) {
            builder.append("\n  - ").append(item.getDetailString());
        }
        builder.append("\nTotal item weight in room: ").append(getTotalItemWeight());
        return builder.toString();
    }

    /**
     * 拼接当前房间所有可用出口方向的字符串表示。
     *
     * @return 形如 {@code "Exits: north east"} 的出口信息字符串
     */
    public String getExitString() {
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
