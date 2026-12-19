package com.barneyb.aoc2026.day09

import com.barneyb.aoc2026.Solver
import com.barneyb.aoc2026.cmd.Context
import com.barneyb.aoc2026.daFuq
import java.io.BufferedReader
import java.util.EnumSet
import kotlin.collections.ArrayDeque

class PeacefulParlor : Solver<Any, Any>() {

    enum class Heading {
        NORTH,
        EAST,
        SOUTH,
        WEST,
        ;

        val reverse
            get() = when (this) {
                NORTH -> SOUTH
                EAST  -> WEST
                SOUTH -> NORTH
                WEST  -> EAST
            }
        val cw
            get() = when (this) {
                NORTH -> EAST
                EAST  -> SOUTH
                SOUTH -> WEST
                WEST  -> NORTH
            }
        val ccw
            get() = when (this) {
                NORTH -> WEST
                EAST  -> NORTH
                SOUTH -> EAST
                WEST  -> SOUTH
            }
    }

    data class Pos(val row: Int, val col: Int) {
        val factor get() = 1 + row + 1000 * col

        // @formatter:off
        fun north() = Pos(row - 1, col    )
        fun east()  = Pos(row    , col + 1)
        fun south() = Pos(row + 1, col    )
        fun west()  = Pos(row    , col - 1)
        // @formatter:on

        fun move(h: Heading) = when (h) {
            Heading.NORTH -> north()
            Heading.EAST  -> east()
            Heading.SOUTH -> south()
            Heading.WEST  -> west()
        }
    }

    typealias Trace = Char

    fun traceFor(one: Heading, other: Heading): Trace {
        return when (one) {
            Heading.NORTH -> when (other) {
                Heading.NORTH -> daFuq("Traces must have to ends not one ($one)?!")
                Heading.EAST  -> 'L'
                Heading.SOUTH -> '|'
                Heading.WEST  -> 'J'
            }
            Heading.EAST  -> when (other) {
                Heading.NORTH -> 'L'
                Heading.EAST  -> daFuq("Traces must have to ends not one ($one)?!")
                Heading.SOUTH -> 'F'
                Heading.WEST  -> '-'
            }
            Heading.SOUTH -> when (other) {
                Heading.NORTH -> '|'
                Heading.EAST  -> 'F'
                Heading.SOUTH -> daFuq("Traces must have to ends not one ($one)?!")
                Heading.WEST  -> '7'
            }
            Heading.WEST  -> when (other) {
                Heading.NORTH -> 'J'
                Heading.EAST  -> '-'
                Heading.SOUTH -> '7'
                Heading.WEST  -> daFuq("Traces must have to ends not one ($one)?!")
            }
        }
    }

    fun doesTracePoint(t: Trace, h: Heading) = when (h) {
        Heading.NORTH -> t in "LJ|"
        Heading.EAST  -> t in "LF-"
        Heading.SOUTH -> t in "F7|"
        Heading.WEST  -> t in "J7-"
    }

    fun traceTime(t: Trace) = when (t) {
        'L'  -> 11
        '|'  -> 2
        'J'  -> 13
        '-'  -> 3
        'F'  -> 5
        '7'  -> 7
        else -> 0
    }

    data class Graph(
        private val _nodes: MutableMap<Pos, Trace> = mutableMapOf(),
        private val _adjacent: MutableMap<Pos, EnumSet<Heading>> = mutableMapOf(),
    ) {
        val tiles: Set<Pos> get() = _nodes.keys
        private var _width = 0
        val width get() = _width
        private var _height = 0
        val height get() = _height
        private var _damaged = 0
        val damaged get() = _damaged

        operator fun contains(p: Pos) = p in _nodes
        fun trace(p: Pos): Trace = _nodes[p] ?: daFuq("No $p in graph?!")
        fun edges(p: Pos): Set<Heading> = _adjacent[p] ?: daFuq("No $p in graph?!")

        fun addNode(p: Pos, t: Trace) {
            _nodes.put(p, t).let { prev ->
                if (prev != null)
                    daFuq("There's already a trace at $p: $prev")
            }
            if (p.col >= _width) _width = p.col + 1
            if (p.row >= _height) _height = p.row + 1
            if (t == '.') _damaged += 1
        }

        fun addEdge(pos: Pos, heading: Heading) {
            _adjacent.computeIfAbsent(pos) { EnumSet.noneOf(Heading::class.java) }
                .add(heading)
        }

        fun setTrace(p: Pos, t: Char) {
            _nodes.put(p, t).let { prev ->
                if (prev != '.')
                    daFuq("There's already a trace at $p: $prev")
            }
            _damaged -= 1
        }

        fun removeEdge(pos: Pos, heading: Heading) {
            (_adjacent[pos] ?: daFuq("No trace at $pos?!"))
                .remove(heading)
                    || daFuq("No $heading edge from $pos?!")
        }

        override fun toString(): String {
            val sb = StringBuilder()
            for (r in 0..<this.height) {
                sb.append('\n')
                for (c in 0..<this.width) {
                    val p = Pos(r, c)
                    if (p !in this) sb.append('#')
                    else sb.append(this.trace(p))
                }
            }
            return sb.toString()
        }
    }

    override fun solveInternal(ctx: Context) = ctx
        .parse(::parse)
        .solveA(::solveA)
        .solveB(::solveB)

    fun parse(reader: BufferedReader): Graph {
        val graph = Graph()
        var line = reader.readLine()
        var prev = "#".repeat(line.length)
        var row = 0
        while (true) {
            var pc = '#'
            for ((col, ch) in line.withIndex()) {
                if (ch != '#') {
                    val pos = Pos(row, col)
                    graph.addNode(pos, ch)
                    if (pc in "-FL.") {
                        graph.addEdge(pos, Heading.WEST)
                        graph.addEdge(pos.west(), Heading.EAST)
                    }
                    if (prev[col] in "|F7.") {
                        graph.addEdge(pos, Heading.NORTH)
                        graph.addEdge(pos.north(), Heading.SOUTH)
                    }
                }
                pc = ch
            }
            prev = line
            line = reader.readLine() ?: break
            row += 1
        }
        return graph
    }

    fun solveA(board: Graph) = solveIt(board)
    fun solveB(board: Graph) = solveIt(board, true)
    fun solveIt(board: Graph, checkLoops: Boolean = false): Long {
        val queue = ArrayDeque<Pos>()
        fun enqueue(p: Pos) {
            if (board.trace(p) == '.') queue += p
        }
        board.tiles.forEach(::enqueue)

        fun removeEdges(p: Pos, h: Heading) {
            board.removeEdge(p, h)
            board.removeEdge(p.move(h), h.reverse)
        }

        fun addTrace(
            p: Pos,
            one: Heading,
            other: Heading,
        ) {
            // set the trace
            val trace = traceFor(one, other)
            board.setTrace(p, trace)
            for (it in board.edges(p)) {
                // queue up neighboar
                enqueue(p.move(it))
                // remove dead edges
                if (it != one && it != other) removeEdges(p, it)
            }
        }

        fun addTraceIfTwo(p: Pos, headings: List<Heading>): Boolean {
            if (headings.size != 2) return false
            addTrace(p, headings[0], headings[1])
            return true
        }

        while (queue.isNotEmpty()) {
            val p = queue.removeFirst()
            if (board.trace(p) != '.') continue
            val edges = board.edges(p)
            // two inbound traces?
            edges.filter {
                doesTracePoint(board.trace(p.move(it)), it.reverse)
            }.let { if (addTraceIfTwo(p, it)) continue }
            // two outbound possibilities?
            edges.filter {
                val trace = board.trace(p.move(it))
                trace == '.' || doesTracePoint(trace, it.reverse)
            }.let { headings ->
                if (addTraceIfTwo(p, headings)) continue
                // remove edges which would force a loop
                if (checkLoops) for (h in headings) {
                    // if the trace
                    if (!doesTracePoint(board.trace(p.move(h)), h.reverse))
                        continue
                    // at the other end of this segment points into a tile
                    val end: Pos = otherEndPointsTo(board, p, h)
                    // which this tile could point into
                    for (h in headings) if (p.move(h) == end) {
                        // remove the edges
                        removeEdges(p, h)
                    }
                    // both need reprocessing
                    enqueue(end)
                    enqueue(p)
                }
            }
        }
        if (checkLoops && board.damaged != 0) {
            val regex = mapOf(
                // up
                """\|\|((.|\n){139})LJ""".toRegex() to "LJ$1  ",
                """7\|((.|\n){139})LJ""".toRegex() to "-J$1  ",
                """7F((.|\n){139})LJ""".toRegex() to "--$1  ",
                """\|F((.|\n){139})LJ""".toRegex() to "L-$1  ",
                // down
                """F7((.|\n){139})\|\|""".toRegex() to "  $1F7",
                """F7((.|\n){139})\|L""".toRegex() to "  $1F-",
                """F7((.|\n){139})JL""".toRegex() to "  $1--",
                """F7((.|\n){139})J\|""".toRegex() to "  $1-7",
                // right
                """F-((.|\n){139})L-""".toRegex() to " F$1 L",
                """F-((.|\n){139})L7""".toRegex() to " F$1 |",
                """FJ((.|\n){139})L7""".toRegex() to " |$1 |",
                """FJ((.|\n){139})L-""".toRegex() to " |$1 L",
                // left
                """L7((.|\n){139})FJ""".toRegex() to "| $1| ",
                """L7((.|\n){139})-J""".toRegex() to "| $1J ",
                """-7((.|\n){139})-J""".toRegex() to "7 $1J ",
                """-7((.|\n){139})FJ""".toRegex() to "7 $1| ",
                // straighten
                """ F((.|\n){139})FJ""".toRegex() to "F-$1| ",
                """FJ((.|\n){139})J """.toRegex() to " |$1-J",
                """7 ((.|\n){139})L7""".toRegex() to "-7$1 |",
                """L7((.|\n){139}) L""".toRegex() to "| $1L-",
                // drop verticals
                """FJ((.|\n){139})\| """.toRegex() to " |$1FJ",
                """L7((.|\n){139}) \|""".toRegex() to "| $1L7",
                // slide horizontals
                """-7((.|\n){139}) L""".toRegex() to "7 $1L-",
                """ F((.|\n){139})-J""".toRegex() to "F-$1J ",
            )
            var curr = board.toString()
                .replace('#', ' ')
            while (true) {
                val prev = curr
                regex.forEach { regex, repl -> curr = regex.replace(curr, repl) }
                if (curr == prev) break
            }
            println(curr)
            println("Still ${board.damaged} damaged traces?!")
        }
        return printCost(board)
    }

    private fun otherEndPointsTo(
        board: Graph,
        start: Pos,
        heading: Heading,
    ): Pos {
        var p = start
        var h = heading
        while (true) {
            p = p.move(h)
            val trace = board.trace(p)
            if (trace == '.') return p
            val back = h.reverse
            h = Heading.entries.find {
                it != back && doesTracePoint(trace, it)
            } ?: daFuq("Trace '$trace' at $p only points $back?!")
        }
    }

    fun printCost(board: Graph): Long {
        return board.tiles.fold(0) { acc, p ->
            acc + traceTime(board.trace(p)) * p.factor
        }
    }
}

fun main() {
    PeacefulParlor().solveAocd()
}
