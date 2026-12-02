package com.ngr.aoc.y2026.day1

import com.ngr.aoc.Day
import com.ngr.aoc.common.sortByCountDesc

class Day1 : Day<Int, Int, Int>() {
    override fun handleLine(lines: MutableList<Int>, line: String) {
        lines.add(line.toInt())
    }

    override fun part1(lines: List<Int>) =
        lines.sortByCountDesc()
            .take(3)
            .map { it.key }
            .reduce(Int::times)

    override fun part2(lines: List<Int>) =
        lines.sortByCountDesc()
            .takeLast(3)
            .map { it.key }
            .reduce(Int::times)
}