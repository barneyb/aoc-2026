package com.barneyb.aoc2026

import kotlin.test.assertEquals
import kotlin.test.fail

class Examples(
    private val solver: Solver<Any, Any>,
    private val examples: List<Example>,
) : List<Example> by examples {
    companion object {

        fun of(solver: Solver<Any, Any>) =
            Examples(solver, loadAocdExamples(solver.year, solver.day))
    }

    fun asTest() {
        examples.forEachIndexed { i, example ->
            val ans = solver.solveString(example.input)
            if (example.a != null) {
                if (ans.first == Unit) {
                    fail("Example ${i + 1} part A was not answered.")
                }
                assertEquals(example.a,
                             ans.first.toString(),
                             "Example ${i + 1} part A is wrong.")
            }
            if (example.b != null) {
                if (ans.second == Unit) {
                    fail("Example ${i + 1} part B was not answered.")
                }
                assertEquals(example.b,
                             ans.second.toString(),
                             "Example ${i + 1} part B is wrong.")
            }
        }
    }
}
