package com.ngr.aoc.y2026.day11

import com.ngr.aoc.common.aggregate

data class LogisticsSoftware(
    val instructions: List<Instruction>,
) {
    fun compute(item: Long) =
        instructions.fold(item) { acc, instruction ->
            instruction.compute(acc)
        }

    fun reverseComputeRanges(item: Long) =
        instructions.reversed().fold(listOf(item..item)) { values, instruction ->
            values.flatMap { instruction.reverseComputeRange(it) }
                .aggregate(mergeNeighbours = true)
        }
}

data class Instruction(
    val operation: Operation,
    val condition: Condition? = null,
) {
    companion object {
        private val ADDER_PATTERN = """acc = acc \+ (?<x>-?\d+)""".toRegex()
        private val SUBBER_PATTERN = """acc = (?<x>-?\d+) - acc""".toRegex()

        private val GT_PATTERN = """acc > (?<x>-?\d+)""".toRegex()
        private val LT_PATTERN = """acc < (?<x>-?\d+)""".toRegex()

        fun fromString(s: String): Instruction {
            val split = s.split(" if ")

            val operation = ADDER_PATTERN.matchEntire(split[0])?.let {
                Adder(it.groups["x"]!!.value.toLong())
            } ?: SUBBER_PATTERN.matchEntire(split[0])?.let {
                Subber(it.groups["x"]!!.value.toLong())
            }!!

            val condition = split.takeIf { it.size > 1 }
                ?.let {
                    GT_PATTERN.matchEntire(it[1])?.let {
                        GreaterThan(it.groups["x"]!!.value.toLong())
                    } ?: LT_PATTERN.matchEntire(it[1])?.let {
                        LessThan(it.groups["x"]!!.value.toLong())
                    }
                }

            return Instruction(
                operation, condition
            )
        }
    }

    fun compute(value: Long) =
        if (condition?.check(value) != false) {
            operation.compute(value)
        } else value

    fun reverseComputeRange(range: LongRange): Set<LongRange> =
        operation.reverseComputeRange(range).let {
            if (condition == null) {
                setOf(it)
            } else {
                val rangeMatches = condition.checkRange(range)
                val originMatches = condition.checkRange(it)

                setOfNotNull(rangeMatches.second.takeIf { !it.isEmpty() }, originMatches.first.takeIf { !it.isEmpty() })
            }
        }
}

interface Operation {
    val compute: (acc: Long) -> Long
    val reverseComputeRange: (range: LongRange) -> LongRange
}

data class Adder(val x: Long) : Operation {
    override val compute = { acc: Long -> acc + x }
    override val reverseComputeRange =
        { range: LongRange -> range.first - x..range.last - x }
}

data class Subber(val x: Long) : Operation {
    override val compute = { acc: Long -> x - acc }
    override val reverseComputeRange =
        { range: LongRange -> x - range.last..x - range.first }
}

interface Condition {
    val x: Long
    val check: (acc: Long) -> Boolean
    val checkRange: (range: LongRange) -> Pair<LongRange, LongRange>
}

data class GreaterThan(override val x: Long) : Condition {
    override val check = { acc: Long -> acc > x }
    override val checkRange = { range: LongRange -> range.partition(x, check) }
}

data class LessThan(override val x: Long) : Condition {
    override val check = { acc: Long -> acc < x }
    override val checkRange = { range: LongRange -> range.partition(x, check) }
}

fun LongRange.partition(x: Long, predicate: (Long) -> Boolean): Pair<LongRange, LongRange> {
    val firstMatch = predicate(first)
    val lastMatch = predicate(last)

    return when {
        firstMatch && lastMatch -> this to LongRange.EMPTY
        !firstMatch && !lastMatch -> LongRange.EMPTY to this
        firstMatch -> first until x to x..last
        else -> x + 1..last to first..x
    }
}