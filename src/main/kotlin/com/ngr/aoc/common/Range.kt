package com.ngr.aoc.common

fun List<LongRange>.aggregate(mergeNeighbours: Boolean = false): List<LongRange> {
    val aggregated = mutableListOf<LongRange>()

    sortedBy { it.first }.forEach { range ->
        if (aggregated.isEmpty()) {
            aggregated.add(range)
        } else {
            val last = aggregated.last()
            if (!last.contains(range)) {
                if (!mergeNeighbours && last.contains(range.first) ||
                    mergeNeighbours && (last.first..last.last + 1).contains(range.first)
                ) {
                    aggregated[aggregated.lastIndex] = last.first..range.last
                } else {
                    aggregated.add(range)
                }
            }
        }
    }

    return aggregated
}

fun LongRange.contains(other: LongRange) =
    contains(other.first) && contains(other.last)

val LongRange.size: Long
    get() = last - first + 1
