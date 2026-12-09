package com.ngr.aoc.y2026.day8

import com.ngr.aoc.y2025.day5.size
import kotlin.math.ceil
import kotlin.math.sqrt

data class PasswordGenerator(
    val seed: String,
    val start: Int,
    val length: Int,
    val offset: Long = 0,
) {

    fun generate(): String {
        val targetIndices = start + offset until start + offset + length
        val originSeed = findOriginSeed(targetIndices)

        return originSeed.entries.sortedBy { it.key }.joinToString("") { seed[it.value].toString() }
    }

    internal fun findOriginSeed(range: LongRange): Map<Long, Int> {
        /** n(n+1)/2 >= last - seed.length
         *  n(n+1) >= 2 last - 2 seed.length
         *  n² + n - (2 last - 2 seed.length) >= 0
         *  d = 1 - 4 . c
         *
         *  n >= (-1 + sqrt(d)) / 2
         */
        val steps = ceil((-1 + sqrt(1.0 + 4 * (2 * range.endExclusive - 2 * seed.length))) / 2).toInt()
        val extendedLength = seed.length + (steps.toLong() * (steps + 1)) / 2

        val fromOrigin = mutableMapOf<Long, Int>()

        var currentSubRange = LongRange(range.endExclusive, range.last)
        var currentStep = steps
        var currentExtendedLength = extendedLength
        range.reversed().forEach {

            if (seed.indices.contains(it)) {
                flushCurrentSubRange(currentStep, currentExtendedLength, currentSubRange, fromOrigin)

                fromOrigin[it] = it.toInt()
                currentSubRange = LongRange(it, it - 1)
            } else if (it < currentExtendedLength - currentStep) {
                flushCurrentSubRange(currentStep, currentExtendedLength, currentSubRange, fromOrigin)

                currentExtendedLength -= currentStep
                currentStep--

                currentSubRange = LongRange(it, it)
            }

            currentSubRange = it..currentSubRange.last
        }

        flushCurrentSubRange(currentStep, currentExtendedLength, currentSubRange, fromOrigin)

        return fromOrigin
    }

    private fun flushCurrentSubRange(
        steps: Int,
        currentExtendedLength: Long,
        currentSubRange: LongRange,
        fromOrigin: MutableMap<Long, Int>
    ) {
        if (!currentSubRange.isEmpty()) {
            val ignored = currentExtendedLength - currentSubRange.last - 1
            val originSubRange = steps + ignored - 1 until steps + ignored - 1 + currentSubRange.size
            val origin = findOriginSeed(originSubRange)
            fromOrigin.putAll(
                currentSubRange.zip(originSubRange.reversed()).associate { it.first to origin[it.second]!! })
        }
    }
}