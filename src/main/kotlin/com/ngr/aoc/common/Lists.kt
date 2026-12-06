package com.ngr.aoc.common

fun <T> List<T>.generateAllPairs() =
    flatMapIndexed { i, a ->
        drop(i + 1).map { a to it }
    }

fun <T> List<T>.sortByCountDesc(): List<Map.Entry<T, Int>> =
    groupingBy { it }.eachCount()
        .entries.sortedByDescending { it.value }

fun <T> List<T>.generateAllSubSequences(size: Int): List<List<T>> =
    emptyList<List<T>>() + (1..size).flatMap { n ->
        generateAllSequences(n)
    }

fun <T> List<T>.generateAllSequences(size: Int): List<List<T>> {
    val sequences = mutableListOf<List<T>>()
    val pn = IntArray(size)
    var i = 0
    while (i < size) {
        sequences.add(pn.map { x -> get(x) })
        i = 0
        while (i < size) {
            pn[i]++
            if (pn[i] < this.size) break
            pn[i++] = 0
        }
    }
    return sequences
}