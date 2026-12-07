package com.ngr.aoc.y2026.day7

import com.ngr.aoc.common.PointD
import com.ngr.aoc.common.Solver
import com.ngr.aoc.common.div
import com.ngr.aoc.common.minus
import com.ngr.aoc.common.plus
import com.ngr.aoc.common.times

sealed class ShovelDirection(
    val location: String,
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

    abstract fun toSolverRow(): Solver.Row<SPointD>
}

class At(
    location: String,
    val at: PointD,
) : ShovelDirection(location) {
    override fun toSolverRow() = Solver.Row(SPointD(at), mapOf(location to 1.0))
}

class From(
    location: String,
    val dir: PointD,
    val from: String,
) : ShovelDirection(location) {

    override fun toSolverRow() = Solver.Row(SPointD(dir), mapOf(location to 1.0, from to -1.0))
}

class Between(
    location: String,
    val from: String,
    val to: String,
) : ShovelDirection(location) {

    override fun toSolverRow() = Solver.Row(SPointD(PointD.ZERO), mapOf(location to 2.0, from to -1.0, to to -1.0))
}

data class SPointD(
    val point: PointD,
) : Solver.Value<SPointD> {
    override fun plus(other: SPointD) = SPointD(point + other.point)

    override fun minus(other: SPointD) = SPointD(point - other.point)

    override fun times(scalar: Double) = SPointD(point * scalar)

    override fun div(scalar: Double) = SPointD(point / scalar)

    fun toPoint() = point.toPoint()
}