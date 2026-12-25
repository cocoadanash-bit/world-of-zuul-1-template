package cn.edu.whut.sept.zuul;

/**
 * 表示游戏场景中可放置和交互的物品实体类。
 *
 * <p>每件物品拥有简短名称（用于命令交互）、详细描述以及非负重量值，
 * 可被放置在任意 {@link Room} 中，也可在后续版本中被玩家拾取和携带。</p>
 *
 * @version 3.0
 */
public class Item {
    /** 物品的简短标识名称（如 "key"、"book"）。 */
    private final String name;

    /** 物品的详细外观或功能描述。 */
    private final String description;

    /** 物品的重量值（单位：克，非负整数）。 */
    private final int weight;

    /**
     * 构造一件游戏物品。
     *
     * @param name 物品简短名称，不可为 {@code null} 或空白字符串
     * @param description 物品的详细描述，不可为 {@code null}
     * @param weight 物品重量，必须大于或等于 0
     * @throws IllegalArgumentException 当名称为空或重量为负数时抛出
     */
    public Item(String name, String description, int weight) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Item name must not be empty.");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("Item weight must not be negative.");
        }
        this.name = name.trim();
        this.description = (description == null) ? "" : description.trim();
        this.weight = weight;
    }

    /**
     * 获取物品的简短名称。
     *
     * @return 物品名称
     */
    public String getName() {
        return name;
    }

    /**
     * 获取物品的详细描述。
     *
     * @return 物品描述文本
     */
    public String getDescription() {
        return description;
    }

    /**
     * 获取物品的重量值。
     *
     * @return 物品重量（单位：克）
     */
    public int getWeight() {
        return weight;
    }

    /**
     * 返回包含物品名称、描述和重量的可读详情字符串。
     *
     * @return 形如 {@code "key (a brass master key, weight: 80)"} 的描述文本
     */
    public String getDetailString() {
        return name + " (" + description + ", weight: " + weight + ")";
    }

    /**
     * 返回物品的字符串表示。
     *
     * @return 物品详情字符串
     */
    @Override
    public String toString() {
        return getDetailString();
    }
}
