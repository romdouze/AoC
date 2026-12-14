package com.ngr.aoc.y2026.day12

import java.awt.Point

data class Room(
    val name: String,
    val width: Int,
    val height: Int,
    val recursiveLayout: Map<Point, String>,
    val paths: Set<Point>,
) {

    fun Point.inside() =
        (0..width).contains(x) && (0..height).contains(y)
}

class RoomBuilder(
    val name: String,
) {
    var width: Int = 0
    var height: Int = 0

    val recursiveLayout = mutableMapOf<Point, String>()

    fun addRecursiveRow(row: String) {

    }
}