package org.koitharu.kotatsu.explore.data

import org.junit.Assert.assertEquals
import org.junit.Test

class SourceOrderTest {

	@Test
	fun listedSourcesTakeTheNewOrder() {
		assertEquals(listOf("c", "a", "b"), mergeSourceOrder(listOf("a", "b", "c"), listOf("c", "a", "b")))
	}

	@Test
	fun sourcesThatAreNotListedKeepTheirPlaces() {
		assertEquals(
			listOf("d", "hidden", "a", "off", "b"),
			mergeSourceOrder(listOf("a", "hidden", "b", "off", "d"), listOf("d", "a", "b")),
		)
	}

	@Test
	fun unknownAndRepeatedNamesAreIgnored() {
		assertEquals(listOf("b", "a"), mergeSourceOrder(listOf("a", "b"), listOf("b", "gone", "b", "a")))
	}
}
