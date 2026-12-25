package com.barneyb.aoc2026.day12

import com.barneyb.aoc2026.GridStringReader
import com.barneyb.aoc2026.ShortestPathWeightsLong
import com.barneyb.aoc2026.UndiGraph
import com.barneyb.aoc2026.daFuq

private val reader = object : GridStringReader<Pt, Long>() {
    override fun node(row: Int, col: Int, ch: Char) =
        if (ch != '.') null
        else Pt(row, col)

    override fun weight(u: Pt, v: Pt) = 1L
}

fun collapseWorkshop(
    schematic: UnfathomableWorkshop.Schematic,
    count: Int,
): UndiGraph<Pt, Long> {
    // there's always room T
    val startRoom = schematic[START_ROOM]!!
    var dim = startRoom.width.toLong()

    // fail fast on any size variation (they're already known square)
    schematic.values.forEach {
        if (it.width.toLong() != dim) daFuq("Room '${it.name} is ${it.width} wide?! '$START_ROOM' is $dim.")
    }

    // turn each room's mundane's into a graph
    //   edge weights are step counts (Long)
    //   node labels are positions (Pt)
    var prev = schematic.remap { reader.read(it.mundane, it.width) }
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
    raw: UndiGraph<Pt, Long>,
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
        val paths = ShortestPathWeightsLong(raw, u)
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
                for (v in nested.adjacent(u))
                    g.addEdge(trans, v + offset,
                              nested.weight(u, v))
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

fun <K, V, N> Map<K, V>.remap(work: (K, V) -> N): Map<K, N> {
    val result = mutableMapOf<K, N>()
    forEach { (k, v) -> result[k] = work(k, v) }
    return result
}

fun <K, V, N> Map<K, V>.remap(work: (V) -> N) = remap { _, v -> work(v) }
