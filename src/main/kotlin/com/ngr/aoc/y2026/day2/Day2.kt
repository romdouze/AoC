package com.ngr.aoc.y2026.day2

import com.ngr.aoc.Day
import com.ngr.aoc.common.CircularList

class Day2 : Day<Char, Int, Int>() {

    private companion object {
        private val WAYPOINTS = CircularList("roygbv".toList())
        private val WAYPOINTS_REVERSED = "rvbgyo".toList()
    }

    override fun handleLine(lines: MutableList<Char>, line: String) {
        lines.addAll(line.toList())
    }

    override fun part1(lines: List<Char>) =
        lines.fold(0) { steps, w ->
            WAYPOINTS.indexOfNext(steps, w)
        }

    override fun part2(lines: List<Char>): Int {
        var steps = 1
        val skipped = mutableSetOf<Char>()

        lines.groupingBy { it }.eachCount().let { groupedWaypoints ->
            WAYPOINTS_REVERSED.forEach { w ->
                if (groupedWaypoints.containsKey(w)) {
                    steps += groupedWaypoints[w]!!.times(WAYPOINTS.size) - skipped.size - 1
                    skipped.clear()
                } else {
                    skipped.add(w)
                }
            }
        }

        return steps
    }
}