package com.ngr.aoc.y2026.day7

import com.ngr.aoc.common.PointD
import com.ngr.aoc.common.minus
import com.ngr.aoc.common.plus
import com.ngr.aoc.common.times
import com.ngr.aoc.common.unaryMinus
import kotlin.math.abs

sealed class ShovelDirection(
    val location: String,
    val reverseLocations: List<String> = emptyList(),
    val origin: ShovelDirection? = null,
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
                    PointD(it.groups["x"]!!.value.toDouble(), it.groups["y"]!!.value.toDouble())
                )
            } ?: FROM_PATTERN.matchEntire(input)?.let {
                From(
                    it.groups["loc"]!!.value,
                    PointD(
                        it.groups["x"]!!.value.toDouble(),
                        it.groups["y"]!!.value.toDouble(),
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

    abstract fun computePos(directions: Map<String, List<ShovelDirection>>, visited: Set<ShovelDirection>): Partial
    abstract fun reverseFor(location: String): ShovelDirection
}

class At(
    location: String,
    val at: PointD,
) : ShovelDirection(location) {
    override fun computePos(directions: Map<String, List<ShovelDirection>>, visited: Set<ShovelDirection>) =
        Partial(at)

    override fun reverseFor(location: String) =
        throw IllegalStateException("No reverse for At")
}

class From(
    location: String,
    val dir: PointD,
    val from: String,
    origin: ShovelDirection? = null,
) : ShovelDirection(location, listOf(from), origin) {
    override fun computePos(directions: Map<String, List<ShovelDirection>>, visited: Set<ShovelDirection>) =
        directions.computePos(from, visited + (origin ?: this)).let { Partial(it.constant + dir, it.unknowns) }

    override fun reverseFor(location: String) = From(location, -dir, this.location, this)
}

class Between(
    location: String,
    val from: String,
    val to: String,
) : ShovelDirection(location, listOf(from, to)) {
    override fun computePos(directions: Map<String, List<ShovelDirection>>, visited: Set<ShovelDirection>): Partial {
        val fromPos = directions.computePos(from, visited + this)
        val toPos = directions.computePos(to, visited + this)

        return between(fromPos, toPos)
    }

    override fun reverseFor(location: String) =
        MirrorFrom(location, if (location == from) to else from, this.location, this)
}

class MirrorFrom(
    location: String,
    val source: String,
    val mirror: String,
    origin: ShovelDirection,
) : ShovelDirection(location, listOf(source, mirror), origin) {
    override fun computePos(directions: Map<String, List<ShovelDirection>>, visited: Set<ShovelDirection>): Partial {
        val source = directions.computePos(source, origin?.let { visited + it } ?: visited)
        val mirror = directions.computePos(mirror, origin?.let { visited + it } ?: visited)
        return mirror + mirror - source
    }

    override fun reverseFor(location: String): ShovelDirection {
        TODO("Not yet implemented")
    }
}

fun Map<String, List<ShovelDirection>>.computePos(location: String, visited: Set<ShovelDirection>): Partial {
    val allPartials = (
            get(location)?.filter { !visited.contains(it) }
                ?.mapNotNull { it.computePos(this, visited).solveFor(location) }
                ?: emptyList()
            ) + findReverseFor(location, visited)
        .mapNotNull { it.computePos(this, visited).solveFor(location) }

    return allPartials.takeIf { it.isNotEmpty() }
        ?.minByOrNull { it.unknowns.size }
        ?: Partial(PointD.ZERO, mapOf(location to 1.0))
}

fun Map<String, List<ShovelDirection>>.findReverseFor(
    location: String,
    visited: Set<ShovelDirection>
): List<ShovelDirection> =
    values.flatten()
        .filter { it.reverseLocations.contains(location) && !visited.contains(it) }
        .map { it.reverseFor(location) }

// position = constant + sum (unknown * coef)
data class Partial(
    val constant: PointD,
    val unknowns: Map<String, Double> = emptyMap(),
) {
    fun solveFor(location: String): Partial? =
        unknowns[location]?.let {
            if ((it - 1.0).isZero()) return null
            else Partial(constant, unknowns - location) * (1.0 / (1.0 - it))
        } ?: this

    operator fun plus(other: Partial) =
        Partial(
            constant + other.constant, unknowns.mergeWith(other.unknowns) { a, b -> (a ?: 0.0) + (b ?: 0.0) }
                .filterValues { !it.isZero() }
        )

    operator fun minus(other: Partial) =
        Partial(
            constant - other.constant, unknowns.mergeWith(other.unknowns) { a, b -> (a ?: 0.0) - (b ?: 0.0) }
                .filterValues { !it.isZero() }
        )

    operator fun times(scalar: Double) =
        Partial(constant * scalar, unknowns.mapValues { it.value * scalar }
            .filterValues { !it.isZero() })
}

fun between(from: Partial, to: Partial) =
    (from + to) * 0.5

fun Map<String, Double>.mergeWith(other: Map<String, Double>, mergeFunction: (a: Double?, b: Double?) -> Double) =
    (keys + other.keys).associateWith { mergeFunction(this[it], other[it]) }

fun Double.isZero() = abs(this) < 1e-9