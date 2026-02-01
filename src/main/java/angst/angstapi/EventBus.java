package angst.angstapi;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.function.Consumer;

/**
 * 事件总线
 * 用于处理所有自定义事件的发布和订阅
 */
public class EventBus {
    private static EventBus instance;
    private final Map<Class<?>, Set<Consumer<?>>> listeners = new ConcurrentHashMap<>();
    
    /**
     * 私有构造方法
     */
    private EventBus() {
    }
    
    /**
     * 获取事件总线实例
     * @return EventBus实例
     */
    public static EventBus getInstance() {
        if (instance == null) {
            instance = new EventBus();
        }
        return instance;
    }
    
    /**
     * 注册事件监听器
     * @param eventClass 事件类
     * @param listener 监听器
     * @param <T> 事件类型
     */
    public <T> void register(Class<T> eventClass, Consumer<T> listener) {
        listeners.computeIfAbsent(eventClass, k -> new CopyOnWriteArraySet<>())
                .add((Consumer<?>) listener);
    }

    /**
     * 取消注册事件监听器
     * @param eventClass 事件类
     * @param listener 监听器
     * @param <T> 事件类型
     */
    public <T> void unregister(Class<T> eventClass, Consumer<T> listener) {
        Set<Consumer<?>> eventListeners = listeners.get(eventClass);
        if (eventListeners != null) {
            eventListeners.remove((Consumer<?>) listener);
        }
    }

    /**
     * 发布事件
     * @param event 事件对象
     * @param <T> 事件类型
     */
    public <T> void post(T event) {
        Set<Consumer<?>> eventListeners = listeners.get(event.getClass());
        if (eventListeners != null) {
            for (Consumer<?> listener : eventListeners) {
                try {
                    ((Consumer<T>) listener).accept(event);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }
    
    /**
     * 获取事件监听器数量
     * @param eventClass 事件类
     * @return 监听器数量
     */
    public int getListenerCount(Class<?> eventClass) {
        Set<Consumer<?>> eventListeners = listeners.get(eventClass);
        return eventListeners != null ? eventListeners.size() : 0;
    }
    
    /**
     * 清空所有事件监听器
     */
    public void clear() {
        listeners.clear();
    }
}
