package com.barneyb.aoc2026.intcodec

import com.barneyb.aoc2026.intcodec.`as`.Assemble
import com.github.ajalt.clikt.core.CoreCliktCommand
import com.github.ajalt.clikt.core.main
import com.github.ajalt.clikt.parameters.arguments.argument
import com.github.ajalt.clikt.parameters.arguments.help
import com.github.ajalt.clikt.parameters.arguments.optional
import com.github.ajalt.clikt.parameters.options.flag
import com.github.ajalt.clikt.parameters.options.help
import com.github.ajalt.clikt.parameters.options.option
import com.github.ajalt.clikt.parameters.types.file
import java.io.File

private const val EXT_INPUT = ".ints"
private const val EXT_OUTPUT = ".int"

class Intcodec : CoreCliktCommand() {
    private val compact by option()
        .flag()
        .help("Do not add spaces or newlines to output")

    private val inFile by argument()
        .file(mustExist = true,
              canBeDir = false,
              mustBeReadable = true)
        .help("The source '$EXT_INPUT' file to assemble.")
    private val outFile by argument()
        .file(mustExist = false,
              canBeDir = false)
        .help("The target '$EXT_OUTPUT' file to write. Defaults to the input filename, with a '$EXT_OUTPUT' extension.")
        .optional()

    override fun run() {
        val outFile = outFile ?: inFile.withExtension(EXT_OUTPUT)
        inFile.bufferedReader().use { reader ->
            outFile.printWriter().use { writer ->
                Assemble(compact).assemble(reader, writer)
            }
        }
    }
}

private fun File.withExtension(extension: String) = File(this.parentFile, this.nameWithoutExtension + extension)

fun main(args: Array<String>) = Intcodec()
    .main(args)
