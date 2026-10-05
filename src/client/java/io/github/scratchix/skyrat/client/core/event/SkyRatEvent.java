package io.github.scratchix.skyrat.client.core.event;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public final class SkyRatEvent<T> {

    private final List<Consumer<T>> listeners = new CopyOnWriteArrayList<>();

    public void register(Consumer<T> listener) {
        if (listener == null) {
            throw new IllegalArgumentException("Event listener cannot be null.");
        }

        listeners.add(listener);
    }

    public void unregister(Consumer<T> listener) {
        listeners.remove(listener);
    }

    public void post(T value) {
        for (Consumer<T> listener : listeners) {
            try {
                listener.accept(value);
            } catch (Throwable throwable) {
                System.err.println("[SkyRat] Event listener failed: " + throwable.getMessage());
                throwable.printStackTrace();
            }
        }
    }

    public void clear() {
        listeners.clear();
    }

    public int listenerCount() {
        return listeners.size();
    }
}
