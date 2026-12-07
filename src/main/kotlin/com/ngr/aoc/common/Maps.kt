package com.ngr.aoc.common

fun Map<String, Double>.mergeWith(other: Map<String, Double>, mergeFunction: (a: Double?, b: Double?) -> Double) =
    (keys + other.keys).associateWith { mergeFunction(this[it], other[it]) }