package com.ngr.aoc.common

fun <T> List<T>.generateAllPairs() =
    flatMapIndexed { i, a ->
        drop(i + 1).map { a to it }
    }

fun <T> List<T>.sortByCountDesc(): List<Map.Entry<T, Int>> =
    groupingBy { it }.eachCount()
        .entries.sortedByDescending { it.value }