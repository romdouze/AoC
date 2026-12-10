package com.ngr.aoc.y2026.day9

import com.ngr.aoc.Day
import java.awt.Point

class Day9 : Day<String, Long, Long>() {

    private var WIDTH = 0
    private var HEIGHT = 0
    private val tiles = mutableMapOf<Point, Tile>()
    private val unresolved = mutableSetOf<Point>()

    private lateinit var circuitBoardSolver: CircuitBoardSolver

    override fun handleLine(lines: MutableList<String>, line: String) {
        line.forEachIndexed { x, c ->
            val pos = Point(x, HEIGHT)
            Tile.fromString(c.toString())?.also { tiles[pos] = it }
                ?: unresolved.add(pos)
        }
        WIDTH = line.length
        HEIGHT++
    }

    override fun part1(lines: List<String>): Long {
        circuitBoardSolver = CircuitBoardSolver(WIDTH, HEIGHT, tiles, unresolved)
        return computePrintTime(circuitBoardSolver.resolveForced())

    }

    override fun part2(lines: List<String>): Long {
        circuitBoardSolver = CircuitBoardSolver(WIDTH, HEIGHT, tiles, unresolved)
        return computePrintTime(
            circuitBoardSolver.resolveFully()
//                .also { it.print() }
        )
    }

    private fun Map<Point, Tile>.print() =
        (0 until HEIGHT).forEach { y ->
            (0 until WIDTH).forEach { x ->
                print(get(Point(x, y)) ?: ".")
            }
            println()
        }
}