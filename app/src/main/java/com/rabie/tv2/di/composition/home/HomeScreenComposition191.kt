package com.rabie.tv2.di.composition.home

import android.content.Intent
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.data.repositories.home.HomeBackgroundRepository191
import com.rabie.tv2.features.home.HomeBackgroundAccess191
import com.rabie.tv2.features.home.HomeMainNavigator191
import com.rabie.tv2.features.home.HomePresentation191
import com.rabie.tv2.features.main.MainActivity
import java.io.File

/** App-level adapter assembly for the Home feature's background file/network capability. */
internal object HomeScreenComposition191 {
    private const val BACKGROUND_ENDPOINT =
        "https://rabiepro-bb7e9-default-rtdb.firebaseio.com/updates/rabie_tv2/assets/bg_"

    fun create(host: AndroidScreenHost191, filesDir: File): HomePresentation191 {
        val repository = HomeBackgroundRepository191(filesDir, BACKGROUND_ENDPOINT) { error -> Diag.swallowed(error) }
        val access = object : HomeBackgroundAccess191 {
            override fun file(index: Int) = repository.file(index)
            override fun download(onChanged: () -> Unit) = repository.download(onChanged)
        }
        val mainNavigator = HomeMainNavigator191 { request ->
            val intent = Intent(host.context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            request.mode?.let { intent.putExtra("home_mode", it) }
            request.action?.let { intent.putExtra("home_action", it) }
            request.autoSearch?.let { intent.putExtra("auto_search", it) }
            host.context.startActivity(intent)
        }
        return HomePresentation191(host, access, mainNavigator)
    }
}
