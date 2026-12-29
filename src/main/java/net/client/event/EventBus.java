package net.client.event;

import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Lightweight, high-speed event bus using copy-on-write listener arrays.
 * Zero reflection and zero heap allocations occur during {@link #post(Event)}.
 */
public final class EventBus {

    private static final EventListener<?>[] EMPTY_ARRAY = new EventListener<?>[0];

    private final Map<Class<? extends Event>, EventListener<?>[]> listeners =
            new IdentityHashMap<Class<? extends Event>, EventListener<?>[]>();

    @SuppressWarnings("unchecked")
    public synchronized <T extends Event> void subscribe(Class<T> eventClass, EventListener<T> listener) {
        if (eventClass == null || listener == null) {
            return;
        }
        EventListener<?>[] current = this.listeners.get(eventClass);
        if (current == null) {
            this.listeners.put(eventClass, new EventListener<?>[]{listener});
            return;
        }
        for (int i = 0; i < current.length; i++) {
            if (current[i] == listener) {
                return;
            }
        }
        EventListener<?>[] next = Arrays.copyOf(current, current.length + 1);
        next[current.length] = listener;
        this.listeners.put(eventClass, next);
    }

    public synchronized <T extends Event> void unsubscribe(Class<T> eventClass, EventListener<T> listener) {
        if (eventClass == null || listener == null) {
            return;
        }
        EventListener<?>[] current = this.listeners.get(eventClass);
        if (current == null || current.length == 0) {
            return;
        }
        int index = -1;
        for (int i = 0; i < current.length; i++) {
            if (current[i] == listener) {
                index = i;
                break;
            }
        }
        if (index == -1) {
            return;
        }
        if (current.length == 1) {
            this.listeners.remove(eventClass);
            return;
        }
        EventListener<?>[] next = new EventListener<?>[current.length - 1];
        if (index > 0) {
            System.arraycopy(current, 0, next, 0, index);
        }
        if (index < current.length - 1) {
            System.arraycopy(current, index + 1, next, index, current.length - index - 1);
        }
        this.listeners.put(eventClass, next);
    }

    @SuppressWarnings("unchecked")
    public <T extends Event> T post(T event) {
        if (event == null) {
            return null;
        }
        EventListener<?>[] array = this.listeners.get(event.getClass());
        if (array == null || array == EMPTY_ARRAY) {
            return event;
        }
        for (int i = 0; i < array.length; i++) {
            ((EventListener<T>) array[i]).onEvent(event);
        }
        return event;
    }

    public synchronized void clear() {
        this.listeners.clear();
    }
}
