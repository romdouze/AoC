package com.ngr.aoc.y2026.day7

import com.ngr.aoc.Day
import java.awt.Point

class Day7 : Day<ShovelDirection, Point, Point>() {
    private val directions = mutableMapOf<String, List<ShovelDirection>>()

    override fun handleLine(lines: MutableList<ShovelDirection>, line: String) {
        line.also {
            ShovelDirection.fromString(it).also { direction ->
                directions.compute(direction.location) { _, v ->
                    v?.plus(direction) ?: listOf(direction)
                }
            }
        }
    }

    override fun part1(lines: List<ShovelDirection>) =
        directions["SHOVEL"]!!.first().computePos(directions)

    override fun part2(lines: List<ShovelDirection>) =
        directions["X"]!!.first().computePos(directions)
}