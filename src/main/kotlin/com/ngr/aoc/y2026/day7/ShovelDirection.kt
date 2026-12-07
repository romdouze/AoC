package com.ngr.aoc.y2026.day7

import com.ngr.aoc.common.plus
import java.awt.Point

sealed class ShovelDirection(
    val location: String,
    val dependencies: Set<String> = emptySet(),
) {
    companion object {
        private val AT_PATTERN = """(?<loc>\w+) is at (?<x>\d+),(?<y>\d+)""".toRegex()
        private val FROM_PATTERN =
            """(?<loc>\w+) is (?<x>[+-]\d+),(?<y>[+-]\d+) from (?<from>\w+)""".toRegex()
        private val BETWEEN_PATTERN = """(?<loc>\w+) is between (?<from>\w+) and (?<to>\w+)""".toRegex()

        fun fromString(input: String): ShovelDirection =
            AT_PATTERN.matchEntire(input)?.let {
                At(
                    it.groups["loc"]!!.value,
                    Point(it.groups["x"]!!.value.toInt(), it.groups["y"]!!.value.toInt())
                )
            } ?: FROM_PATTERN.matchEntire(input)?.let {
                From(
                    it.groups["loc"]!!.value,
                    Point(
                        it.groups["x"]!!.value.toInt(),
                        it.groups["y"]!!.value.toInt(),
                    ),
                    it.groups["from"]!!.value,
                )
            } ?: BETWEEN_PATTERN.matchEntire(input)?.let {
                Between(
                    it.groups["loc"]!!.value,
                    it.groups["from"]!!.value,
                    it.groups["to"]!!.value,
                )
            } ?: throw IllegalArgumentException("Invalid input")
    }

    abstract fun computePos(directions: Map<String, List<ShovelDirection>>): Point
}

class At(
    location: String,
    val at: Point,
) : ShovelDirection(location) {
    override fun computePos(directions: Map<String, List<ShovelDirection>>) = at
}

class From(
    location: String,
    val dir: Point,
    val from: String,
) : ShovelDirection(location, setOf(from)) {
    override fun computePos(directions: Map<String, List<ShovelDirection>>) =
        directions[from]!!
            .map { it.computePos(directions) + dir }
            .first()
}

class Between(
    location: String,
    val from: String,
    val to: String,
) : ShovelDirection(location, setOf(from, to)) {
    override fun computePos(directions: Map<String, List<ShovelDirection>>) =
        (directions[from]!! to directions[to]!!)
            .let {
                val fromPos = it.first.first().computePos(directions)
                val toPos = it.second.first().computePos(directions)
                Point((fromPos.x + toPos.x) / 2, (fromPos.y + toPos.y) / 2)
            }
}