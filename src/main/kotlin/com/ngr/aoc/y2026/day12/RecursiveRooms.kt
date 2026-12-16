package com.ngr.aoc.y2026.day12

import com.ngr.aoc.common.Dir
import com.ngr.aoc.common.plus
import java.awt.Point
import kotlin.math.min

class RecursiveWalker(
    rooms: List<Room>,
) {
    private val START_ROOM = "T"
    private val rooms = rooms.associateBy { it.name }

    fun shortestPathFromLeftToRight(depth: Int) =
        rooms[START_ROOM]!!.shortestPath(Dir.L, Dir.R, rooms, 0, depth)
}

data class Room(
    val name: String,
    val width: Int,
    val height: Int,
    val recursiveLayout: Map<Point, String>,
    val paths: Set<Point>,
) {
    private val entrances = mapOf(
        Dir.L to paths.first { it.x == 0 },
        Dir.U to paths.first { it.y == 0 },
        Dir.R to paths.first { it.x == width - 1 },
        Dir.D to paths.first { it.y == height - 1 },
    )

    private val sides = mapOf(
        Dir.L to recursiveLayout.filterKeys { it.x == 0 },
        Dir.U to recursiveLayout.filterKeys { it.y == 0 },
        Dir.R to recursiveLayout.filterKeys { it.x == width - 1 },
        Dir.D to recursiveLayout.filterKeys { it.y == height - 1 },
    )

    private val pathCache = mutableMapOf<Triple<Dir, Dir, Int>, Long>()
    private val floodCache = mutableMapOf<Point, Map<Point, Long>>()

    fun shortestPath(from: Dir, to: Dir, rooms: Map<String, Room>, depth: Int, maxDepth: Int): Long {
        return pathCache[Triple(from, to, depth)] ?: let {
            if (depth == maxDepth) {
                floodMundane(from, to)
            } else {
                floodRecursive(from, to, rooms, depth, maxDepth)
            }
        }.also { pathCache[Triple(from, to, depth)] = it }
    }

    private fun floodRecursive(from: Dir, to: Dir, rooms: Map<String, Room>, depth: Int, maxDepth: Int) =
        sides[from]!!.minOf { (startPos, _) ->

            val toVisit = mutableMapOf(startPos to from to 0L)
            val visited = mutableSetOf<Pair<Point, Dir>>()
            var outDist: Long? = null

            while (toVisit.isNotEmpty()) {
                val (current, dist) = toVisit.entries.first()
                val (currentPos, currentDir) = current
                val currentRoom = rooms[recursiveLayout[currentPos]!!]!!
                toVisit.remove(current)

                if (currentPos in sides[to]!!) {
                    currentRoom.shortestPath(currentDir.opposite(), to, rooms, depth + 1, maxDepth)
                        .takeIf { it != Long.MAX_VALUE }?.also { outDist = min(outDist ?: Long.MAX_VALUE, dist + it) }
                }
                if (!visited.contains(current)) {
                    visited.add(current)

                    Dir.entries.forEach { d ->
                        val next = currentPos + d
                        if (next.inside() &&
                            !visited.contains(next to d)
                        ) {
                            min(
                                toVisit[next to d] ?: Long.MAX_VALUE,
                                currentRoom.shortestPath(currentDir.opposite(), d, rooms, depth + 1, maxDepth)
                                    .takeIf { it != Long.MAX_VALUE }?.let { dist + it } ?: Long.MAX_VALUE,
                            ).takeIf { it < Long.MAX_VALUE }?.also { toVisit[next to d] = it }

                        }
                    }
                }
            }
            outDist ?: Long.MAX_VALUE
        }

    private fun floodMundane(from: Dir, to: Dir): Long {
        val fromEntrance = entrances[from]!!
        val toEntrance = entrances[to]!!

        if (!floodCache.containsKey(fromEntrance)) {
            val toVisit = mutableMapOf(fromEntrance to 0L)
            val visited = mutableMapOf<Point, Long>()

            while (toVisit.isNotEmpty()) {
                val (current, dist) = toVisit.entries.first()
                toVisit.remove(current)

                if (!visited.contains(current)) {
                    visited[current] = dist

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

            floodCache[fromEntrance] = visited
        }

        return floodCache[fromEntrance]?.getOrDefault(toEntrance, Long.MAX_VALUE) ?: Long.MAX_VALUE
    }

    fun Point.inside() =
        (0 until width).contains(x) && (0 until height).contains(y)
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