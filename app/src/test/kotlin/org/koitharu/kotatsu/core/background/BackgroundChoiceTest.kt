package org.koitharu.kotatsu.core.background

import org.junit.Assert.assertEquals
import org.junit.Test

class BackgroundChoiceTest {

	@Test
	fun sectionDefaultsApplyUntilSomethingIsChosenForAll() {
		assertEquals(BackgroundChoice.DANCER, BackgroundChoice.resolve(null, null, BackgroundChoice.DANCER))
		assertEquals(BackgroundChoice.CRIMSON, BackgroundChoice.resolve(null, BackgroundChoice.CRIMSON, BackgroundChoice.DANCER))
		assertEquals(BackgroundChoice.VISOR, BackgroundChoice.resolve(null, null, null))
	}

	@Test
	fun ownChoiceWins() {
		assertEquals(BackgroundChoice.NONE, BackgroundChoice.resolve(BackgroundChoice.NONE, BackgroundChoice.VISOR, null))
		assertEquals("file:a.jpg", BackgroundChoice.resolve("file:a.jpg", null, BackgroundChoice.DANCER))
	}

	@Test
	fun sameAsAllFollowsAll() {
		assertEquals("file:b.jpg", BackgroundChoice.resolve(BackgroundChoice.SAME_AS_ALL, "file:b.jpg", BackgroundChoice.DANCER))
	}

	@Test
	fun fileNamesAreReadBack() {
		assertEquals("a.jpg", BackgroundChoice.fileName(BackgroundChoice.ofFile("a.jpg")))
		assertEquals(null, BackgroundChoice.fileName(BackgroundChoice.VISOR))
	}
}
