package com.barneyb.aoc2026

import java.util.PriorityQueue
import kotlin.collections.ArrayDeque
import kotlin.collections.Map
import kotlin.collections.contains
import kotlin.collections.forEach
import kotlin.collections.isNotEmpty
import kotlin.collections.mutableMapOf
import kotlin.collections.plusAssign
import kotlin.collections.set

/**
 * I implement single-source shortest paths, via breadth-first search, providing
 * access to the total weight to reach each node.
 */
abstract class ShortestPathWeights<N, W>(
    graph: Graph<N, W>,
    start: N,
) {
    abstract val zero: W
    abstract fun sum(a: W, b: W): W

    private val distances: Map<N, W>
    val reachable get() = distances.keys

    init {
        data class State(val n: N, val dist: W)

        val dists = mutableMapOf<N, W>()
        val queue = ArrayDeque<State>()
        queue += State(start, zero)
        while (queue.isNotEmpty()) {
            val (u, d) = queue.removeFirst()
            if (u in dists) continue
            dists[u] = d
            graph.adjacent(u).forEach { v ->
                if (v !in dists)
                    queue += State(v, sum(d, graph.weight(u, v)))
            }
        }
        distances = dists
    }

    operator fun get(end: N) = distances[end] ?: daFuq("$end is not reachable")

    operator fun contains(end: N) = end in distances
}

class ShortestPathWeightsInt<N>(graph: Graph<N, Int>, start: N) : ShortestPathWeights<N, Int>(graph, start) {
    override val zero = 0
    override fun sum(a: Int, b: Int) = a + b
}

class ShortestPathWeightsLong<N>(graph: Graph<N, Long>, start: N) : ShortestPathWeights<N, Long>(graph, start) {
    override val zero = 0L
    override fun sum(a: Long, b: Long) = a + b
}

/**
 * I implement the A* algorithm to find the weight of the shortest path between
 * two nodes in the graph, using the provided heuristic to estimate distance
 * remaining.
 */
abstract class AStarWeight<N, W>(
    graph: Graph<N, W>,
    start: N,
    goal: N,
) {
    abstract val zero: W
    abstract fun sum(a: W, b: W): W
    abstract fun compare(a: W, b: W): Int
    abstract fun heuristic(u: N): W

    val distance: W by lazy {
        data class State(val at: N, val fScore: W) : Comparable<State> {
            override fun compareTo(other: State) = compare(fScore, other.fScore)
        }

        val openSet = PriorityQueue<State>()
        val score = heuristic(start)
        openSet += State(start, score)
        // min cost from start to a given node
        val gScores = mutableMapOf(start to zero)

        while (openSet.isNotEmpty()) {
            val (u, _) = openSet.remove()
            if (u == goal) return@lazy gScores[goal]!!

            graph.adjacent(u).forEach { v ->
                val tentative = sum(gScores[u] ?: daFuq("Past $u w/ no g-score?!"),
                                    graph.weight(u, v))
                if (gScores[v].let { it == null || compare(tentative, it) < 0 }) {
                    gScores[v] = tentative
                    val fScore = sum(tentative,
                                     heuristic(v))
                    openSet += State(v, fScore)
                }
            }
        }

        daFuq("Couldn't reach $goal?!")
    }
}

abstract class AStarWeightInt<N>(
    graph: Graph<N, Int>,
    start: N,
    goal: N,
) : AStarWeight<N, Int>(graph, start, goal) {
    override val zero = 0
    override fun sum(a: Int, b: Int) = a + b
    override fun compare(a: Int, b: Int) = a - b
}

@Suppress("unused")
abstract class AStarWeightLong<N>(
    graph: Graph<N, Long>,
    start: N,
    goal: N,
) : AStarWeight<N, Long>(graph, start, goal) {
    override val zero = 0L
    override fun sum(a: Long, b: Long) = a + b
    override fun compare(a: Long, b: Long) = a.compareTo(b)
}
