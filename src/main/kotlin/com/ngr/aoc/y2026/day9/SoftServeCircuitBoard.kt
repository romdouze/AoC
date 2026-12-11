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

    private val tracks = mutableMapOf<Int, MutableSet<Point>>()
    private val tileTracks = mutableMapOf<Point, Int>()

    init {
        val untracked = tiles.filterValues { it != Tile.`#` }.toMutableMap()
        var nextId = 0
        while (untracked.isNotEmpty()) {
            val (pos, tile) = untracked.entries.first()

            val track = buildSet {
                addAll(setOf(pos))
                addAll(followTrack(tiles, pos + tile.outs[0], tile.outs[0]))
                addAll(followTrack(tiles, pos + tile.outs[1], tile.outs[1]))
            }

            untracked.keys.removeAll(track)
            tileTracks.putAll(track.associateWith { nextId })
            tracks[nextId++] = track.toMutableSet()
        }
    }

    private fun followTrack(
        tiles: Map<Point, Tile>,
        pos: Point,
        dir: Dir
    ): Set<Point> {
        val track = mutableSetOf<Point>()
        var currentPos = pos
        var currentDir = dir
        while (tiles.containsKey(currentPos)) {
            val currentTile = tiles[currentPos]!!
            track.add(currentPos)
            currentDir = currentTile.outs.first { it != currentDir.opposite() }
            currentPos += currentDir
        }
        return track
    }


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
                    addTile(spot, it)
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
                                wouldLoop(spot to it, spot + out)
                            }
                }?.also {
                    addTile(spot, it)
                    change = true
                }?.let { true }
                    ?: false

            }
        }

        return tiles
    }

    private fun addTile(spot: Point, tile: Tile) {
        tiles[spot] = tile
        if (tile.outs.none { tiles.containsKey(spot + it) }) {
            val nextTrackId = tracks.keys.max() + 1
            tracks[nextTrackId] = mutableSetOf(spot)
            tileTracks[spot] = nextTrackId
        } else {
            tileTracks[spot + tile.outs[0]]?.also { trackIdA ->
                tracks[trackIdA]!!.add(spot)
                tileTracks[spot] = trackIdA

                tileTracks[spot + tile.outs[1]]?.also { trackIdB ->
                    tracks[trackIdA]!!.addAll(tracks[trackIdB]!!)
                    tileTracks.putAll(tracks[trackIdB]!!.associateWith { trackIdA })
                    tracks.remove(trackIdB)
                }
            } ?: run {
                tileTracks[spot + tile.outs[1]]?.also { trackIdB ->
                    tracks[trackIdB]!!.add(spot)
                    tileTracks[spot] = trackIdB
                }
            }
        }
    }

    private fun wouldLoop(tile: Pair<Point, Tile>, spot: Point) =
        spot.requiredOuts(tiles + tile).let { outs ->
            outs.size == 2 &&
                    outs.firstNotNullOf { tileTracks[spot + it] } ==
                    tile.second.outs.first { tile.first + it != spot }
                        .let { tileTracks[tile.first + it] }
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