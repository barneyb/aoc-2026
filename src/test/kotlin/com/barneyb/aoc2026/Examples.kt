package com.barneyb.aoc2026

import com.google.gson.GsonBuilder
import com.google.gson.Strictness
import org.junit.jupiter.api.DynamicTest.dynamicTest
import kotlin.test.assertEquals

class Examples(
    private val solver: Solver<Any, Any>,
    private val examples: List<Example>,
) : List<Example> by examples {
    companion object {
        private val cache = mutableMapOf<Int, Examples>()
        private val gson by lazy {
            GsonBuilder()
                // aocd supplies stringified Python dicts...
                .setStrictness(Strictness.LENIENT)
                .create()
        }

        fun of(solver: Solver<Any, Any>) =
            cache.computeIfAbsent(solver.year * 100 + solver.day) {
                Examples(solver, loadAocdExamples(it / 100, it % 100))
            }
    }

    fun asDynamicTests() = examples.map { example ->
        dynamicTest("Example ${example.num}") {
            if (example.extra != null) {
                if (solver !is NeedsExtra<*>) daFuq("Example has extra config, but $solver isn't NeedsExtra?!")
                // Let the typechecker capture T (it can't be reified).
                solver.provideExtraInfo(example.extra)
            }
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

    private fun <T : Any> NeedsExtra<T>.provideExtraInfo(extra: String) {
        info = gson.fromJson(extra, infoType)
    }
}
