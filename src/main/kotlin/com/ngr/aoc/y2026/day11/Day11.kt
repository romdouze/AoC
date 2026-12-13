package com.ngr.aoc.y2026.day11

import com.ngr.aoc.Day

class Day11 : Day<Instruction, Long, Int>() {
    override fun handleLine(lines: MutableList<Instruction>, line: String) {
        lines.add(Instruction.fromString(line))
    }

    override fun part1(lines: List<Instruction>) =
        LogisticsSoftware(lines).compute(2026)

    override fun part2(lines: List<Instruction>) =
        LogisticsSoftware(lines).reverseCompute(2026).size
}