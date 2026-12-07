package com.ngr.aoc.y2026.day6

import com.ngr.aoc.Day
import com.ngr.aoc.common.flipX
import com.ngr.aoc.common.minus
import com.ngr.aoc.common.plus
import java.awt.Point
import java.io.InputStream
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlin.math.sin

class Day6 : Day<Pair<Int, Int>, Int, Point>() {

    private val gridMap = mutableMapOf<Int, List<Int>>()
    private val coordinateMap = mutableMapOf<Int, Point>()
    private var WIDTH = 0

    override fun readInput(data: InputStream): List<Pair<Int, Int>> {
        return super.readInput(data)
            .also { computeCoordinates(gridMap) }
    }

    override fun handleLine(lines: MutableList<Pair<Int, Int>>, line: String) {
        line.split("-").also {
            val from = it[0].toInt()
            val tos = it[1].split(",").map { it.toInt() }

            gridMap.compute(from) { _, v -> v?.plus(tos) ?: tos }
            tos.forEach { gridMap.compute(it) { _, v -> v?.plus(from) ?: listOf(from) } }

            lines.addAll(tos.map { to -> from to to })
        }
    }

    override fun part1(lines: List<Pair<Int, Int>>) =
        coordinateMap.entries.first { it.value.x == WIDTH / 2 && it.value.y == WIDTH / 2 }.key

    override fun part2(lines: List<Pair<Int, Int>>): Point {
        val wantedP1 = Point(47, 30)
        val wantedP2 = Point(29, 59)
        val wantedP3 = Point(56, 35)

        // Basis vectors
        val wantedu = wantedP2 - wantedP1
        val wantedv = wantedP3 - wantedP2

        // Cross product
        val wantedD = wantedu.x * wantedv.y - wantedu.y * wantedv.x

        val p1 = coordinateMap[1]!!
        val p2 = coordinateMap[2]!!
        val p3 = coordinateMap[3]!!

        // Basis vectors
        val u = p2 - p1
        val v = p3 - p2

        // Cross product
        val D = u.x * v.y - u.y * v.x

        val flip = D.sign != wantedD.sign

        val rotation = u.let {
            if (flip) {
                Point(-p2.x, p2.y) - Point(-p1.x, p1.y)
            } else {
                it
            }
        }.let { actualu ->
            atan2(actualu.y.toDouble(), actualu.x.toDouble()) - atan2(wantedu.y.toDouble(), wantedu.x.toDouble())
        }

        val translation = p1.let {
            val rotated = transform(flip, it, rotation)
            Point(wantedP1.x - rotated.x, wantedP1.y - rotated.y)
        }

        val fixedp2026 = coordinateMap[2026]!!.let { p2026 ->
            val rotated = transform(flip, p2026, rotation)

            val translated = Point(rotated.x + translation.x, rotated.y + translation.y)
            translated
        }

        return fixedp2026
    }

    private fun transform(flip: Boolean, point: Point, rotation: Double): Point {
        val flipCorrected = if (flip) {
            point.flipX()
        } else point

        val rotated = Point(
            (cos(-rotation) * flipCorrected.x - sin(-rotation) * flipCorrected.y).roundToInt(),
            (sin(-rotation) * flipCorrected.x - cos(-rotation) * flipCorrected.y).roundToInt(),
        )
        return rotated
    }

    private fun part2WithMatrix(): Point {
        val wantedP1 = Point(47, 30)
        val wantedP2 = Point(29, 59)
        val wantedP3 = Point(56, 35)

        // Basis vectors
        val wantedu = wantedP2 - wantedP1
        val wantedv = wantedP3 - wantedP2

        val p1 = coordinateMap[1]!!
        val p2 = coordinateMap[2]!!
        val p3 = coordinateMap[3]!!

        // Basis vectors
        val u = p2 - p1
        val v = p3 - p2

        val D = u.x * v.y - u.y * v.x

        // The matrix M = | m11 m12 | that sends u to wantedu and v to wantedv:
        //                | m21 m22 |
        // M = [wantedu wantedv] * inverse([u v]). The divisions by D are exact, and every entry is 0, 1 or -1.
        // It holds the rotation and, if there is one, the flip.
        val m11 = (wantedu.x * v.y - wantedv.x * u.y) / D
        val m12 = (wantedv.x * u.x - wantedu.x * v.x) / D
        val m21 = (wantedu.y * v.y - wantedv.y * u.y) / D
        val m22 = (wantedv.y * u.x - wantedu.y * v.x) / D

        fun transform(p: Point) = Point(m11 * p.x + m12 * p.y, m21 * p.x + m22 * p.y)

        // M only fixes the orientation: the translation is what is left between p1 and wantedP1
        val translation = wantedP1 - transform(p1)

        return transform(coordinateMap[2026]!!) + translation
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

                WIDTH = coordinateMap[current]!!.x + 1

                // Next rows
                var startOfRow: Int? = gridMap[corner.key]!!.first { !coordinateMap.containsKey(it) }

                while (startOfRow != null) {
                    coordinateMap[startOfRow] = Point(0, coordinateMap[current]!!.y + 1)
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

                    startOfRow = gridMap[startOfRow]!!.firstOrNull { !coordinateMap.containsKey(it) }
                }
            }
    }
}