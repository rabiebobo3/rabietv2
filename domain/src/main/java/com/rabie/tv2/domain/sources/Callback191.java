package com.rabie.tv2.domain.sources;

/** Small functional callback kept Android API-23 compatible without java.util.function. */
@FunctionalInterface
public interface Callback191<T> {
    void accept(T value);
}
