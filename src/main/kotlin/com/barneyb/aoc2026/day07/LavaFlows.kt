package com.barneyb.aoc2026.day07

import com.barneyb.aoc2026.Solver
import com.barneyb.aoc2026.cmd.Context
import com.barneyb.aoc2026.daFuq
import java.io.BufferedReader
import java.io.File
import java.io.PrintWriter

class LavaFlows : Solver<Any, Any>() {

    data class Pt(val x: Int, val y: Int) {
        companion object {
            val ORIGIN = Pt(0, 0)
        }

        val answer get() = "$x,$y"
        operator fun plus(p: Pt) = Pt(x + p.x, y + p.y)
        operator fun minus(p: Pt) = Pt(x - p.x, y - p.y)
        operator fun unaryMinus() = Pt(-x, -y)
        operator fun div(n: Int) = Pt(x / n, y / n)
    }

    sealed interface Ins
    data class At(val p: Pt) : Ins
    data class From(val delta: Pt, val anchor: String) : Ins
    data class Between(val one: String, val other: String) : Ins
    data class Beside(val near: String, val far: String) : Ins

    typealias Model = Map<String, List<Ins>>

    override fun solveInternal(ctx: Context) = ctx
        .parse(::parse)
        .solveA { solve(it, "SHOVEL").answer }
        .solveB { if ("X" in it) solve(it, "X").answer else "" }

    fun parse(reader: BufferedReader, augment: Boolean = true): Model {
        val result = mutableMapOf<String, MutableList<Ins>>()
        val betweens = mutableSetOf<String>()
        fun inss(name: String): MutableList<Ins> = result.computeIfAbsent(name) { mutableListOf() }
        fun from(start: String, delta: Pt, end: String) {
            inss(start) += From(delta, end)
            inss(end) += From(-delta, start)
        }

        fun same(a: String, b: String) = from(a, Pt.ORIGIN, b)

        // F is at 9960,13817
        // D is between E and B
        // G is +0,-0 from H
        // C is -91,+60 from D
        for (line in reader.lines()) {
            val parts = line.split(" ", ",")
            val u = parts[0]
            when (parts[2]) {
                "at"      -> inss(u) += At(Pt(parts[3].toInt(), parts[4].toInt()))
                "between" -> {
                    var one = parts[3]
                    var other = parts[5]
                    // between is symmetrical, so keep it ordered
                    if (augment) {
                        inss(one)
                        inss(other)
                        if (one > other) {
                            one = other.also { other = one }
                        }
                    }
                    val ins = Between(one, other)
                    if (augment) {
                        for (i in inss(u)) {
                            if (i !is Between) continue
                            // if one end matches, the other ends are the same
                            if (i.one == one) same(other, i.other)
                            if (i.one == other) same(one, i.other)
                            if (i.other == one) same(other, i.one)
                            if (i.other == other) same(one, i.one)
                        }
                        inss(ins.one).let {
                            for (b in it) {
                                if (b !is Beside) continue
                                if (b.far == ins.other) {
                                    same(u, b.near)
                                    return@let
                                }
                            }
                            it += Beside(u, ins.other)
                        }
                        // only need to one, since "symmetrical"
                        inss(ins.other) += Beside(u, ins.one)
                    }
                    inss(u) += ins
                    betweens += u
                }
                else      -> {
                    val ins = From(Pt(parts[2].toInt(), parts[3].toInt()), parts[5])
                    if (augment) {
                        from(u, ins.delta, ins.anchor)
                    } else {
                        inss(u) += ins
                    }
                }
            }
        }
        if (augment) {
            // this ends up identifying each "diamond" in both directions...
            betweens.forEach { start ->
                val toAdd = mutableListOf<From>()
                inss(start).forEach { btwn ->
                    if (btwn !is Between) return@forEach
                    val fromOne = inss(btwn.one).filterIsInstance<From>()
                    if (fromOne.isEmpty()) return@forEach
                    val fromOther = inss(btwn.other).filterIsInstance<From>()
                    if (fromOther.isEmpty()) return@forEach
                    fromOne.forEach { ap ->
                        inss(ap.anchor).forEach { bsid ->
                            if (bsid !is Beside) return@forEach
                            fromOther.filter { it.anchor == bsid.far }
                                .forEach { bp ->
                                    toAdd += From((ap.delta + bp.delta) / 2, bsid.near)
                                }
                        }
                    }
                }
                inss(start) += toAdd
            }
        }
        return result
    }

    fun solve(model: Model, name: String): Pt {
        val loc = model.locationOf(name) ?: daFuq("Couldn't find the '$name'.")
//        graphviz(model, name)
        return loc
    }

    private fun Model.locationOf(name: String) = locationOf(name, mutableMapOf())

    private fun Model.locationOf(name: String, visited: MutableMap<String, Pt?>): Pt? {
        visited[name].also { if (it != null) return it }
        if (name in visited) return null
        else visited[name] = null
        for (ins in get(name) ?: daFuq("Location '$name' is not known?")) {
            val loc = when (ins) {
                is At      -> ins.p
                is From    -> {
                    val anchor = locationOf(ins.anchor, visited) ?: continue
                    anchor + ins.delta
                }
                is Between -> {
                    val a = locationOf(ins.one, visited) ?: continue
                    val b = locationOf(ins.other, visited) ?: continue
                    (a + b) / 2
                }
                is Beside  -> {
                    val n = locationOf(ins.near, visited) ?: continue
                    val f = locationOf(ins.far, visited) ?: continue
                    n - (f - n)
                }
            }
            visited[name] = loc
            return loc
        }
        if (visited.remove(name) != null) daFuq("'$name' was set, but its location wasn't found?!")
        return null
    }

    @Suppress("unused")
    private fun graphviz(model: Model, start: String): Pt {
        File("src/main/resources/lava_07_$start.dot").bufferedWriter().use { writer ->
            PrintWriter(writer).use { out ->
                val queue = ArrayDeque<String>()
                queue += start
                val visited = mutableSetOf<String>()
                out.println("digraph {")
                while (queue.isNotEmpty()) {
                    val name = queue.removeFirst()
                    if (!visited.add(name)) continue
                    // this is just ridiculous.
                    model.locationOf(name).let {
                        if (it != null) out.println("$name [style=filled fillcolor=lime label=\"$name\\n(${it.answer})\"]")
                    }
                    (model[name] ?: emptyList()).forEach { ins ->
                        when (ins) {
                            is At      -> out.println("$name [style=filled fillcolor=lightblue]")
                            is Beside  -> {
                                if (name < ins.far)
                                    out.println("$name -> ${ins.far} [style=dotted dir=none]")
                                queue += ins.near
                                queue += ins.far
                            }
                            is Between -> {
                                out.println("$name -> ${ins.one} [arrowhead=oinv]")
                                out.println("$name -> ${ins.other} [arrowhead=oinv]")
                                queue += ins.one
                                queue += ins.other
                            }
                            is From    -> {
                                if (name < ins.anchor) {
                                    val head = if (ins.delta == Pt.ORIGIN) "normal" else "onormal"
                                    out.println("$name -> ${ins.anchor} [dir=both arrowhead=$head arrowtail=$head]")
                                }
                                queue += ins.anchor
                            }
                        }
                    }
                }
                out.println("$start [style=filled fillcolor=red]")
                out.println("}")
            }
        }
        return model.locationOf(start) ?: Pt.ORIGIN
    }
}

fun main() {
    LavaFlows().solveAocd()
}
