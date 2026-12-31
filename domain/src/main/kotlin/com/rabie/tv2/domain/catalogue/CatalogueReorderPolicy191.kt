package com.rabie.tv2.domain.catalogue

/** Computes a bounded adjacent target for catalogue reorder interactions. */
object CatalogueReorderPolicy191 {
    enum class Direction { UP, DOWN }

    fun adjacentTarget(index: Int, size: Int, direction: Direction): Int? = when (direction) {
        Direction.UP -> if (index > 0 && index < size) index - 1 else null
        Direction.DOWN -> if (index >= 0 && index < size - 1) index + 1 else null
    }
}
