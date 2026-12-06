package com.ngr.aoc.y2026.day5

import com.ngr.aoc.Day
import com.ngr.aoc.common.generateAllSubSequences

class Day5 : Day<MicrowaveButton, Int, Int>() {
    override fun handleLine(
        lines: MutableList<MicrowaveButton>,
        line: String
    ) {
        lines.addAll(
            line.split(" ").map { MicrowaveButton.fromString(it) }
        )
    }

    override fun part1(lines: List<MicrowaveButton>) =
        lines.generateAllSubSequences(3)
            .map {
                it.fold(0) { value, button ->
                    button.compute(value)
                }
            }.distinct().sum()

    override fun part2(lines: List<MicrowaveButton>): Int {
        val numbers = mutableSetOf<Int>()

        val toVisit = lines.map { 0 to listOf(it) }.toMutableList()

        while (toVisit.isNotEmpty()) {
            val next = toVisit.removeFirst()
            numbers.add(next.first)
            lines.forEach { button ->
                val value = button.compute(next.first)
                if (value < 10000 && !numbers.contains(value))
                    toVisit.add(value to next.second + button)
            }
        }

        return numbers.sum()
    }

}