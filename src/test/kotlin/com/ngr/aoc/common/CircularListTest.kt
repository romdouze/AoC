package com.ngr.aoc.common

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class CircularListTest {
    @Nested
    inner class IndexOfNext {
        @Test
        fun `Finds simple index of next`() {
            val list = CircularList("abcd".toList())

            val indexOfD = list.indexOfNext(2, 'd')

            assertThat(indexOfD).isEqualTo(3)
        }

        @Test
        fun `Finds index of next with larger from`() {
            val list = CircularList("abcd".toList())

            val indexOfD = list.indexOfNext(5, 'd')

            assertThat(indexOfD).isEqualTo(7)
        }

        @Test
        fun `Finds index of next with large from`() {
            val list = CircularList("abcd".toList())

            val indexOfD = list.indexOfNext(1026, 'd')

            assertThat(indexOfD).isEqualTo(1027)
        }

        @Test
        fun `Finds index of next circularized`() {
            val list = CircularList("abcd".toList())

            val indexOfD = list.indexOfNext(2, 'b')

            assertThat(indexOfD).isEqualTo(5)
        }

        @Test
        fun `Finds index of next with larger from circularized`() {
            val list = CircularList("abcd".toList())

            val indexOfD = list.indexOfNext(5, 'b')

            assertThat(indexOfD).isEqualTo(9)
        }

        @Test
        fun `Finds index of next with large from circularized`() {
            val list = CircularList("abcd".toList())

            val indexOfD = list.indexOfNext(1026, 'b')

            assertThat(indexOfD).isEqualTo(1029)
        }
    }
}