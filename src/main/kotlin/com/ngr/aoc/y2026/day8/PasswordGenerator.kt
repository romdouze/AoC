package com.ngr.aoc.y2026.day8

import com.ngr.aoc.y2025.day5.size
import kotlin.math.ceil
import kotlin.math.sqrt

data class PasswordGenerator(
    val seed: String,
    val start: Int,
    val length: Int,
    val padding: Long = 0,
) {

    fun generate(): String {
        val targetIndices = start + padding until start + padding + length

        val indices = mutableMapOf<Long, Int>()
        indices.putAll(seed.indices.associateBy { it.toLong() })

        var step = 0L
        var range = seed.indices.last.toLong() + 1

        while (range < targetIndices.last) {
            val extensionIndices = range..range + step
            extensionIndices.reversed().forEachIndexed { i, index ->
                indices[index] = indices[i + step]!!
            }
            step++
            range += step
        }

        return targetIndices.joinToString("") { seed[indices[it]!!].toString() }
    }

    fun generateByReverse(): String {
        val targetIndices = start + padding until start + padding + length

        /** n(n+1)/2 >= last - seed.length
         *  n(n+1) >= 2 last - 2 seed.length
         *  n² + n - (2 last - 2 seed.length) >= 0
         *  d = 1 - 4 . c
         *
         *  n >= (-1 + sqrt(d)) / 2
         */

        val steps = ceil((-1 + sqrt(1.0 + 4 * (2 * targetIndices.last - 2 * seed.length))) / 2).toInt()
        val extendedLength = seed.length + (steps.toLong() * (steps + 1)) / 2

        findOriginSeed(targetIndices, steps, extendedLength)

        return ""
    }

    private fun findOriginSeed(range: LongRange, steps: Int, extendedLength: Long): String {
        val fromOrigin = mutableMapOf<Long, Char>()

        val ignored = extendedLength - range.last - 1
        var currentSubRange = LongRange(range.last, range.last)
        var currentStep = steps
        var currentExtendedLength = extendedLength
        range.reversed().forEachIndexed { i, it ->
            if (seed.indices.contains(it)) {
                fromOrigin[it] = seed[it.toInt()]
            } else {
                if (it < currentExtendedLength - currentStep) {
                    val originSubRange = steps + ignored until steps + ignored + currentSubRange.size

                    currentExtendedLength -= currentStep
                    currentStep--
                    val origin = findOriginSeed(originSubRange, currentStep, currentExtendedLength)
                    fromOrigin.putAll(currentSubRange.mapIndexed { i, l -> l to origin[i] })

                    currentSubRange = LongRange(it - 1, it - 1)
                } else {
                    currentSubRange = it..currentSubRange.last
                }
            }
        }


        return range.map { fromOrigin[it]!! }.joinToString("")
    }
}