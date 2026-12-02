package com.ngr.aoc.common

class CircularList<T>(
    initialItems: List<T>
) {
    private val items: MutableList<T> = initialItems.toMutableList()

    val size = initialItems.size

    fun move(fromIndex: Int, toIndex: Long) {
        add(toIndex, items.removeAt(fromIndex))
    }

    fun indexOf(item: T) =
        items.toSet().indexOf(item)

    fun indexOfNext(from: Int, item: T): Int {
        val fromIndex = from.actualIndex()
        return indexOf(item).let { from / items.size * items.size + if (it <= fromIndex) it + items.size else it }
    }

    private fun add(index: Long, value: T) {
        items.add(index.actualIndex(), value)
    }

    operator fun get(index: Int) =
        items[index.actualIndex()]

    private fun Int.actualIndex(): Int = mod(items.size)
    private fun Long.actualIndex(): Int = mod(items.size)
}