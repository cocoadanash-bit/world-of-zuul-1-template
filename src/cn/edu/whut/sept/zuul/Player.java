package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Stack;

/**
 * 表示游戏中的玩家实体类。
 *
 * <p>遵循责任驱动设计原则，将玩家姓名、当前所在房间、行走历史栈、
 * 随身物品背包以及最大负重上限从 {@link Game} 类中抽离，集中由本类管理。</p>
 *
 * @version 4.0
 */
public class Player {
    /** 玩家姓名。 */
    private final String name;

    /** 玩家当前所在的房间。 */
    private Room currentRoom;

    /** 记录玩家移动路径的历史栈，用于支持多步 {@code back} 回退。 */
    private final Stack<Room> roomHistory;

    /** 玩家随身携带的物品列表。 */
    private final List<Item> inventory;

    /** 玩家允许携带物品的最大总重量上限（单位：克）。 */
    private int maxWeight;

    /**
     * 创建一个新的玩家对象。
     *
     * @param name 玩家姓名，不可为空
     * @param startingRoom 玩家初始所在的房间
     * @param maxWeight 玩家初始最大负重上限（必须大于或等于 0）
     * @throws IllegalArgumentException 当参数不合法时抛出
     */
    public Player(String name, Room startingRoom, int maxWeight) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Player name must not be empty.");
        }
        if (startingRoom == null) {
            throw new IllegalArgumentException("Starting room must not be null.");
        }
        if (maxWeight < 0) {
            throw new IllegalArgumentException("Max weight must not be negative.");
        }
        this.name = name.trim();
        this.currentRoom = startingRoom;
        this.roomHistory = new Stack<>();
        this.inventory = new ArrayList<>();
        this.maxWeight = maxWeight;
    }

    /**
     * 获取玩家姓名。
     *
     * @return 玩家姓名
     */
    public String getName() {
        return name;
    }

    /**
     * 获取玩家当前所在的房间。
     *
     * @return 当前 {@link Room} 对象
     */
    public Room getCurrentRoom() {
        return currentRoom;
    }

    /**
     * 将玩家移动到目标房间，并将原房间压入历史栈以支持回退。
     *
     * @param nextRoom 目标房间，不可为 {@code null}
     */
    public void moveTo(Room nextRoom) {
        if (nextRoom == null) {
            return;
        }
        if (currentRoom != null) {
            roomHistory.push(currentRoom);
        }
        currentRoom = nextRoom;
    }

    /**
     * 判断玩家是否可以执行回退操作。
     *
     * @return 若历史栈非空则返回 {@code true}，否则返回 {@code false}
     */
    public boolean canGoBack() {
        return !roomHistory.isEmpty();
    }

    /**
     * 沿历史路径回退一步到上一个房间。
     *
     * @return 回退后所在的 {@link Room} 对象；若已在起点无法回退则返回 {@code null}
     */
    public Room goBack() {
        if (roomHistory.isEmpty()) {
            return null;
        }
        currentRoom = roomHistory.pop();
        return currentRoom;
    }

    /**
     * 获取当前历史路径栈的深度（可连续回退的步数）。
     *
     * @return 历史记录步数
     */
    public int getHistorySize() {
        return roomHistory.size();
    }

    /**
     * 获取玩家当前的最大负重上限。
     *
     * @return 最大负重上限（单位：克）
     */
    public int getMaxWeight() {
        return maxWeight;
    }

    /**
     * 增加玩家的最大负重上限（例如食用魔法饼干后调用）。
     *
     * @param bonus 增加的负重值，必须大于 0
     */
    public void increaseMaxWeight(int bonus) {
        if (bonus > 0) {
            maxWeight += bonus;
        }
    }

    /**
     * 计算玩家当前随身携带所有物品的总重量。
     *
     * @return 当前携带总重量（单位：克）
     */
    public int getCurrentWeight() {
        int total = 0;
        for (Item item : inventory) {
            total += item.getWeight();
        }
        return total;
    }

    /**
     * 获取玩家随身携带物品的只读列表。
     *
     * @return 不可修改的物品列表
     */
    public List<Item> getInventory() {
        return Collections.unmodifiableList(inventory);
    }

    /**
     * 检查玩家是否能够在不超重的前提下拾取指定物品。
     *
     * @param item 待检查的物品
     * @return 若不会超过最大负重上限则返回 {@code true}，否则返回 {@code false}
     */
    public boolean canCarry(Item item) {
        return item != null && (getCurrentWeight() + item.getWeight() <= maxWeight);
    }

    /**
     * 将一件物品加入玩家背包（需满足负重限制）。
     *
     * @param item 待加入的物品
     * @return 加入成功返回 {@code true}，若物品为空或超重则返回 {@code false}
     */
    public boolean pickUpItem(Item item) {
        if (!canCarry(item)) {
            return false;
        }
        inventory.add(item);
        return true;
    }

    /**
     * 按名称（忽略大小写）在玩家背包中查找物品。
     *
     * @param itemName 物品名称
     * @return 匹配到的 {@link Item} 对象；若不存在则返回 {@code null}
     */
    public Item findInventoryItem(String itemName) {
        if (itemName == null) {
            return null;
        }
        for (Item item : inventory) {
            if (item.getName().equalsIgnoreCase(itemName)) {
                return item;
            }
        }
        return null;
    }

    /**
     * 按名称（忽略大小写）从玩家背包中丢弃一件物品，并将其放回当前房间。
     *
     * @param itemName 待丢弃的物品名称
     * @return 被丢弃的 {@link Item} 对象；若背包中无此物品则返回 {@code null}
     */
    public Item dropItem(String itemName) {
        Item target = findInventoryItem(itemName);
        if (target != null) {
            inventory.remove(target);
            currentRoom.addItem(target);
        }
        return target;
    }

    /**
     * 丢弃玩家背包中的全部物品，并将其全部放置到当前房间中。
     *
     * @return 本次丢弃的全部物品列表（若原本为空则返回空列表）
     */
    public List<Item> dropAllItems() {
        List<Item> dropped = new ArrayList<>(inventory);
        for (Item item : dropped) {
            currentRoom.addItem(item);
        }
        inventory.clear();
        return dropped;
    }

    /**
     * 尝试食用魔法饼干（优先消耗背包中的 {@code cookie}，若背包中没有则检查当前房间）。
     *
     * @param weightBonus 食用后增加的最大负重值
     * @return 成功找到并食用魔法饼干返回 {@code true}，否则返回 {@code false}
     */
    public boolean eatMagicCookie(int weightBonus) {
        Item cookie = findInventoryItem("cookie");
        if (cookie != null) {
            inventory.remove(cookie);
            increaseMaxWeight(weightBonus);
            return true;
        }
        cookie = currentRoom.removeItem("cookie");
        if (cookie != null) {
            increaseMaxWeight(weightBonus);
            return true;
        }
        return false;
    }

    /**
     * 生成玩家随身物品清单与总重量的可读文本。
     *
     * @return 玩家背包详情字符串
     */
    public String getInventoryString() {
        if (inventory.isEmpty()) {
            return "Player (" + name + ") carrying: none (Weight: 0 / " + maxWeight + ")";
        }
        StringBuilder builder = new StringBuilder("Player (" + name + ") carrying:");
        for (Item item : inventory) {
            builder.append("\n  - ").append(item.getDetailString());
        }
        builder.append("\nTotal carried weight: ")
                .append(getCurrentWeight())
                .append(" / ")
                .append(maxWeight);
        return builder.toString();
    }
}
