package com.rabie.tv2.features.home

import java.io.File

/** Narrow capability handed to the home UI; file/network ownership stays in its Data adapter. */
internal interface HomeBackgroundAccess191 {
    fun file(index: Int): File
    fun download(onChanged: () -> Unit)
}
