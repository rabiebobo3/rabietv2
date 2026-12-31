package com.rabie.tv2.features.home

import com.rabie.tv2.core.lifecycle.AndroidWindowContext191
import com.rabie.tv2.core.lifecycle.AndroidWindowHost191
/** Home-owned adapter exposing only screen/window and Home update state to App UI bindings. */
class HomeUpdateBinding191(
    host: AndroidWindowHost191,
    val state: HomeUpdateState191
) : AndroidWindowContext191(host)
