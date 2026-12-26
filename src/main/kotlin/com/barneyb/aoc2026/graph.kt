package com.barneyb.aoc2026

/**
 * I define a graph with labeled (`N`) nodes and weighted (`W`) edges. `N` must
 * be suitable for use as a [Map] key: correct .equals, reasonable .hashcode,
 * and - almost certainly - value semantics. `W` is basically unconstrained,
 * though algorithms may place additional constraints. [ShortestPathWeights],
 * for example, only makes sense if `W` supports addition. Weirdly, it _doesn't_
 * require `W` to be comparable.
 *
 * The [contains] operator and the [nodes] method (plus the default [nodeCount]
 * property) are all optional, to ease implementation of sparse/derived graphs.
 * Graphs with stored nodes should implement both functions.
 */
interface Graph<N, W> {
    /**
     * I return the number of nodes in the graph. ¡Optional operation!
     */
    val nodeCount get() = nodes().count()

    /**
     * I return whether the graph contains node `u`. ¡Optional operation!
     */
    operator fun contains(u: N): Boolean = throw UnsupportedOperationException()

    /**
     * I return an [Iterable] over the graph's nodes. ¡Optional operation!
     */
    fun nodes(): Iterable<N> = throw UnsupportedOperationException()

    /**
     * I return an [Iterable] over the nodes adjacent to `u`, raising an error
     * if `u` is not known.
     */
    fun adjacent(u: N): Iterable<N>

    /**
     * I return the number of edges leaving `u`.
     */
    fun outdegree(u: N): Int = adjacent(u).count()

    /**
     * I return the weight of the edge from `u` to `v`, raising an error if
     * either is not known, or there is no edge between them.
     */
    fun weight(u: N, v: N): W
}

/**
 * I extend [Graph] with the ability to add nodes and edges.
 */
interface MutableGraph<N, W> : Graph<N, W> {
    fun addNode(u: N)
    fun addEdge(u: N, v: N, weight: W)
    fun removeEdge(u: N, v: N)
}

/**
 * I implement a mutable, undirected graph as a directed graph with pairs of
 * directed same-weighted edges as the undirected edges.
 */
data class UndiGraph<N, W>(private val digraph: DiGraph<N, W>) : MutableGraph<N, W> {
    constructor() : this(DiGraph())

    override fun nodes() = digraph.nodes()
    override fun adjacent(u: N) = digraph.adjacent(u)
    override fun weight(u: N, v: N) = digraph.weight(u, v)
    override fun contains(u: N) = u in digraph

    override fun addNode(u: N) = digraph.addNode(u)

    override fun addEdge(u: N, v: N, weight: W) {
        digraph.addEdge(u, v, weight)
        digraph.addEdge(v, u, weight)
    }

    override fun removeEdge(u: N, v: N) {
        digraph.removeEdge(u, v)
        digraph.removeEdge(v, u)
    }
}

/**
 * I implement a mutable, directed graph.
 */
data class DiGraph<N, W>(private val edges: MutableMap<N, MutableMap<N, W>>) : MutableGraph<N, W> {
    constructor() : this(mutableMapOf())

    override fun nodes() = edges.keys
    override fun adjacent(u: N) = getEdges(u).keys
    override fun weight(u: N, v: N) = getEdges(u)[v] ?: daFuq("No $u to $v edge exists?!")
    override fun contains(u: N) = u in edges

    override fun addNode(u: N) {
        getNode(u)
    }

    override fun addEdge(u: N, v: N, weight: W) {
        getNode(u)[v] = weight
    }

    override fun removeEdge(u: N, v: N) {
        getEdges(u).remove(v) ?: daFuq("No $u to $v edge exists?!")
    }

    private fun getNode(u: N) = edges.computeIfAbsent(u) { mutableMapOf() }
    private fun getEdges(u: N) = edges[u] ?: daFuq("No node $u exists?!")
}
