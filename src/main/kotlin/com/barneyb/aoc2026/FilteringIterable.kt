package com.barneyb.aoc2026

class FilteringIterable<T>(private var iterable: Iterable<T>, private var accept: (T) -> Boolean) : Iterable<T> {
    override fun iterator() = FilteredIterator(iterable.iterator(), accept)
}

class FilteredIterator<T>(private var iterator: Iterator<T>, private var accept: (T) -> Boolean) : Iterator<T> {
    private var next: T? = null

    override fun next(): T {
        hasNext() || throw NoSuchElementException()
        val n = next ?: throw NoSuchElementException()
        next = null
        return n
    }

    override fun hasNext(): Boolean {
        if (next != null) return true
        while (iterator.hasNext()) {
            val cand = iterator.next()
            if (accept(cand)) {
                next = cand
                return true
            }
        }
        return false
    }
}
