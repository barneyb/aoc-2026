package com.barneyb.aoc2026.day07

import com.barneyb.aoc2026.Solver
import com.barneyb.aoc2026.cmd.Context
import com.barneyb.aoc2026.daFuq
import java.io.BufferedReader

class LavaFlows : Solver<Any, Any>() {

    data class Pt(val x: Int, val y: Int) {
        val answer get() = "$x,$y"
        operator fun plus(p: Pt) = Pt(x + p.x, y + p.y)
        operator fun div(n: Int) = Pt(x / n, y / n)
    }

    interface Ins
    data class At(val p: Pt) : Ins
    data class From(val delta: Pt, val anchor: String) : Ins
    data class Between(val one: String, val other: String) : Ins

    typealias Model = Map<String, List<Ins>>

    override fun solveInternal(ctx: Context) = ctx
        .parse(::parse)
        .solveA { solveA(it).answer }

    fun parse(reader: BufferedReader): Model {
        val result = mutableMapOf<String, MutableList<Ins>>()
        // F is at 9960,13817
        // D is between E and B
        // G is +0,-0 from H
        // C is -91,+60 from D
        for (line in reader.lines()) {
            val parts = line.split(" ", ",")
            val ins = when (parts[2]) {
                "at"      -> At(Pt(parts[3].toInt(), parts[4].toInt()))
                "between" -> Between(parts[3], parts[5])
                else      -> From(Pt(parts[2].toInt(), parts[3].toInt()), parts[5])
            }
            result.computeIfAbsent(parts[0]) { mutableListOf() }
                .add(ins)
        }
        return result
    }

    fun solveA(model: Model) = model.locationOf("SHOVEL") ?: daFuq("Couldn't find the 'SHOVEL'.")

    private fun Model.locationOf(name: String): Pt? {
        for (ins in get(name) ?: return null) {
            when (ins) {
                is At      -> return ins.p
                is From    -> {
                    val anchor = locationOf(ins.anchor) ?: continue
                    return anchor + ins.delta
                }
                is Between -> {
                    val a = locationOf(ins.one) ?: continue
                    val b = locationOf(ins.other) ?: continue
                    return (a + b) / 2
                }
            }
            println("$name missed... next!")
        }
        return null
    }

//    fun solveB(model: Model) = model.length

}

fun main() {
    LavaFlows().solveAocd()
}
