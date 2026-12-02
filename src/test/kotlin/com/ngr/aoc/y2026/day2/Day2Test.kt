package com.ngr.aoc.y2026.day2

import com.ngr.aoc.common.WithDayTest
import com.ngr.aoc.common.WithInputHandling
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class Day2Test : WithInputHandling, WithDayTest<Day2>(Day2::class) {
    @Nested
    inner class Part2 {
        @Test
        fun test1() {
            val input = """
                rybryb
        """.trimIndent()

            val lines = day.handleInput(input)

            val output = day.part2(lines)

            assertThat(output).isEqualTo(32)
        }

        @Test
        fun test2() {
            val input = """
                vrvbvg
        """.trimIndent()

            val lines = day.handleInput(input)

            val output = day.part2(lines)

            assertThat(output).isEqualTo(33)
        }

        @Test
        fun test3() {
            val input = """
                groovyyoyo
        """.trimIndent()

            val lines = day.handleInput(input)

            val output = day.part2(lines)

            assertThat(output).isEqualTo(55)
        }

        @Test
        fun test4() {
            val input = """
                roygbvroygbvroygbv
        """.trimIndent()

            val lines = day.handleInput(input)

            val output = day.part2(lines)

            assertThat(output).isEqualTo(103)
        }
    }
}