package com.ngr.aoc.y2026.day5

interface MicrowaveButton {
    abstract fun compute(value: Int): Int

    companion object {
        private val APPEND_PATTERN = """\[(?<d>\d+)]""".toRegex()
        private val MULT_PATTERN = """\[\*(?<d>\d+)]""".toRegex()
        private val DIV_PATTERN = """\[/(?<d>\d+)]""".toRegex()
        private val SWAP_PATTERN = """\[(?<a>\d+)->(?<b>\d+)]""".toRegex()
        private val OCT_PATTERN = """\[oct]""".toRegex()
        private val BKSP_PATTERN = """\[bksp]""".toRegex()

        fun fromString(input: String): MicrowaveButton =
            APPEND_PATTERN.matchEntire(input)?.let {
                Append(it.groups["d"]!!.value.toInt())
            } ?: MULT_PATTERN.matchEntire(input)?.let {
                Mult(it.groups["d"]!!.value.toInt())
            } ?: DIV_PATTERN.matchEntire(input)?.let {
                Div(it.groups["d"]!!.value.toInt())
            } ?: SWAP_PATTERN.matchEntire(input)?.let {
                Swap(it.groups["a"]!!.value.toInt(), it.groups["b"]!!.value.toInt())
            } ?: OCT_PATTERN.matchEntire(input)?.let {
                Oct
            } ?: BKSP_PATTERN.matchEntire(input)?.let {
                Bksp
            } ?: throw IllegalArgumentException("Invalid input")
    }
}

data class Append(val digit: Int) : MicrowaveButton {
    override fun compute(value: Int) =
        "$value$digit".toInt()
}

data class Mult(val mult: Int) : MicrowaveButton {
    override fun compute(value: Int) =
        value * mult
}

data class Div(val div: Int) : MicrowaveButton {
    override fun compute(value: Int) =
        value / div
}

data class Swap(val from: Int, val to: Int) : MicrowaveButton {
    override fun compute(value: Int) =
        value.toString().replace(from.toString(), to.toString()).toInt()
}

object Oct : MicrowaveButton {
    override fun compute(value: Int) =
        value.toString(8).toInt()
}

object Bksp : MicrowaveButton {
    override fun compute(value: Int) =
        if (value < 10) 0 else "$value".dropLast(1).toInt()
}