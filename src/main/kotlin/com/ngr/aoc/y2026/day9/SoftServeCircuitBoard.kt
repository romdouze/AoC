package com.ngr.aoc.y2026.day9

import com.ngr.aoc.common.Dir
import com.ngr.aoc.common.plus
import java.awt.Point
import kotlin.collections.set

class CircuitBoardSolver(
    val width: Int,
    val height: Int,
    tiles: Map<Point, Tile>,
    unresolved: Set<Point>,
) {
    private val tiles = tiles.toMutableMap()
    private val unresolved = unresolved.toMutableSet()

    fun resolveForced(): Map<Point, Tile> {
        var change = true
        while (change) {
            change = false
            unresolved.removeIf { spot ->
                val requiredOuts = spot.requiredOuts()
                val optionalOuts = spot.optionalOuts()

                Tile.placeable().singleOrNull {
                    it.outs.containsAll(requiredOuts) &&
                            it.outs.all { requiredOuts.contains(it) || optionalOuts.contains(it) }
                }?.also {
                    tiles[spot] = it
                    change = true
                }?.let { true }
                    ?: false
            }
        }

        return tiles
    }

    fun resolveFully(): Map<Point, Tile> {
        var change = true
        while (change) {
            change = false
            resolveForced()
            unresolved.removeIf { spot ->
                val requiredOuts = spot.requiredOuts()
                val optionalOuts = spot.optionalOuts()

                Tile.placeable().singleOrNull {
                    it.outs.containsAll(requiredOuts) &&
                            it.outs.all { requiredOuts.contains(it) || optionalOuts.contains(it) } &&
                            it.outs.filter { optionalOuts.contains(it) }.none { out ->
                                isForbidden(spot to it, spot + out)
                            }
                }?.also {
                    tiles[spot] = it
                    change = true
                }?.let { true }
                    ?: false

            }
        }

        return tiles
    }

    private fun isForbidden(tile: Pair<Point, Tile>, spot: Point): Boolean {
        val requiredOuts = spot.requiredOuts(tiles + tile)
        val optionalOuts = spot.optionalOuts(unresolved - tile.first)
        return (requiredOuts.size + optionalOuts.size) % 2 != 0
    }

    private fun Point.requiredOuts() =
        requiredOuts(tiles)

    private fun Point.requiredOuts(tiles: Map<Point, Tile>) =
        Dir.entries.filter {
            val outPos = this + it
            tiles[outPos]?.outs?.contains(it.opposite()) == true
        }

    private fun Point.optionalOuts() =
        optionalOuts(unresolved)

    private fun Point.optionalOuts(unresolved: Set<Point>) =
        Dir.entries.filter {
            val outPos = this + it
            outPos.inside() && unresolved.contains(outPos)
        }

    private fun Point.inside() =
        (0 until width).contains(x) && (0 until height).contains(y)
}

enum class Tile(
    val outs: List<Dir>,
    val printTime: Int,
) {
    `#`(emptyList(), 0),
    `|`(listOf(Dir.U, Dir.D), 2),
    `-`(listOf(Dir.L, Dir.R), 3),
    F(listOf(Dir.D, Dir.R), 5),
    `7`(listOf(Dir.D, Dir.L), 7),
    L(listOf(Dir.U, Dir.R), 11),
    J(listOf(Dir.U, Dir.L), 13);

    companion object {
        fun fromString(s: String) =
            Tile.entries.firstOrNull { it.name == s }

        fun placeable() = listOf(`|`, `-`, F, `7`, L, J)
    }
}

fun computePrintTime(tiles: Map<Point, Tile>) =
    tiles.entries.sumOf { it.value.printTime.toLong() * (1 + 1000 * it.key.x + it.key.y) }