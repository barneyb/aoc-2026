package com.barneyb.aoc2026.intcodec.`as`

import java.io.PrintWriter

interface Emitter {
    fun emit(i: Long)
    fun emit(i: Int)
    fun emitln()
}

class CompactEmitter(private val writer: PrintWriter) : Emitter {
    private var started = false;
    
    override fun emit(i: Long) {
        comma()
        writer.print(i)
    }

    override fun emit(i: Int) {
        comma()
        writer.print(i)
    }

    override fun emitln() {}

    private fun comma() {
        if (started) writer.print(',')
        else started = true
    }
}

class SpacedEmitter(private val writer: PrintWriter) : Emitter {
    override fun emit(i: Long) = writer.print("$i, ")
    override fun emit(i: Int) = writer.print("$i, ")
    override fun emitln() = writer.println()
}
