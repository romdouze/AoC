package com.ngr.aoc.common

import java.awt.Point


operator fun Point.plus(other: Point) =
    Point(x + other.x, y + other.y)

operator fun Point.minus(other: Point) =
    Point(x - other.x, y - other.y)

fun Point.flipX() =
    Point(-x, y)