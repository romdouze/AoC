package com.ngr.aoc.y2026.day11

import com.ngr.aoc.Day
import com.ngr.aoc.common.size

class Day11 : Day<Instruction, Long, Long>() {
    override fun handleLine(lines: MutableList<Instruction>, line: String) {
        lines.add(Instruction.fromString(line))
    }

    override fun part1(lines: List<Instruction>) =
        LogisticsSoftware(lines).compute(2026)

    override fun part2(lines: List<Instruction>) =
        LogisticsSoftware(lines).reverseComputeRanges(2026)
            .sumOf { it.size }
}