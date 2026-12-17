package com.rabie.tv2;

import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import com.rabie.tv2.presentation.adapters.CatalogueListHost191;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.LooperMode;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;
import com.rabie.tv2.features.login.*;
import com.rabie.tv2.presentation.adapters.*;

/** Runs the real AndroidX adapter observer lifecycle, not a fake RecyclerView. */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
@LooperMode(LooperMode.Mode.PAUSED)
public class CatalogueListHost191AndroidTest {
    static class Empty extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
        Runnable detached;
        public int getItemCount() { return 0; }
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int type) {
            return new RecyclerView.ViewHolder(new View(parent.getContext())) {};
        }
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {}
        public void onDetachedFromRecyclerView(RecyclerView view) { if (detached != null) detached.run(); }
    }
    @Test public void rawReentrantAdapterReplacementReproducesReportedObserverFailure() {
        RecyclerView view = new RecyclerView(RuntimeEnvironment.getApplication());
        Empty first = new Empty(), second = new Empty(), third = new Empty();
        view.setAdapter(first);
        first.detached = () -> view.setAdapter(third);
        try { view.setAdapter(second); fail("Expected the duplicate unregister failure"); }
        catch (IllegalStateException error) { assertTrue(error.getMessage().contains("was not registered")); }
    }
    @Test public void hostSerializesReentrantReplacementWithoutSuppressingErrors() {
        CatalogueListHost191 host = new CatalogueListHost191();
        RecyclerView view = new RecyclerView(RuntimeEnvironment.getApplication());
        Empty first = new Empty(), second = new Empty(), third = new Empty();
        host.bind(view, first);
        first.detached = () -> host.bind(view, third);
        host.bind(view, second);
        assertSame(third, view.getAdapter());
        // A subsequent transition proves the observer lifecycle is still intact.
        host.bind(view, second); assertSame(second, view.getAdapter()); host.close();
    }
    @Test public void workerThreadBindingIsDeliveredOnMainLooper() throws Exception {
        CatalogueListHost191 host = new CatalogueListHost191();
        RecyclerView view = new RecyclerView(RuntimeEnvironment.getApplication());
        Empty adapter = new Empty();
        Thread worker = new Thread(() -> host.bind(view, adapter)); worker.start(); worker.join(2000);
        assertFalse(worker.isAlive()); assertNull(view.getAdapter());
        shadowOf(Looper.getMainLooper()).idle(); assertSame(adapter, view.getAdapter()); host.close();
    }
    @Test public void closingScreenRejectsQueuedAndFutureBindings() throws Exception {
        CatalogueListHost191 host = new CatalogueListHost191();
        RecyclerView view = new RecyclerView(RuntimeEnvironment.getApplication());
        Thread worker = new Thread(() -> host.bind(view, new Empty())); worker.start(); worker.join(2000);
        host.close(); shadowOf(Looper.getMainLooper()).idle(); assertNull(view.getAdapter());
        host.bind(view, new Empty()); assertNull(view.getAdapter());
    }
}
