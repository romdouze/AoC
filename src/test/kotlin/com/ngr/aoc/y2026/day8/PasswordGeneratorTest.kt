package com.ngr.aoc.y2026.day8

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class PasswordGeneratorTest {
    @Test
    fun `finds origin seed for single in seed`() {
        val generator = PasswordGenerator("abcde", 60, 8)

        val origin = generator.findOriginSeed(2L..2L)

        assertThat(origin).isEqualTo(mapOf(2L to 2))
    }

    @Test
    fun `finds origin seed for single off seed`() {
        val generator = PasswordGenerator("abcde", 60, 8)

        val origin = generator.findOriginSeed(10L..10L)

        assertThat(origin).isEqualTo(mapOf(10L to 2))
    }

    @Test
    fun `finds origin seed for single off seed deep`() {
        val generator = PasswordGenerator("abcde", 60, 8)

        val origin = generator.findOriginSeed(44L..44L)

        assertThat(origin).isEqualTo(mapOf(44L to 4))
    }

    @Test
    fun `finds origin seed for double off seed`() {
        val generator = PasswordGenerator("abcde", 60, 8)

        val origin = generator.findOriginSeed(9L..10L)

        assertThat(origin).isEqualTo(
            mapOf(
                10L to 2,
                9L to 3,
            )
        )
    }

    @Test
    fun `finds origin seed for segment across group`() {
        val generator = PasswordGenerator("abcde", 60, 8)

        val origin = generator.findOriginSeed(3L..6L)

        assertThat(origin).isEqualTo(
            mapOf(
                6L to 2,
                5L to 0,
                4L to 4,
                3L to 3,
            )
        )
    }

    @Test
    fun `finds origin seed for segment across group deeper`() {
        val generator = PasswordGenerator("abcde", 60, 8)

        val origin = generator.findOriginSeed(9L..12L)

        assertThat(origin).isEqualTo(
            mapOf(
                12L to 0,
                11L to 2,
                10L to 2,
                9L to 3,
            )
        )
    }
}