package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 具有随机传送功能的特殊房间类。
 *
 * <p>继承自 {@link Room}。每当玩家进入该房间时，系统会从候选目标房间列表中
 * 随机挑选一个房间并将玩家传送过去。</p>
 *
 * @version 4.0
 */
public class TransporterRoom extends Room {
    /** 允许随机传送到的候选目标房间列表。 */
    private final List<Room> destinations;

    /** 用于随机选择目标房间的随机数生成器。 */
    private final Random random;

    /**
     * 创建一个随机传送房间。
     *
     * @param description 房间描述
     * @param destinations 可传送的目标房间集合
     */
    public TransporterRoom(String description, List<Room> destinations) {
        this(description, destinations, new Random());
    }

    /**
     * 创建一个使用指定随机数生成器的传送房间（便于单元测试构造确定性结果）。
     *
     * @param description 房间描述
     * @param destinations 可传送的目标房间集合
     * @param random 随机数生成器
     */
    public TransporterRoom(String description, List<Room> destinations, Random random) {
        super(description);
        this.destinations = (destinations == null) ? new ArrayList<>() : new ArrayList<>(destinations);
        this.random = (random == null) ? new Random() : random;
    }

    /**
     * 从候选目标房间中随机返回一个传送目的地。
     *
     * @return 随机选中的目标 {@link Room}；若候选列表为空则返回当前房间本身
     */
    public Room getRandomDestination() {
        if (destinations.isEmpty()) {
            return this;
        }
        int index = random.nextInt(destinations.size());
        return destinations.get(index);
    }

    /**
     * 重写出口获取方法：无论指定何种方向，均随机返回一个候选目标房间。
     *
     * @param direction 方向名称
     * @return 随机目标 {@link Room} 对象
     */
    @Override
    public Room getExit(String direction) {
        return getRandomDestination();
    }
}
