package com.barneyb.aoc2026

import org.junit.jupiter.api.DynamicTest.dynamicTest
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

    fun asDynamicTests() = examples.map { example ->
        dynamicTest("Example ${example.num}") {
            val ans = solver.solveString(example.input)
            if (example.a != null) {
                if (ans.first == Unit) {
                    System.err.println("Example ${example.num} part A was not answered.")
                } else {
                    assertEquals(example.a,
                                 ans.first.toString(),
                                 "Example ${example.num} part A is wrong.")
                }
            }
            if (example.b != null) {
                if (ans.second == Unit) {
                    System.err.println("Example ${example.num} part B was not answered.")
                } else {
                    assertEquals(example.b,
                                 ans.second.toString(),
                                 "Example ${example.num} part B is wrong.")
                }
            }
        }
    }
}
