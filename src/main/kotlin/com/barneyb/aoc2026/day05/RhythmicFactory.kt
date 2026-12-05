package com.barneyb.aoc2026.day05

import com.barneyb.aoc2026.Solver
import com.barneyb.aoc2026.cmd.Context

class RhythmicFactory : Solver<Any, Any>() {

    interface Button {
        fun press(display: Int): Int
    }

    interface FromZero

    data class Num(val a: Int) : Button, FromZero {
        override fun press(display: Int) = display * 10 + a
    }

    data class Mult(val a: Int) : Button {
        override fun press(display: Int) = display * a
    }

    data class Div(val a: Int) : Button {
        override fun press(display: Int) = display / a
    }

    data class Swap(val a: Int, val b: Int) : Button, FromZero {
        override fun press(display: Int): Int = display.toString()
            .replace(a.toString(), b.toString())
            .toInt()
    }

    object Oct : Button {
        override fun press(display: Int) = display.toString(8).toInt()
    }

    object Bksp : Button {
        override fun press(display: Int) = display / 10
    }

    typealias Model = List<Button>

    override fun solveInternal(ctx: Context) = ctx
        .parse { parse(it.readLine()) }
        .solveA(::solveA)
        .solveB(::solveB)

    fun parse(input: String): List<Button> {
        val result = mutableListOf<Button>()
        for (btn in input.split("[", "]")) {
            if (btn.isBlank()) continue
            result += when (btn[0]) {
                '*'  -> Mult(btn.substring(1).toInt())
                '/'  -> Div(btn.substring(1).toInt())
                'o'  -> Oct
                'b'  -> Bksp
                else -> {
                    val i = btn.indexOf('>')
                    if (i < 0) Num(btn.toInt())
                    else Swap(btn.substring(0, i - 1).toInt(),
                              btn.substring(i + 1).toInt())
                }
            }
        }
        return result
    }

    fun solveA(model: Model): Int {
        val values = mutableSetOf(0)
        for (btn in model) {
            if (btn is FromZero) {
                val a = btn.press(0)
                values += a
                for (btn in model) {
                    val b = btn.press(a)
                    values += b
                    for (btn in model) {
                        values += btn.press(b)
                    }
                }
            }
        }
        return values.sum()
    }

    fun solveB(model: Model): Int {
        val values = mutableSetOf<Int>()
        val queue = ArrayDeque<Int>()
        queue.add(0)
        while (queue.isNotEmpty()) {
            val curr = queue.removeFirst()
            if (!values.add(curr)) continue
            for (btn in model) {
                val next = btn.press(curr)
                if (next <= 9999 && next !in values)
                    queue += next
            }
        }
        return values.sum()
    }
}

fun main() {
    RhythmicFactory().solveAocd()
}
