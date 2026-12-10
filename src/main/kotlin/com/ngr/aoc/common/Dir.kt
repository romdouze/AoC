package com.ngr.aoc.common

enum class Dir(
    val dx: Int,
    val dy: Int,
) {
    D(0, 1),
    U(0, -1),
    R(1, 0),
    L(-1, 0);

    fun opposite() =
        when (this) {
            D -> U
            U -> D
            R -> L
            L -> R
        }
}