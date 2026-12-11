package com.rabie.tv2

import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.google.android.gms.cast.framework.*;
import com.rabie.tv2.domain.model.ChannelRecord as Ch;
import java.io.*;
import java.util.*;

/** One Activity-owned Nova session. Existing execution and retry policies remain unchanged. */
internal class MainNovaSession191 {
    var novaOn9: Boolean = false
    var novaSeq9: Int = 0
    var novaQ9: MutableList<String> = java.util.ArrayList<String>()
    var novaCand9: Int = 0
    var novaPend9: Int = -1
    var novaRenewed9: Boolean = false
    var novaStarted9: Boolean = false
    var novaQuick9: Int = 0
    var novaRefillBusy9: Boolean = false
    var novaRefillAt9: Long = 0
    var novaRefillN9: Int = 0
    var novaJumpN9: Int = 0
    var novaJumpAt9: Long = 0
    var novaStallStep9: Int = 0
    var novaRecoverBusy9: Boolean = false
    var novaBufFrom9: Long = 0
    var novaPosVal9: Long = -1
    var novaPosAt9: Long = 0
    var novaGuardOn9: Boolean = false
    var novaStartRun9: Runnable? = null
    var novaCh9: Ch? = null
    var novaPosI9: Int = 0
    var novaPendPlayer9: ExoPlayer? = null
    var novaPendReady9: Boolean = false
    var novaPendSeq9: Int = 0
    var novaRetryN9: Int = 0
    var novaHiddenHost9: String = ""
    var novaExpStr9: Long = 0L
    var novaShadowQ9: MutableList<Ch> = ArrayList<Ch>()
    var novaShadowI9: Int = 0
    var novaShadowFam9: String = ""
    var novaXQ9: MutableList<Ch> = ArrayList<Ch>()
    var novaXI9: Int = 0
    var novaXBuilt9: Boolean = false
    var novaXbusy9: Boolean = false
    var oldFailN9: Int = 0
    var oldLastErr9: String = ""
    var oldReportShown9: Boolean = false
    var novaPhase9: String = ""
    var novaClosedAt9: Long = 0
    var novaLastErr9: String = ""
}
