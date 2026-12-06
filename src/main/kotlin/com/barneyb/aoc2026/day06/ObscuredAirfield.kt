package com.barneyb.aoc2026.day06

import com.barneyb.aoc2026.Solver
import com.barneyb.aoc2026.cmd.Context
import java.io.BufferedReader

class ObscuredAirfield : Solver<Any, Any>() {

    typealias Graph = Map<Int, Set<Int>>

    override fun solveInternal(ctx: Context) = ctx
        .parse(::parse)
        .solveA(::solveA)
//        .solveB(::solveB)

    fun parse(reader: BufferedReader): Graph {
        val graph = mutableMapOf<Int, MutableSet<Int>>()
        reader.lineSequence()
            .forEach { // 1-4,6
                val ns = it.split("-", ",")
                    .map { it.toInt() }
                val n = ns[0]
                val adj = ns.subList(1, ns.size)
                adj.forEach {
                    graph.computeIfAbsent(it, { mutableSetOf() }).add(n)
                    graph.computeIfAbsent(n, { mutableSetOf() }).add(it)
                }
            }
        return graph
    }

    fun solveA(graph: Graph): Int {
        // From a corner, find a generation with another corner.
        // That generation is a diagonal. Pick one of the corners
        // in that generation, and repeat for the second diagonal,
        // which will include the first corner. The two diagonals
        // intersect at the center.
        val corner = graph.entries
            .find { it.value.size == 2 }!!
            .key
        val diag = findDiagonal(graph, corner)
        val another = findDiagonal(graph, diag.find { graph[it]!!.size == 2 }!!)
        println("diag one: $diag")
        println("diag two: $another")
        return diag.intersect(another).single()
    }

    fun findDiagonal(graph: Graph, corner: Int): Set<Int> {
        val visited = mutableSetOf(corner)
        var gen = graph[corner]!!
        while (true) {
            visited.addAll(gen)
            val next = mutableSetOf<Int>()
            for (n in gen) {
                val adj = graph[n]!!
                if (adj.size == 2) return gen
                for (a in adj) {
                    if (!visited.add(a)) continue
                    next += a
                }
            }
            gen = next
        }
    }

//    fun solveB(g: Model) = model.size

}

fun main() {
    ObscuredAirfield().solveAocd()
}
