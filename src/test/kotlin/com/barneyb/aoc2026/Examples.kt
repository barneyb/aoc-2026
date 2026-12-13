package com.barneyb.aoc2026

import kotlin.test.assertEquals

class Examples(
    private val solver: Solver<Any, Any>,
    private val examples: List<Example>,
) : List<Example> by examples {
    companion object {
        private val cache = mutableMapOf<Int, Examples>()

        fun of(solver: Solver<Any, Any>) =
            cache.computeIfAbsent(solver.year * 100 + solver.day) {
                Examples(solver, loadAocdExamples(it / 100, it % 100))
            }
    }

    fun asTest() {
        examples.forEachIndexed { i, example ->
            val ans = solver.solveString(example.input)
            if (example.a != null) {
                if (ans.first == Unit) {
                    System.err.println("Example ${i + 1} part A was not answered.")
                } else {
                    assertEquals(example.a,
                                 ans.first.toString(),
                                 "Example ${i + 1} part A is wrong.")
                }
            }
            if (example.b != null) {
                if (ans.second == Unit) {
                    System.err.println("Example ${i + 1} part B was not answered.")
                } else {
                    assertEquals(example.b,
                                 ans.second.toString(),
                                 "Example ${i + 1} part B is wrong.")
                }
            }
        }
    }
}
