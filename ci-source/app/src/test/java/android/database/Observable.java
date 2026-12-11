package android.database;

import java.util.ArrayList;

/** JVM-only substitute for Android's observer registry, NOT a view/runtime emulator.
 * Lets real RecyclerView.Adapter constructors and notification loops run in local tests.
 * This file is test-only and must never be packaged in the APK.
 */
public abstract class Observable<T> {
    protected final ArrayList<T> mObservers = new ArrayList<>();
    public void registerObserver(T observer) {
        if (observer == null) throw new IllegalArgumentException("observer == null");
        synchronized (mObservers) {
            if (mObservers.contains(observer)) throw new IllegalStateException("already registered");
            mObservers.add(observer);
        }
    }
    public void unregisterObserver(T observer) {
        if (observer == null) throw new IllegalArgumentException("observer == null");
        synchronized (mObservers) {
            if (!mObservers.remove(observer)) throw new IllegalStateException("not registered");
        }
    }
    public void unregisterAll() { synchronized (mObservers) { mObservers.clear(); } }
}
