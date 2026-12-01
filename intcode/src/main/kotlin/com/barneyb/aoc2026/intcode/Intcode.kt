package com.barneyb.aoc2026.intcode

import com.barneyb.aoc2026.intcode.io.AsciiIO
import com.barneyb.aoc2026.intcode.io.IntegersIO
import com.barneyb.aoc2026.intcode.vm.VM
import com.barneyb.aoc2026.util.whenReady
import com.github.ajalt.clikt.core.Context
import com.github.ajalt.clikt.core.CoreCliktCommand
import com.github.ajalt.clikt.core.main
import com.github.ajalt.clikt.parameters.arguments.argument
import com.github.ajalt.clikt.parameters.options.flag
import com.github.ajalt.clikt.parameters.options.help
import com.github.ajalt.clikt.parameters.options.option
import com.github.ajalt.clikt.parameters.types.file
import kotlin.system.measureNanoTime

class Intcode : CoreCliktCommand() {

    companion object {
        private val RE_COMMENT = Regex("(//|#).*")
    }

    val ascii: Boolean by option()
        .flag()
        .help("Treat both STDIN and STDOUT as ASCII text, rather than streams of integers")
    val dump by option()
        .flag()
        .help("Dump the program space after execution to STDERR")
    val timed by option()
        .flag()
        .help("Output the programs's runtime in nanoseconds to STDERR")
    val program by argument()
        .file(mustExist = true,
              canBeDir = false,
              mustBeReadable = true)

    override fun help(context: Context) = "Execute an Intcode program, reading input from STDIN, " +
            "and printing output to STDOUT. By default, both streams are assumed to contain integers. " +
            "Pass the --ascii flag to treat them as ASCII-encoded character data."

    override fun run() {
        val program = VM.parse(RE_COMMENT.replace(program.bufferedReader()
                                                      .readText(), ""))
        val io = if (ascii) AsciiIO() else IntegersIO()
        VM().run {
            load(program)

            try {
                val nanos = measureNanoTime {
                    execute()
                    while (running) {
                        // suspended waiting for input...
                        System.`in`.bufferedReader().use {
                            it.whenReady({
                                             val input = io.read(it)
                                             if (input.isEmpty()) throw InputRequired()
                                             stdIn(input)
                                         })
                        }
                    }
                }
                if (dump) {
                    System.err.println("[DUMP[")
                    IntegersIO().write(System.err, programSpace())
                    System.err.println("]]")
                }
                if (timed) System.err.println("[NANOS[$nanos]]")
            } finally {
                val out = stdOutList()
                if (out.isNotEmpty())
                    io.write(System.out, out)
            }
        }
    }
}

fun main(args: Array<String>) = Intcode()
    .main(args)
