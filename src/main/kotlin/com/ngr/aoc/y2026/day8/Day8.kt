package com.ngr.aoc.y2026.day8

import com.ngr.aoc.Day

class Day8 : Day<String, String, String>() {

    var seed: String = ""
    var start: Int = 0
    var length: Int = 0

    override fun handleLine(lines: MutableList<String>, line: String) {
        val split = line.split(": ")
        when (split[0]) {
            "Seed" -> seed = split[1]
            "Password start" -> start = split[1].toInt() - 1
            "Password length" -> length = split[1].toInt()
        }
    }

    override fun part1(lines: List<String>) =
        PasswordGenerator(seed, start, length).generateByReverse()

    override fun part2(lines: List<String>) =
        PasswordGenerator(seed, start, length, padding = 100000000000000).generate()
}