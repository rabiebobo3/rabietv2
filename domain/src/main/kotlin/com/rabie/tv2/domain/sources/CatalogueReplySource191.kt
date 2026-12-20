package com.rabie.tv2.domain.sources

import java.io.Reader

/** Reader ownership boundary for large catalogue replies, including temporary-file release. */
interface CatalogueReplySource191 {
    fun open(body: String): Reader
    fun release(body: String)
}
