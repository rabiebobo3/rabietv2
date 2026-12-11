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
import java.io.*;
import java.util.*;

/** Stable recovery and rescue state per Activity; never replace during a request. */
internal class MainRecoverySession191 {
    @Volatile var videoFrameAt135: Long = 0L
    var liveForeground151: Boolean = false
    var liveSelectedAt151: Long = 0L
    var liveLastPos151: Long = -1L
    var liveProgressAt151: Long = 0L
    var liveRetry151: Boolean = false
    var liveUserPaused151: Boolean = false
    var rescuePlaybackUrl135: String = ""
    var rescuePlaybackKey135: String = ""
    var recoveryKey135: String = ""
    var recoveryEvents135: java.util.ArrayDeque<Long> = java.util.ArrayDeque<Long>()
    var recoveryLast135: Long = 0L
    var freezeRun9: Runnable? = null
    var freezePos9: Long = -1
    var freezeBad9: Int = 0
    var freezeFull9: Long = 0
    var backupBusy116: Boolean = false
    var backupName116: String = ""
    var backupIdx116: Int = 0
    var backupUrls116: java.util.ArrayList<String> = java.util.ArrayList()
    var backupRequestGeneration136: Int = 0
    var backupRequestKey136: String = ""
    var bufferingStartTime: Long = 0
    var stallCount: Int = 0
    var stallStage: Int = 0
    val liveGate151: LiveRecovery151 = LiveRecovery151()
    val liveErrors136: LiveFailureBudget136 = LiveFailureBudget136()
}
