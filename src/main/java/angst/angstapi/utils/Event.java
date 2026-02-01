package angst.angstapi.utils;

/**
 * 事件基类
 * 所有AngstApi的事件都继承自此类
 */
public abstract class Event {
    private boolean cancelled = false;
    
    /**
     * 检查事件是否被取消
     * @return true如果事件被取消
     */
    public boolean isCancelled() {
        return cancelled;
    }
    
    /**
     * 设置事件是否被取消
     * @param cancelled 是否取消
     */
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }
    
    /**
     * 获取事件类型
     * @return 事件类型的类对象
     */
    public Class<? extends Event> getEventType() {
        return getClass();
    }
}
