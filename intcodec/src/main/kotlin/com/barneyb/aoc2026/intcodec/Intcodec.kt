package com.barneyb.aoc2026.intcodec

import com.barneyb.aoc2026.intcodec.`as`.emit.Emit
import com.barneyb.aoc2026.intcodec.`as`.lex.Lex
import com.barneyb.aoc2026.intcodec.`as`.parse.Parse
import com.github.ajalt.clikt.core.CoreCliktCommand
import com.github.ajalt.clikt.core.main
import com.github.ajalt.clikt.parameters.arguments.argument
import com.github.ajalt.clikt.parameters.arguments.help
import com.github.ajalt.clikt.parameters.arguments.optional
import com.github.ajalt.clikt.parameters.types.file
import java.io.File

private const val EXT_INPUT = ".ints"
private const val EXT_OUTPUT = ".int"

class Intcodec : CoreCliktCommand() {
    private val inFile by argument()
        .file(mustExist = true,
              canBeDir = false,
              mustBeReadable = true)
        .help("The source '$EXT_INPUT' file to assemble.")
    private val outFile by argument()
        .file(mustExist = false,
              canBeDir = false,
              mustBeReadable = false,
              mustBeWritable = true)
        .help("The target '$EXT_OUTPUT' file to write. Defaults to the input filename, with a '$EXT_OUTPUT' extension.")
        .optional()

    override fun run() {
        val outFile = outFile ?: inFile.withExtension(EXT_OUTPUT)
        inFile.bufferedReader().use { reader ->
            val p = Parse(Lex(reader)).program
            outFile.printWriter().use { writer ->
                Emit(writer).emit(p)
            }
        }
    }
}

private fun File.withExtension(extension: String) = File(this.parentFile, this.nameWithoutExtension + extension)

fun main(args: Array<String>) = Intcodec()
    .main(args)
