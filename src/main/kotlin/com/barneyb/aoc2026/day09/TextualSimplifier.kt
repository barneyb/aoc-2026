package com.barneyb.aoc2026.day09

import kotlin.text.Regex.Companion.escape as e

/**
 * I can simplify the textual representation of a mainboard, so it's easier to
 * visually inspect the circuit (or partial circuit). For example (`%` are just
 * for positioning):
 *
 *     % 7#F7#| %
 *     % L-JL-J %
 *
 * simplifies to
 *
 *     % -----J %
 *     %        %
 *
 * This destroys position information needed to solve the puzzle!
 */
@Suppress("CanBeVal") // IntelliJ is off the rails
class TextualSimplifier(
    val original: String,
    val width: Int,
) {
    val simplified: String
    val report: String
    val stats: String

    private interface Transform {
        fun apply(s: String): String
    }

    private open class RE(
        val regex: Regex,
        val replacement: String,
    ) : Transform {
        constructor(regex: String, replacement: String)
                : this(regex.toRegex(RegexOption.DOT_MATCHES_ALL), replacement)

        override fun apply(s: String) = regex.replace(s, replacement)
    }

    private inner class Pairs(
        top: String,
        bottom: String,
        newTop: String,
        newBottom: String,
        span: Int = width - 1,
    ) : RE("${e(top)}(.{$span})${e(bottom)}",
           "$newTop$1$newBottom")

    private abstract class Agg : Transform {
        var transforms = mutableListOf<Transform>()
        final override fun apply(s: String) = transforms.fold(s) { s, t -> t.apply(s) }
    }

    private inner class Widen(
        top: String,
        bottom: String,
        newTop: String,
        newBottom: String,
        topSpread: String,
        bottomSpread: String,
        span: Int = width - 1,
    ) : Agg() {
        init {
            transforms += Pairs(top, bottom, newTop, newBottom)
            for (n in 1..3) {
                val t = topSpread.repeat(n)
                val b = bottomSpread.repeat(n)
                transforms += Pairs(top[0] + t + top[1],
                                    bottom[0] + b + bottom[1],
                                    newTop[0] + b + newTop[1],
                                    newBottom[0] + t + newBottom[1],
                                    span - n)
            }
        }
    }

    private inner class Heighten(
        top: String,
        bottom: String,
        newTop: String,
        newBottom: String,
        leftSpread: String,
        rightSpread: String,
    ) : Agg() {
        init {
            transforms += Pairs(top, bottom, newTop, newBottom)
            var span = width - 1
            val before = "${e(leftSpread)}${e(rightSpread)}(.{$span})"
            val after = "$rightSpread$leftSpread"
            for (n in 1..3) {
                val groups = before.repeat(n)
                val refs = (1..n).joinToString("") { "$after$${it + 1}" }
                transforms += RE("${e(top)}(.{$span})$groups${e(bottom)}",
                                 "$newTop$1$refs$newBottom")
            }
        }
    }

    init {
        val transforms = listOf(
            // up
            Widen("||", "LJ", "LJ", "  ", " ", "-"),
            Widen("7|", "LJ", "-J", "  ", " ", "-"),
            Widen("7F", "LJ", "--", "  ", " ", "-"),
            Widen("|F", "LJ", "L-", "  ", " ", "-"),
            // down
            Widen("F7", "||", "  ", "F7", "-", " "),
            Widen("F7", "|L", "  ", "F-", "-", " "),
            Widen("F7", "JL", "  ", "--", "-", " "),
            Widen("F7", "J|", "  ", "-7", "-", " "),
            // right
            Heighten("F-", "L-", " F", " L", "|", " "),
            Heighten("F-", "L7", " F", " |", "|", " "),
            Heighten("FJ", "L7", " |", " |", "|", " "),
            Heighten("FJ", "L-", " |", " L", "|", " "),
            // left
            Heighten("L7", "FJ", "| ", "| ", " ", "|"),
            Heighten("L7", "-J", "| ", "J ", " ", "|"),
            Heighten("-7", "-J", "7 ", "J ", " ", "|"),
            Heighten("-7", "FJ", "7 ", "| ", " ", "|"),
            // straighten
            Pairs(" F", "FJ", "F-", "| "),
            Pairs("FJ", "J ", " |", "-J"),
            Pairs("7 ", "L7", "-7", " |"),
            Pairs("L7", " L", "| ", "L-"),
            // drop verticals
            Widen("FJ", "| ", " |", "FJ", "-", " "),
            Widen("L7", " |", "| ", "L7", "-", " "),
            // pull horizontals
            Heighten("-7", " L", "7 ", "L-", " ", "|"),
            Heighten(" F", "-J", "F-", "J ", " ", "|"),
        )

        var curr = original.replace('#', ' ')
        val sb = StringBuilder()
        var itr = 0
        while (true) {
            itr += 1
            sb.append(itr.toString().padStart(3)).append("  ")
            var mod = false
            transforms.forEach { t ->
                val prev = curr
                curr = t.apply(prev)
                if (curr == prev) sb.append('.') else {
                    sb.append('#')
                    mod = true
                }
            }
            sb.append('\n')
            if (!mod) break
        }
        this.simplified = curr
        this.report = sb.toString()
        val total = original.count { it != '\n' }
        val blanks = simplified.count { it == ' ' }
        this.stats = "$blanks of $total (${blanks * 100 / total}%) blank"
    }
}
