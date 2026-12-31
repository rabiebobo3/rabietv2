package com.rabie.tv2.domain.sources

object StalkerPageBoundary {
    fun pages(total: Long, size: Long): Int? {
        if (total < 0 || size <= 0 || size > 100000 || total > 100000000) return null
        return ((total + size - 1) / size).coerceAtLeast(1).coerceAtMost(2000).toInt()
    }
    fun done(page: Int, count: Int, added: Int, pages: Int?, stopOnNoNew: Boolean): Boolean {
        if (count == 0) return true
        if (pages != null) return page >= pages
        return count < 14 || (stopOnNoNew && added == 0)
    }
}
