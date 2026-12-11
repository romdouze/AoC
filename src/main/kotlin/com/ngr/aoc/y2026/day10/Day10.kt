package com.ngr.aoc.y2026.day10

import com.ngr.aoc.Day
import java.awt.Point

class Day10 : Day<Region, Long, Long>() {

    private var currentRegion = Region()
    private var currentHeight = 0

    override fun handleLine(lines: MutableList<Region>, line: String) {
        line.forEachIndexed { x, c ->
            Tile.fromString(c.toString())
                ?.let { currentRegion.addTile(it, Point(x, currentHeight)) }
        }

        currentHeight++
        if (line.isEmpty()) {
            lines.add(currentRegion)
            currentHeight = 0
            currentRegion = Region()
        }
    }

    override fun part1(lines: List<Region>) =
        lines.fold(1L) { acc, region ->
            acc * region.robots.sumOf { region.distanceToShelter(it) ?: 0 }.toLong()
        }

    override fun part2(lines: List<Region>) =
        lines.fold(1L) { acc, region ->
            acc * (region.distanceToSimultaneoushelter()?.toLong() ?: 1L)
        }
}