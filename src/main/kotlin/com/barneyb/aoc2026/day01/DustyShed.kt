package com.barneyb.aoc2026.day01

import com.barneyb.aoc2026.Solver
import com.barneyb.aoc2026.cmd.Context
import java.io.BufferedReader
import java.util.stream.Collectors

/**
 * I represent a list of container ids, ordered from least to most common.
 * Ties are broken arbitrarily.
 */
internal typealias Ids = List<String>;

/**
 * A _much_ slower version of:
 * ```
 * (aocd 2026 1 | sort | uniq -c | sort -nr | head -n 3 | cut -c 6-; echo '**p') | dc
 * ```
 * For part B, remove the second sort's `-r`.
 */
class DustyShed : Solver<Any, Any>() {

    override fun solveInternal(ctx: Context) = ctx
        .parse(::parse)
        .solveA(::solveA)
        .solveB(::solveB)

    internal fun parse(reader: BufferedReader): Ids {
        val hist = mutableMapOf<String, Long>()
        // (aocd 2026 1
        reader.lines()
            // | sort | uniq -c
            .forEach { hist.merge(it, 1, Long::plus) }
        return hist.entries
            // | sort -n
            .sortedBy { it.value }
            // | cut -c 6-
            .map { it.key }
            .toList()
    }

    internal fun solveA(ids: Ids): Long {
        return ids
            // r | head -n 3
            .takeLast(3)
            // ; echo '**p') | dc
            .map(String::toLong)
            .reduce(Long::times)
    }

    internal fun solveB(ids: Ids): Long {
        return ids
            // | head -n 3
            .take(3)
            // ; echo '**p') | dc
            .map(String::toLong)
            .reduce(Long::times)
    }
}

fun main() {
    DustyShed().solveAocd()
}
