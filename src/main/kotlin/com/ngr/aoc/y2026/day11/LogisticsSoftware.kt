package com.ngr.aoc.y2026.day11

data class LogisticsSoftware(
    val instructions: List<Instruction>,
) {
    fun compute(item: Long) =
        instructions.fold(item) { acc, instruction ->
            instruction.compute(acc)
        }

    fun reverseCompute(item: Long) =
        instructions.reversed().fold(setOf(item)) { values, instruction ->
            values.flatMap { instruction.reverseCompute(it) }.toSet()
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

    fun reverseCompute(value: Long) =
        operation.reverseCompute(value).let {
            if (condition?.check(value) == false) {
                if (condition.check(it)) {
                    setOf(value, it)
                } else {
                    setOf(value)
                }
            } else {
                setOf(it)
            }
        }
}

interface Operation {
    val compute: (acc: Long) -> Long
    val reverseCompute: (acc: Long) -> Long
}

data class Adder(val x: Long) : Operation {
    override val compute = { acc: Long -> acc + x }
    override val reverseCompute = { acc: Long -> acc - x }
}

data class Subber(val x: Long) : Operation {
    override val compute = { acc: Long -> x - acc }
    override val reverseCompute = { acc: Long -> x - acc }
}

interface Condition {
    val check: (acc: Long) -> Boolean
}

data class GreaterThan(val x: Long) : Condition {
    override val check = { acc: Long -> acc > x }
}

data class LessThan(val x: Long) : Condition {
    override val check = { acc: Long -> acc < x }
}