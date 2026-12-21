package com.rabie.tv2.features.downloads.ui

import android.app.Activity;
import com.rabie.tv2.R

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.View;
import android.widget.Button;
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.core.storage.*

object OfflineStyle149 {
    val gold=Color.rgb(245,198,66)
    val ink=Color.rgb(10,17,32)
    val muted=Color.rgb(168,181,203)
    fun dp(c:Context,n:Int)=(n*c.resources.displayMetrics.density).toInt()
    fun shape(c:Context,color:Int,stroke:Int=Color.TRANSPARENT):GradientDrawable = GradientDrawable().apply {
        setColor(color);cornerRadius=dp(c,18).toFloat();setStroke(dp(c,1),stroke)
    }
    fun button(c:Context,label:String,primary:Boolean=false):Button=Button(c).apply {
        text=label;isAllCaps=false;textSize=15f;typeface=Typeface.create("sans-serif-medium",Typeface.NORMAL)
        setTextColor(if(primary) ink else gold);backgroundTintList=null
        background=StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_focused),shape(c,if(primary) Color.WHITE else Color.rgb(41,54,77),gold))
            addState(intArrayOf(android.R.attr.state_pressed),shape(c,Color.rgb(188,151,48),gold))
            addState(intArrayOf(),shape(c,if(primary) gold else ink,if(primary) gold else Color.rgb(87,76,44)))
        }
        setPadding(dp(c,18),dp(c,8),dp(c,18),dp(c,8));minHeight=dp(c,48);minimumHeight=dp(c,48)
    }
    @Suppress("DEPRECATION") fun immersive(window:android.view.Window){
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN)
        window.decorView.systemUiVisibility=View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        if(android.os.Build.VERSION.SDK_INT>=28){val p=window.attributes;p.layoutInDisplayCutoutMode=android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;window.attributes=p}
    }
}
