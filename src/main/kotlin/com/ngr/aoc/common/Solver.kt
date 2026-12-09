package com.ngr.aoc.common

import kotlin.math.abs

class Solver<V : Solver.Value<V>> {
    private val pivots = mutableMapOf<String, Row<V>>()

    fun addRow(row: Row<V>) {
        val substituted = row.vars.entries.fold(row) { acc, entry ->
            if (pivots.containsKey(entry.key))
                acc - pivots[entry.key]!! * acc.vars[entry.key]!!
            else acc
        }

        if (substituted.vars.isEmpty()) return // row did not provide any new information

        substituted.vars.maxBy { abs(it.value) }.let { (p, _) ->
            val reduced = substituted / substituted.vars[p]!!
            pivots.replaceAll { _, v ->
                if (v.vars.containsKey(p)) {
                    v - reduced * v.vars[p]!!
                } else v
            }

            pivots[p] = reduced
        }
    }

    fun solvefor(unknown: String) =
        pivots[unknown]?.takeIf {
            it.vars.keys == setOf(unknown)
        }?.constant

    data class Row<V : Value<V>>(
        val constant: V,
        val vars: Map<String, Double>,
    ) {
        private fun reduced() =
            Row(constant, vars.filterNot { (_, v) -> v.isZero() })

        operator fun minus(other: Row<V>) =
            Row(
                constant - other.constant,
                vars.mergeWith(other.vars) { a, b -> (a ?: 0.0) - (b ?: 0.0) }
            ).reduced()

        operator fun times(scalar: Double) =
            Row(constant * scalar, vars.mapValues { it.value * scalar }).reduced()

        operator fun div(scalar: Double) =
            Row(constant / scalar, vars.mapValues { it.value / scalar }).reduced()
    }

    interface Value<V : Value<V>> {
        operator fun plus(other: V): V
        operator fun minus(other: V): V
        operator fun times(scalar: Double): V
        operator fun div(scalar: Double): V
    }
}