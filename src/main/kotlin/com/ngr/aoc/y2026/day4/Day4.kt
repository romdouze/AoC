package com.ngr.aoc.y2026.day4

import com.ngr.aoc.Day

class Day4 : Day<String, Int, Int>() {
    override fun handleLine(lines: MutableList<String>, line: String) {
        lines.add(line)
    }

    override fun part1(lines: List<String>) =
        lines.sumOf { it.shortestNumberOfInstructions() }

    override fun part2(lines: List<String>) =
        lines.joinToString("") { it }
            .shortestNumberOfInstructions()

    private fun String.shortestNumberOfInstructions(): Int = (1 until length).firstOrNull { i ->
        chunked(i)
            .reduce { acc, chunk ->
                acc.zip(chunk)
                    .joinToString(separator = "") {
                        when {
                            it.first == '?' && it.second != '?' -> "${it.second}"
                            it.first != '?' && it.second == '?' -> "${it.first}"
                            it.first == '?' && it.second == '?' -> "?"
                            it.first == it.second -> "${it.first}"
                            else -> "x" // conflict
                        }
                    } + acc.takeLast(acc.length - chunk.length)
            }.none { it == 'x' }
    } ?: length
}