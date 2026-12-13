package com.rabie.tv2
import android.content.Context
import android.content.Intent
import android.view.View
import android.view.Window
import androidx.activity.OnBackPressedDispatcher
import androidx.activity.result.ActivityResultCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContract
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleRegistry
import com.rabie.tv2.application.composition.main.MainScreenComposition191
import com.rabie.tv2.core.ui.AndroidScreenHost191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.features.catalogue.binding.MainSmartCacheScope191
import com.rabie.tv2.features.catalogue.screen.clearLinkCache
import com.rabie.tv2.features.catalogue.screen.getCachedLink
import com.rabie.tv2.features.catalogue.screen.putCachedLink
import com.rabie.tv2.features.playback.binding.MainPlayerScope191
import com.rabie.tv2.features.playback.player.MainPlayer.posKey
import com.rabie.tv2.features.playback.recovery.primaryLive151
import com.rabie.tv2.features.sources.binding.MainStalkerScope191
import com.rabie.tv2.features.sources.binding.MainStalkerSessionScope191
import com.rabie.tv2.features.sources.binding.MainUltimate187CatalogueScope191
import com.rabie.tv2.features.sources.stalker.stalkerApi9
import com.rabie.tv2.features.sources.stalker.ultimate187Headers
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.junit.Test
import org.robolectric.annotation.Config
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/** Production composition graph and bounded bindings, without provider/network startup. */
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [28])
class ScreenFeaturePorts191AndroidTest {
    private class Host : AndroidScreenHost191 {
        override val context: Context get() = RuntimeEnvironment.getApplication()
        override val lifecycle: Lifecycle = LifecycleRegistry(this)
        override val window: Window get() = error("No window required by graph construction")
        override val intent = Intent()
        override val currentFocus: View? = null
        override val isFinishing = false
        override val isDestroyed = false
        override val onBackPressedDispatcher = OnBackPressedDispatcher()
        override fun setContentView(layout: Int) = error("UI startup not requested")
        override fun <T : View> findViewById(id: Int): T = error("View not requested")
        override fun runOnUiThread(action: Runnable) = action.run()
        override fun finish() {}
        override fun finishAffinity() {}
        override fun overridePendingTransition(enter: Int, exit: Int) {}
        override fun startActivityForResult(intent: Intent, requestCode: Int) {}
        override fun requestPermissions(permissions: Array<String>, requestCode: Int) {}
        override fun <I, O> registerForActivityResult(contract: ActivityResultContract<I, O>, callback: ActivityResultCallback<O>): ActivityResultLauncher<I> = error("Registration not requested")
        override fun enterPictureInPictureMode(parameters: android.app.PictureInPictureParams) = false
    }
    private fun graph() = MainScreenComposition191(Host())
    private fun binding(graph: MainScreenComposition191, name: String): Any {
        val field = graph.javaClass.getDeclaredField("binding_" + name + "\$delegate").also { it.isAccessible = true }
        return (field.get(graph) as Lazy<*>).value!!
    }
    @Test fun allBindingsConstructWithoutStartingUiOrNetworkAndAreScreenScoped() {
        val first = graph(); val second = graph()
        val fields = first.javaClass.declaredFields.filter { it.name.startsWith("binding_") }
        assertEquals(54, fields.size)
        for (field in fields) {
            field.isAccessible = true
            val a = (field.get(first) as Lazy<*>).value
            assertSame(a, (field.get(first) as Lazy<*>).value)
            assertNotSame(a, (field.get(second) as Lazy<*>).value)
        }
    }

    @Test fun catalogueStateIsGroupedInOneScreenScopedFeatureSession() {
        val first = graph(); val second = graph()
        assertSame(first.catalogueStore191, first.catalogueStore191)
        assertSame(first.catalogueScreenState, first.catalogueScreenState)
        assertSame(first.navigationState191, first.navigationState191)
        assertSame(first.searchSession191, first.searchSession191)
        assertNotSame(first.catalogueStore191, second.catalogueStore191)
        assertNotSame(first.catalogueScreenState, second.catalogueScreenState)
        assertNotSame(first.searchSession191, second.searchSession191)
    }


    @Test fun sourceCastAndDlnaOwnersAreScreenScoped() {
        val first = graph(); val second = graph()
        assertNotSame(first.sourceRequests191, second.sourceRequests191)
        assertNotSame(first.sourceRuntime191, second.sourceRuntime191)
        assertNotSame(first.stalkerSessionState, second.stalkerSessionState)
        assertNotSame(first.xtreamSessionState191, second.xtreamSessionState191)
        assertNotSame(first.castOwner191, second.castOwner191)
        assertNotSame(first.dlnaControl191, second.dlnaControl191)
        assertNotSame(first.dlnaDiscovery191, second.dlnaDiscovery191)
    }

    @Test fun playbackStateAndActivePendingPlayersShareOneScreenOwner() {
        val first = graph(); val second = graph()
        val owner = first.playbackPlayerOwner191
        assertSame(owner, first.playbackResources191.playerOwner191)
        assertSame(owner, first.novaSession191.playerOwner191)
        assertNotSame(owner, second.playbackPlayerOwner191)
        assertNotSame(first.novaSession191, second.novaSession191)
    }

    @Test fun playbackBindingPreservesChannelKeyPolicyThroughItsActionContract() {
        val root = graph()
        val playback = binding(root, "MainPlayer") as MainPlayerScope191
        val smart = binding(root, "MainStalker") as MainStalkerScope191
        val channel = ChannelRecord().also { it.id = "42"; it.n = "News" }
        assertEquals("k_42", playback.posKey(channel))
        assertEquals(playback.posKey(channel), smart.posKey(channel))
        assertFalse(playback.primaryLive151())
    }
    @Test fun catalogueBindingMutatesTheSameInjectedCacheOwner() {
        val root = graph()
        val cache = binding(root, "MainSmartCache") as MainSmartCacheScope191
        val stalker = binding(root, "MainStalker") as MainStalkerScope191
        val values = cache.playbackLinkCache191.linkCacheUrl
        cache.putCachedLink("movie", "https://media.example/video.mp4")
        assertSame(values, stalker.playbackLinkCache191.linkCacheUrl)
        assertEquals("https://media.example/video.mp4", stalker.getCachedLink("movie"))
        cache.clearLinkCache()
        assertTrue(values.isEmpty()); assertNull(stalker.getCachedLink("movie"))
    }
    @Test fun optionalEndpointActionsPreserveDefaultAndExplicitBinding() {
        val root = graph()
        val sources = binding(root, "MainStalkerSession") as MainStalkerSessionScope191
        val catalogue = binding(root, "MainUltimate187Catalogue") as MainUltimate187CatalogueScope191
        assertEquals(sources.stalkerApi9(), catalogue.stalkerApi9())
        val api = "https://provider.example/portal.php"
        assertEquals(sources.stalkerApi9(api), catalogue.stalkerApi9(api))
        assertNull(catalogue.ultimate187Headers("https://unknown.example/video"))
    }
}
