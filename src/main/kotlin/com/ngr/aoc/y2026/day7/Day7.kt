package com.ngr.aoc.y2026.day7

import com.ngr.aoc.Day
import com.ngr.aoc.common.Solver
import java.awt.Point

class Day7 : Day<ShovelDirection, Point, Point>() {
    override fun handleLine(lines: MutableList<ShovelDirection>, line: String) {
        lines.add(ShovelDirection.fromString(line))
    }

    override fun part1(lines: List<ShovelDirection>) =
        Solver<SPointD>().apply {
            lines.forEach {
                addRow(it.toSolverRow())
            }
        }.solvefor("SHOVEL")?.toPoint()
            ?: throw IllegalStateException("SHOVEL could not be resolved")

    override fun part2(lines: List<ShovelDirection>) =
        Solver<SPointD>().apply {
            lines.forEach {
                addRow(it.toSolverRow())
            }
        }.solvefor("X")?.toPoint()
            ?: throw IllegalStateException("X could not be resolved")
}