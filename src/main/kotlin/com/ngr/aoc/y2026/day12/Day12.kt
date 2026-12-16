package com.ngr.aoc.y2026.day12

import com.ngr.aoc.Day
import java.io.InputStream

class Day12 : Day<Room, Long, Long>() {

    private lateinit var roomBuilder: RoomBuilder

    private companion object {
        private val ROOM_PATTERN = """Room "(?<name>\w+)":""".toRegex()
        private val PATHS_PATTERN = """[#.]+""".toRegex()
    }

    override fun readInput(data: InputStream): List<Room> {
        return super.readInput(data) + roomBuilder.build()
    }

    override fun handleLine(lines: MutableList<Room>, line: String) {
        ROOM_PATTERN.matchEntire(line)?.groups["name"]?.value?.let {
            if (this::roomBuilder.isInitialized) {
                lines.add(roomBuilder.build())
            }
            roomBuilder = RoomBuilder(it)
        } ?: run {
            if (PATHS_PATTERN.matches(line)) {
                roomBuilder.addPathsRow(line)
            } else if (line.isNotBlank()) {
                roomBuilder.addRecursiveRow(line)
            }
        }
    }

    override fun part1(lines: List<Room>) =
        RecursiveWalker(lines).shortestPathFromLeftToRight(2)

    override fun part2(lines: List<Room>): Long {
        TODO("Not yet implemented")
    }
}