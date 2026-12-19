package wh.entities.event.raid;

interface RaidEvent {
    /**
     * 结束或取消后返回 true。
     */
    boolean update();

    void cancel();
}
