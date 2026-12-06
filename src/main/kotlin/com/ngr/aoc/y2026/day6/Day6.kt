package com.ngr.aoc.y2026.day6

import com.ngr.aoc.Day
import java.awt.Point

class Day6 : Day<Pair<Int, Int>, Int, Int>() {

    private val gridMap = mutableMapOf<Int, List<Int>>()
    private val coordinateMap = mutableMapOf<Int, Point>()

    override fun handleLine(lines: MutableList<Pair<Int, Int>>, line: String) {
        line.split("-").also {
            val from = it[0].toInt()
            val tos = it[1].split(",").map { it.toInt() }

            gridMap.compute(from) { _, v -> v?.plus(tos) ?: tos }
            tos.forEach { gridMap.compute(it) { _, v -> v?.plus(from) ?: listOf(from) } }

            lines.addAll(tos.map { to -> from to to })
        }
    }

    override fun part1(lines: List<Pair<Int, Int>>): Int {
        computeCoordinates(gridMap)
        return 0
    }

    override fun part2(lines: List<Pair<Int, Int>>): Int {
        TODO("Not yet implemented")
    }

    private fun computeCoordinates(gridMap: Map<Int, List<Int>>) {
        gridMap.entries.first { it.value.size == 2 }
            .also { corner ->
                coordinateMap[corner.key] = Point(0, 0)

                // First row
                var current = corner.key
                do {
                    val currentCoordinates = coordinateMap[current]!!
                    val next = gridMap[current]!!.first { gridMap[it]!!.size < 4 && !coordinateMap.containsKey(it) }
                    coordinateMap[next] = Point(currentCoordinates.x + 1, 0)
                    current = next
                } while (gridMap[current]!!.size > 2)

                // Next rows
                var startOfRow = gridMap[corner.key]!!.first { !coordinateMap.containsKey(it) }
                coordinateMap[startOfRow] = Point(0, 1)
                current = startOfRow
                do {
                    val currentCoordinates = coordinateMap[current]!!
                    val next = gridMap[current]!!.first {
                        !coordinateMap.containsKey(it) &&
                                gridMap[it]!!.any { coordinateMap.containsKey(it) && it != current }
                    }
                    coordinateMap[next] = Point(currentCoordinates.x + 1, currentCoordinates.y)
                    current = next
                } while (gridMap[current]!!.size > 3)
            }
    }
}