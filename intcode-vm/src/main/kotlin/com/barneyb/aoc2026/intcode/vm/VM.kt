package com.barneyb.aoc2026.intcode.vm

import java.io.BufferedReader
import java.lang.Math.toIntExact

typealias Program = List<Long>

private const val OP_ADD = 1
private const val OP_MUL = 2
private const val OP_IN = 3
private const val OP_OUT = 4
private const val OP_JNZ = 5
private const val OP_JZ = 6
private const val OP_LT = 7
private const val OP_EQ = 8
private const val OP_RB = 9
private const val OP_HLT = 99

private const val MODE_POSITION = 0
private const val MODE_IMMEDIATE = 1
private const val MODE_RELATIVE = 2

class VM {

    companion object {
        private const val PAGE_SIZE = 2000 // probably fits in one OS page
        private val RE_SPLIT = Regex("(,\\s*)|(\\s+)")

        fun parse(reader: BufferedReader): List<Long> =
            parse(reader.readText())

        fun parse(program: String): List<Long> =
            program.split(RE_SPLIT)
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .map { it.toLong() }
    }

    private data class OnInput(val c: Int)

    private val program: MutableList<Long> = mutableListOf()
    private val pages: MutableMap<Int, MutableList<Long>> = mutableMapOf()
    private val input = ArrayDeque<Long>()
    private var onInput: OnInput? = null
    private val output = ArrayDeque<Long>()
    private var ip = 0
    private var relBase = 0
    private var instruction = 0
    private var _halted = false

    val running get() = !_halted

    fun load(vararg program: Long) {
        load(program.toList())
    }

    fun load(program: Program) {
        this.program.addAll(program)
    }

    fun stdIn(vararg inputs: Int) = stdIn(inputs.map { it.toLong() })

    fun stdIn(vararg inputs: Long) = stdIn(inputs.toList())

    fun stdIn(inputs: Iterable<Long>) {
        input.addAll(inputs)
        onInput.also {
            if (it != null && input.isNotEmpty()) {
                onInput = null
                write(it.c, input.removeFirst())
                execute()
            }
        }
    }

    fun stdOut(): Long {
        if (output.isEmpty()) throw NoOutputAvailable()
        return output.removeFirst()
    }

    fun stdOutList(): List<Long> {
        val result = output.toList()
        output.clear()
        return result
    }

    fun execute() {
        while (true) when (val op = opcode()) {
            OP_ADD -> {
                val a = value()
                val b = value()
                val c = addr()
                write(c, a + b)
            }
            OP_MUL -> {
                val a = value()
                val b = value()
                val c = addr()
                write(c, a * b)
            }
            OP_IN  -> {
                val c = addr()
                if (input.isEmpty()) {
                    onInput = OnInput(c)
                    break
                }
                write(c, input.removeFirst())
            }
            OP_OUT -> {
                val a = value()
                output.addLast(a)
            }
            OP_JNZ -> {
                val a = value()
                val b = value()
                if (a != 0L) ip = toIntExact(b)
            }
            OP_JZ  -> {
                val a = value()
                val b = value()
                if (a == 0L) ip = toIntExact(b)
            }
            OP_LT  -> {
                val a = value()
                val b = value()
                val c = addr()
                write(c, if (a < b) 1 else 0)
            }
            OP_EQ  -> {
                val a = value()
                val b = value()
                val c = addr()
                write(c, if (a == b) 1 else 0)
            }
            OP_RB  -> {
                val a = value()
                relBase += toIntExact(a)
            }
            OP_HLT -> {
                _halted = true
                break
            }
            else   -> throw UnknownOpCode(op)
        }
    }

    private fun opcode(): Int {
        instruction = toIntExact(next())
        val op = instruction % 100; instruction /= 100
        return op
    }

    private fun value(): Long {
        val mode = instruction % 10; instruction /= 10
        return when (mode) {
            MODE_POSITION  -> read(next())
            MODE_IMMEDIATE -> next()
            MODE_RELATIVE  -> read(relBase + next())
            else           -> throw UnknownParameterMode(mode)
        }
    }

    private fun addr(): Int {
        val mode = instruction % 10; instruction /= 10
        return toIntExact(when (mode) {
                              MODE_POSITION  -> next()
                              MODE_IMMEDIATE -> throw UnsupportedParameterMode(mode)
                              MODE_RELATIVE  -> relBase + next()
                              else           -> throw UnknownParameterMode(mode)
                          })
    }

    private fun next() = read(ip++)

    private fun read(address: Long) = read(toIntExact(address))

    fun write(address: Int, value: Int) = write(address, value.toLong())

    fun read(address: Int): Long {
        if (address < program.size) return program[address]
        return pages[address / PAGE_SIZE].let { page ->
            if (page == null) 0 else page[address % PAGE_SIZE]
        }
    }

    fun write(address: Int, value: Long) {
        if (address < program.size) program[address] = value
        else pages.computeIfAbsent(address / PAGE_SIZE) { MutableList(PAGE_SIZE) { 0 } }[address % PAGE_SIZE] = value
    }

    /**
     * I dump out the memory space the program was loaded into, including any
     * subsequent modifications. Memory beyond the program space is invisible.
     */
    fun programSpace() = program.toList()
}
