package com.barneyb.aoc2026.day06

import com.barneyb.aoc2026.Solver
import com.barneyb.aoc2026.cmd.Context
import com.barneyb.aoc2026.daFuq
import java.io.BufferedReader

class ObscuredAirfield : Solver<Any, Any>() {

    data class Pt(val x: Int, val y: Int) {
        companion object {
            val ORIGIN = Pt(0, 0)
        }

        fun move(dx: Int, dy: Int) = Pt(x + dx, y + dy)
        fun rotate() = Pt(y, -x)
        fun mirror() = Pt(y, x)
        operator fun minus(p: Pt) = Pt(x - p.x, y - p.y)

        fun alongEdge() = if (x == 0 && y != 0) Pt(x, y + 1)
        else if (x != 0 && y == 0) Pt(x + 1, y)
        else daFuq("$this isn't on the edge")
    }

    fun List<Pt>.move(dx: Int, dy: Int) = map { it.move(dx, dy) }
    fun List<Pt>.moveTo(p: Pt): List<Pt> {
        val d = p - first()
        return move(d.x, d.y)
    }

    typealias Graph = Map<Int, Set<Int>>

    override fun solveInternal(ctx: Context) = ctx
        .parse(::parse)
        .solveA(::solveA)
        .solveB {
            val p = solveB(it,
                           Pt(47, 30),
                           Pt(29, 59),
                           Pt(56, 35),
                           2026)
            "${p.x},${p.y}"
        }

    fun parse(reader: BufferedReader): Graph {
        val graph = mutableMapOf<Int, MutableSet<Int>>()
        reader.lineSequence()
            .forEach { line -> // 1-4,6
                val ns = line.split("-", ",")
                    .map { it.toInt() }
                val n = ns[0]
                val adj = ns.subList(1, ns.size)
                adj.forEach {
                    graph.computeIfAbsent(it) { mutableSetOf() }.add(n)
                    graph.computeIfAbsent(n) { mutableSetOf() }.add(it)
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
        val corner = findAnyCorner(graph)
        val diag = findDiagonal(graph, corner)
        val another = findDiagonal(graph, diag.find { graph[it]!!.size == 2 }!!)
        return diag.intersect(another).single()
    }

    private fun findAnyCorner(graph: Graph): Int = graph.entries
        .find { it.value.size == 2 }!!
        .key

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

    fun buildCoordinates(graph: Graph): Map<Int, Pt> {
        // Pick an arbitrary corner, and assign it 0,0. It's two neighbors
        // are 0,1 and 1,0. Walk the graph. Each node with a single neighbor
        // with known coords is an edge, so moves in the same direction one
        // step.
        val corner = findAnyCorner(graph)
        val visited = mutableMapOf(corner to Pt.ORIGIN)
        val queue = ArrayDeque(graph[corner]!!)
        queue.removeFirst().let {
            visited[it] = Pt(1, 0)
            queue.addAll(graph[it]!!)
        }
        queue.removeFirst().let {
            visited[it] = Pt(0, 1)
            queue.addAll(graph[it]!!)
        }
        while (queue.isNotEmpty()) {
            val curr = queue.removeFirst()
            if (curr in visited) continue
            val ns = graph[curr]!!.mapNotNull { visited[it] }
            queue.addAll(graph[curr]!!.filter { it !in visited })
            if (ns.size == 1) {
                visited[curr] = ns.single().alongEdge()
            } else {
                val (a, b) = ns
                visited[curr] = if (a.x > b.x) {
                    a.move(0, 1)
                } else {
                    a.move(1, 0)
                }
            }
        }
        return visited
    }

    fun solveB(
        graph: Graph,
        one: Pt,
        two: Pt,
        three: Pt,
        query: Int,
    ): Pt {
        val coords = buildCoordinates(graph)
        var image = listOf(coords[1]!!, coords[2]!!, coords[3]!!, coords[query]!!)

        fun isOriented(): Boolean {
            print(if (one == image[0]) 'T' else 'F')
            print(if (two == image[1]) 'T' else 'F')
            print(if (three == image[2]) 'T' else 'F')
            println(" $image -> ${one - image[0]},  ${two - image[1]},  ${three - image[2]}")
            return one == image[0] && two == image[1] && three == image[2]
        }
        image = image.moveTo(one)
        if (isOriented()) return image.last()
        repeat(3) {
            image = image.map { it.rotate() }.moveTo(one)
            if (isOriented()) return image.last()
        }
        image = image.map { it.mirror() }.moveTo(one)
        if (isOriented()) return image.last()
        repeat(3) {
            image = image.map { it.rotate() }.moveTo(one)
            if (isOriented()) return image.last()
        }
        daFuq("nothing matched?")
    }
}

fun main() {
    ObscuredAirfield().solveAocd()
}
