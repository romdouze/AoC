package com.ngr.aoc.y2026.day12

import com.ngr.aoc.common.Dir
import com.ngr.aoc.common.generateAllPairs
import com.ngr.aoc.common.plus
import java.awt.Point

class RecursiveWalker(
    rooms: List<Room>,
) {
    private val START_ROOM = "T"
    private val rooms = rooms.associateBy { it.name }

    fun shortestPathFromLeftToRight(): Long {
        rooms[START_ROOM]!!.let {

        }
    }
}

data class Room(
    val name: String,
    val width: Int,
    val height: Int,
    val recursiveLayout: Map<Point, String>,
    val paths: Set<Point>,
) {

    fun flood(depth: Int, maxDepth: Int): Map<Pair<Dir, Dir>, Long> {
        if (depth == maxDepth) {

        }
    }

    private fun floodMundane(): Map<Pair<Dir, Dir>, Int?> {
        val entrances = mapOf(
            Dir.L to paths.first { it.x == 0 },
            Dir.U to paths.first { it.y == 0 },
            Dir.R to paths.first { it.x == width - 1 },
            Dir.D to paths.first { it.y == height - 1 },
        )

        return Dir.entries.generateAllPairs().associateWith { inOut ->
            val toVisit = mutableMapOf(entrances[inOut.first]!! to 0)
            val visited = mutableSetOf<Point>()
            var outDist: Int? = null

            while (toVisit.isNotEmpty() && outDist == null) {
                val (current, dist) = toVisit.entries.first()
                toVisit.remove(current)

                if (current == entrances[inOut.second]!!) {
                    outDist = dist
                } else {
                    if (!visited.contains(current)) {
                        visited.add(current)

                        Dir.entries.forEach { d ->
                            val next = current + d
                            if (next.inside() &&
                                !visited.contains(next) &&
                                !toVisit.containsKey(next) &&
                                paths.contains(next)
                            ) {
                                toVisit[next] = dist + 1
                            }
                        }
                    }
                }
            }

            outDist
        }.filterValues { it != null }
    }

    fun Point.inside() =
        (0..width).contains(x) && (0..height).contains(y)
}

class RoomBuilder(
    val name: String,
) {
    var width: Int = 0
    var height: Int = 0

    val recursiveLayout = mutableMapOf<Point, String>()
    val paths = mutableSetOf<Point>()

    fun addRecursiveRow(row: String) {
        row.forEachIndexed { x, c -> recursiveLayout[Point(x, height)] = c.toString() }
        height++
        width = row.length
    }

    fun addPathsRow(row: String) {
        if (paths.isEmpty()) {
            height = 0
        }
        row.forEachIndexed { x, c -> if (c == '.') paths.add(Point(x, height)) }
        height++
        width = row.length
    }

    fun build() =
        Room(
            name,
            width,
            height,
            recursiveLayout,
            paths,
        )
}