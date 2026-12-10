package com.ngr.aoc.common

import java.awt.Point
import kotlin.math.roundToInt

operator fun Point.plus(other: Point) =
    Point(x + other.x, y + other.y)

operator fun Point.plus(dir: Dir) =
    Point(x + dir.dx, y + dir.dy)

operator fun Point.minus(other: Point) =
    Point(x - other.x, y - other.y)

operator fun Point.minus(dir: Dir) =
    Point(x - dir.dx, y - dir.dy)

fun Point.flipX() =
    Point(-x, y)

operator fun Point.unaryMinus() =
    Point(-x, -y)

fun between(a: Point, b: Point) =
    Point((a.x + b.x) / 2, (a.y + b.y) / 2)

data class PointD(
    val x: Double,
    val y: Double,
) {
    companion object {
        val ZERO = PointD(0.0, 0.0)
    }

    fun toPoint() =
        Point(x.roundToInt(), y.roundToInt())
}

operator fun PointD.plus(other: PointD) =
    PointD(x + other.x, y + other.y)

operator fun PointD.minus(other: PointD) =
    PointD(x - other.x, y - other.y)

operator fun PointD.unaryMinus() =
    PointD(-x, -y)

operator fun PointD.times(scalar: Double) =
    PointD(x * scalar, y * scalar)

operator fun PointD.div(scalar: Double) =
    PointD(x / scalar, y / scalar)

fun between(a: PointD, b: PointD) =
    PointD((a.x + b.x) / 2, (a.y + b.y) / 2)