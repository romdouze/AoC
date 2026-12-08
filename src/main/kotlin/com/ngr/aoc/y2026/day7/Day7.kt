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
        directions.computePos("SHOVEL", emptySet())
            .takeIf { it.unknowns.isEmpty() }
            ?.constant?.toPoint()
            ?: throw IllegalStateException("SHOVEL could not be resolved")

    override fun part2(lines: List<ShovelDirection>) =
        directions.computePos("X", emptySet())
            .takeIf { it.unknowns.isEmpty() }
            ?.constant?.toPoint()
            ?: throw IllegalStateException("X could not be resolved")
}