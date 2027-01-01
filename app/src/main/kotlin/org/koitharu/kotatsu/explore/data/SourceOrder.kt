package org.koitharu.kotatsu.explore.data

/** Puts the [reordered] names, in their new order, into the slots they take up in [all]. */
fun mergeSourceOrder(all: List<String>, reordered: List<String>): List<String> {
	val known = all.toHashSet()
	val queue = reordered.filter { it in known }.distinct()
	val moved = queue.toHashSet()
	val next = queue.iterator()
	return all.map { if (it in moved) next.next() else it }
}
