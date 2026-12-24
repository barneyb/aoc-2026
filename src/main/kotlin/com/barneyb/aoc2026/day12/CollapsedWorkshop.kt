package com.barneyb.aoc2026.day12

import com.barneyb.aoc2026.daFuq

fun collapseWorkshop(
    schematic: UnfathomableWorkshop.Schematic,
    count: Int,
): UndiGraph<Pt, Long> {
    // there's always room T
    val startRoom = schematic['T']!!
    var dim = startRoom.width.toLong()

    // fail fast on any size variation (they're already known square)
    schematic.values.forEach {
        if (it.width.toLong() != dim) daFuq("Room '${it.name} is ${it.width} wide?! '$START_ROOM' is $dim.")
    }

    // turn each room's mundane's into a graph
    //   edge weights are step counts (Long)
    //   node labels are positions (Pt)
    var prev = schematic.remap(::mundaneGraph)
    // contract each graph by removing internal (non-border) nodes
    // set prev = the map of these graphs
    prev = prev.remap { raw -> reduceToBorderGraph(dim, raw) }

    // repeat count times:
    repeat(count) {
        // turn each room's recursive into a graph using prev's subgraphs
        //   nodes connect w/ a weight=1 edge if they are neighbors
        //   edge weights are step counts (Long)
        //   node labels are positions (Pt)
        prev = prev.remap { n, _ ->
            val room = schematic[n] ?: daFuq("Unknown room '$n'?!")
            collapse(room, dim, prev)
        }
        // contract each graph by removing internal (non-border) nodes
        dim *= startRoom.width.toLong()
        prev = prev.remap { raw -> reduceToBorderGraph(dim, raw) }
        // set prev = the map of these graphs
    }

    // collapse into T one last time (the "initial" deployment)
    return collapse(schematic[START_ROOM]!!, dim, prev)
}

fun reduceToBorderGraph(
    dim: Long,
    raw: Graph<Pt, Long>,
): UndiGraph<Pt, Long> {
    val borderTiles = mutableListOf<Pt>()
    raw.nodes().forEach {
        if (it.row == 0L
            || it.col == 0L
            || it.row == dim - 1L
            || it.col == dim - 1L
        ) borderTiles += it
    }
    val g = UndiGraph<Pt, Long>()
    for ((i, u) in borderTiles.withIndex()) {
        val paths = ShortestPaths(raw, u, 0, Long::plus)
        for (v in borderTiles.subList(i + 1, borderTiles.size)) {
            if (v in paths) {
                g.addEdge(u, v, paths[v])
            }
        }
    }
    return g
}

fun collapse(
    room: Room,
    dim: Long,
    prev: Map<Char, UndiGraph<Pt, Long>>,
): UndiGraph<Pt, Long> {
    val g = UndiGraph<Pt, Long>()
    val grid = room.recursive
    val width = room.width
    for (row in 0..<room.height) {
        for (col in 0..<width) {
            val i = row * width + col
            val nested = prev[grid[i]] ?: daFuq("No previous '${grid[i]}'?! Only ${prev.keys}")
            val offset = Pt(row * dim, col * dim)
            for (u in nested.nodes()) {
                val trans = u + offset
                for ((v, d) in nested.adjacent(u))
                    g.addEdge(trans, v + offset, d)
                if (u.col == 0L && col > 0)
                    g.addEdge(trans.west(),
                              trans,
                              1)
                if (u.row == 0L && row > 0)
                    g.addEdge(trans.north(),
                              trans,
                              1)
            }
        }
    }
    return g
}

private fun mundaneGraph(room: Room): UndiGraph<Pt, Long> {
    val g = UndiGraph<Pt, Long>()
    val grid = room.mundane
    val w = room.width
    for (r in 1..<room.height) {
        for (c in 1..<w) {
            val i = r * w + c
            if (grid[i] != '.') continue
            val u = Pt(r, c)
            if (grid[i - 1] == '.') g.addEdge(u, Pt(r, c - 1), 1)
            if (grid[i - w] == '.') g.addEdge(u, Pt(r - 1, c), 1)
        }
    }
    return g
}

class ShortestPaths<N, W>(
    graph: Graph<N, W>,
    start: N,
    zero: W,
    plus: (W, W) -> W,
) {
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
            graph.adjacent(u).forEach { (v, w) ->
                if (v !in dists)
                    queue += State(v, plus(d, w))
            }
        }
        distances = dists
    }

    operator fun get(end: N) = distances[end] ?: daFuq("$end is not reachable")

    operator fun contains(end: N) = end in distances
}

interface Graph<N, W> {
    fun nodes(): Iterable<N>
    fun adjacent(u: N): Map<N, W>
    operator fun contains(u: N): Boolean
    fun edge(u: N, v: N): W = adjacent(u)[v] ?: daFuq("No edge exists from $u to $v")
    val nodeCount get() = nodes().count()
}

interface MutableGraph<N, W> : Graph<N, W> {
    fun addNode(u: N)
    fun addEdge(u: N, v: N, weight: W)
}

data class UndiGraph<N, W>(private val digraph: DiGraph<N, W>) : MutableGraph<N, W> {
    constructor() : this(DiGraph())

    override fun addNode(u: N) = digraph.addNode(u)

    override fun addEdge(u: N, v: N, weight: W) {
        digraph.addEdge(u, v, weight)
        digraph.addEdge(v, u, weight)
    }

    override fun nodes() = digraph.nodes()

    override fun adjacent(u: N) = digraph.adjacent(u)

    override fun contains(u: N) = u in digraph
}

data class DiGraph<N, W>(private val edges: MutableMap<N, MutableMap<N, W>>) : MutableGraph<N, W> {
    constructor() : this(mutableMapOf())

    override fun addNode(u: N) {
        getNode(u)
    }

    override fun addEdge(u: N, v: N, weight: W) {
        getNode(u)[v] = weight
    }

    private fun getNode(u: N) = edges.computeIfAbsent(u) { mutableMapOf() }

    override fun nodes() = edges.keys

    override fun adjacent(u: N) = edges[u] ?: daFuq("No node $u is known?!")

    override fun contains(u: N) = u in edges
}

fun <K, V, N> Map<K, V>.remap(work: (K, V) -> N): Map<K, N> {
    val result = mutableMapOf<K, N>()
    forEach { (k, v) -> result[k] = work(k, v) }
    return result
}

fun <K, V, N> Map<K, V>.remap(work: (V) -> N) = remap { _, v -> work(v) }
