package com.ngr.aoc.y2026.day3

import com.ngr.aoc.Day
import com.ngr.aoc.y2025.day4.HEIGHT
import com.ngr.aoc.y2025.day4.WIDTH
import java.awt.Point

var WIDTH: Int = 0
var HEIGHT: Int = 0

class Day3 : Day<Point, Int, Int>() {
    override fun handleLine(lines: MutableList<Point>, line: String) {
        WIDTH = line.length
        line.forEachIndexed { x, c ->
            if (c == '#') {
                val pos = Point(x, HEIGHT)
                lines.add(pos)
            }
        }
        HEIGHT++
    }

    override fun part1(lines: List<Point>) =
        lines.sumOf { p ->
            (1 until WIDTH - p.x).count { size ->
                p.y + size < HEIGHT &&
                        lines.containsAll(
                            listOf(
                                Point(p.x + size, p.y),
                                Point(p.x + size, p.y + size),
                                Point(p.x, p.y + size),
                            )
                        )
            }
        }

    /**
     * .p...
     * ...a.
     * c....
     * ..b..
     * .....
     */
    override fun part2(lines: List<Point>) =
        lines.sumOf { p ->
            (1 until WIDTH - p.x).sumOf { dx ->
                (0 until HEIGHT - p.y).count { dy ->
                    val a = Point(p.x + dx, p.y + dy)
                    val b = Point(a.x - dy, a.y + dx)
                    val c = Point(b.x - dx, b.y - dy)
                    a.inside() && b.inside() && c.inside() &&
                            lines.containsAll(listOf(a, b, c))
                }
            }
        }

    private fun Point.inside() =
        (0 until WIDTH).contains(x) && (0 until HEIGHT).contains(y)
}