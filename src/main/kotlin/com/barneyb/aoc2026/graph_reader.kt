package com.barneyb.aoc2026

/**
 * I define an interface for reading [Graph]s from "something". Implementations
 * should have a `read` method accepting "something" as parameter, and returns
 * a `Graph<N,W>`.
 */
interface GraphReader<N, W> {
    fun node(row: Int, col: Int, ch: Char): N?
    fun weight(u: N, v: N): W
}

/**
 * I can read "grid strings" into [UndiGraph]s. A grid string is a single line
 * of text, and needs a width to interpret two-dimensionally. Each character of
 * the grid represents a potential node; [node] determines whether it is or not.
 * [weight] determines the weight of an edge.
 */
abstract class GridStringReader<N, W> : GraphReader<N, W> {
    fun read(
        grid: String,
        width: Int,
    ): UndiGraph<N, W> {
        val g = UndiGraph<N, W>()
        for ((i, ch) in grid.withIndex()) {
            val r = i / width
            val c = i % width
            val u = node(r, c, ch) ?: continue
            if (c > 0) node(r, c - 1, grid[i - 1]).let { v ->
                if (v != null) g.addEdge(u, v, weight(u, v))
            }
            if (r > 0) node(r - 1, c, grid[i - width]).let { v ->
                if (v != null) g.addEdge(u, v, weight(u, v))
            }
        }
        return g
    }
}
