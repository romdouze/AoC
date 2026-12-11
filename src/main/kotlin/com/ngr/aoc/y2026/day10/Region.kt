package com.ngr.aoc.y2026.day10

import com.ngr.aoc.common.Dir
import com.ngr.aoc.common.plus
import java.awt.Point
import java.util.TreeMap
import kotlin.math.max

class Region {
    var WIDTH = 0
    var HEIGHT = 0

    val crystals = mutableSetOf<Point>()
    val robots = mutableSetOf<Point>()
    val shelters = mutableSetOf<Point>()

    private lateinit var distanceFromShelter: Map<Point, Int>

    fun addTile(tile: Tile, spot: Point) {
        when (tile) {
            Tile.CRYSTAL -> crystals += spot
            Tile.ROBOT -> robots += spot
            Tile.SHELTER -> shelters += spot
        }

        WIDTH = max(WIDTH, spot.x)
        HEIGHT = max(HEIGHT, spot.y)
    }

    fun distanceToShelter(from: Point): Int? {
        val toVisit = mutableMapOf(from to 0)
        val visited = mutableSetOf<Point>()

        var distanceToShelter: Int? = null

        while (toVisit.isNotEmpty() && distanceToShelter == null) {
            val (current, dist) = toVisit.entries.first()
            toVisit.remove(current)

            if (shelters.contains(current)) {
                distanceToShelter = dist
            } else {
                if (!visited.contains(current)) {
                    visited.add(current)

                    Dir.entries.forEach { d ->
                        val next = current + d
                        if (!visited.contains(next) &&
                            !toVisit.containsKey(next) &&
                            !crystals.contains(next)
                        ) {
                            toVisit[next] = dist + 1
                        }
                    }
                }
            }
        }

        return distanceToShelter
    }

    fun distanceToSimultaneoushelter(): Int? {
        initDistancesFromShelters()

        val startState = robots.toSet() to 0
        val toVisit = ToVisit(startState)
        val visited = mutableSetOf<Set<Point>>()

        var distanceToShelter: Int? = null

        while (toVisit.isNotEmpty() && distanceToShelter == null) {
            val (current, dist) = toVisit.next()

            if (shelters.containsAll(current)) {
                distanceToShelter = dist
            } else {
                if (!visited.contains(current)) {
                    visited.add(current)

                    Dir.entries.forEach { d ->
                        val next = current.map {
                            val n = it + d
                            if (crystals.contains(n)) it else n
                        }.toSet()
                        if (!visited.contains(next) &&
                            !current.containsAll(next)
                        ) {
                            toVisit.add(next to dist + 1)
                        }
                    }
                }
            }
        }

        return distanceToShelter
    }

    private fun initDistancesFromShelters() {
        distanceFromShelter = shelters.fold(mapOf()) { distances, shelter ->
            distances + distances(shelter)
        }
    }

    private fun distances(from: Point): Map<Point, Int> {
        val distances = mutableMapOf<Point, Int>()

        val toVisit = mutableMapOf(from to 0)
        val visited = mutableSetOf<Point>()

        while (toVisit.isNotEmpty()) {
            val (current, dist) = toVisit.entries.first()
            toVisit.remove(current)

            distances[current] = dist

            if (!visited.contains(current)) {
                visited.add(current)

                Dir.entries.forEach { d ->
                    val next = current + d
                    if (!visited.contains(next) &&
                        !toVisit.containsKey(next) &&
                        !crystals.contains(next)
                    ) {
                        toVisit[next] = dist + 1
                    }
                }
            }
        }

        return distances
    }

    private fun Pair<Set<Point>, Int>.minDistanceToShelter() =
        second + first.maxOf { distanceFromShelter[it] ?: Int.MAX_VALUE }

    inner class ToVisit(startState: Pair<Set<Point>, Int>) {
        private val states = mutableMapOf(startState)
        private val toVisit =
            TreeMap(
                mutableMapOf(startState.minDistanceToShelter() to mutableMapOf(startState))
            )

        fun isNotEmpty() = toVisit.isNotEmpty()

        fun contains(state: Set<Point>) = states.contains(state)

        fun add(state: Pair<Set<Point>, Int>) {
            val existing = states[state.first]
            if ((existing ?: Int.MAX_VALUE) > state.second) {
                val minDistanceToShelter = state.minDistanceToShelter()
                existing?.let { toVisit[minDistanceToShelter + it - state.second]?.remove(state.first) }
                toVisit[minDistanceToShelter]?.putAll(listOf(state))
                    ?: run { toVisit[minDistanceToShelter] = mutableMapOf(state) }
                states[state.first] = state.second
            }
        }

        fun next() =
            toVisit.entries.first().value.let { l ->
                l.entries.last()
                    .also { next ->
                        states.remove(next.key)
                        l.remove(next.key)
                        toVisit.entries.removeIf { it.value.isEmpty() }
                    }
            }
    }
}

enum class Tile(val str: String) {
    CRYSTAL("#"),
    ROBOT("@"),
    SHELTER("S");

    companion object {
        fun fromString(str: String) =
            Tile.entries.firstOrNull { it.str == str }
    }
}