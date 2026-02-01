package angst.angstapi.utils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * 事件总线
 * 负责注册、注销和分发事件监听器
 */
public class EventBus {
    private static final EventBus INSTANCE = new EventBus();
    private final Map<Class<? extends Event>, CopyOnWriteArrayList<Consumer<? extends Event>>> listeners = new ConcurrentHashMap<>();
    
    /**
     * 获取事件总线实例（单例模式）
     * @return EventBus实例
     */
    public static EventBus getInstance() {
        return INSTANCE;
    }
    
    /**
     * 注册事件监听器
     * @param eventClass 事件类型
     * @param listener 监听器函数
     * @param <T> 事件泛型
     */
    public <T extends Event> void register(Class<T> eventClass, Consumer<T> listener) {
        listeners.computeIfAbsent(eventClass, k -> new CopyOnWriteArrayList<>()).add(listener);
    }
    
    /**
     * 注销事件监听器
     * @param eventClass 事件类型
     * @param listener 监听器函数
     * @param <T> 事件泛型
     */
    public <T extends Event> void unregister(Class<T> eventClass, Consumer<T> listener) {
        CopyOnWriteArrayList<Consumer<? extends Event>> eventListeners = listeners.get(eventClass);
        if (eventListeners != null) {
            eventListeners.remove(listener);
            if (eventListeners.isEmpty()) {
                listeners.remove(eventClass);
            }
        }
    }
    
    /**
     * 分发事件
     * @param event 事件对象
     * @param <T> 事件泛型
     * @return 分发后的事件对象
     */
    @SuppressWarnings("unchecked")
    public <T extends Event> T post(T event) {
        CopyOnWriteArrayList<Consumer<? extends Event>> eventListeners = listeners.get(event.getEventType());
        if (eventListeners != null) {
            for (Consumer<? extends Event> listener : eventListeners) {
                if (!event.isCancelled()) {
                    ((Consumer<T>) listener).accept(event);
                }
            }
        }
        return event;
    }
    
    /**
     * 获取指定事件类型的监听器数量
     * @param eventClass 事件类型
     * @return 监听器数量
     */
    public int getListenerCount(Class<? extends Event> eventClass) {
        CopyOnWriteArrayList<Consumer<? extends Event>> eventListeners = listeners.get(eventClass);
        return eventListeners != null ? eventListeners.size() : 0;
    }
    
    /**
     * 清空所有监听器
     */
    public void clear() {
        listeners.clear();
    }
}
