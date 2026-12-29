package org.koitharu.kotatsu.reader.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReadingSessionTest {

	@Test
	fun `short absence keeps the session`() {
		val session = ReadingSession(maxGapMs = 100)
		session.resume(0)
		session.pause(50)
		session.resume(120)
		assertEquals(80, session.elapsed(150))
	}

	@Test
	fun `long absence starts again`() {
		val session = ReadingSession(maxGapMs = 100)
		session.resume(0)
		session.pause(50)
		session.resume(500)
		assertEquals(10, session.elapsed(510))
	}

	@Test
	fun `break is due once per interval`() {
		val session = ReadingSession()
		session.resume(0)
		assertFalse(session.takeBreakDue(59, 60))
		assertTrue(session.takeBreakDue(60, 60))
		assertFalse(session.takeBreakDue(90, 60))
		assertTrue(session.takeBreakDue(120, 60))
		assertFalse(session.takeBreakDue(500, 0))
	}

	@Test
	fun `sleep timer counts from when it was set`() {
		val session = ReadingSession()
		session.resume(0)
		assertFalse(session.takeSleepDue(0, 0))
		assertFalse(session.takeSleepDue(400, 300))
		assertFalse(session.takeSleepDue(699, 300))
		assertTrue(session.takeSleepDue(700, 300))
	}

	@Test
	fun `sleep timer starts over with a new session`() {
		val session = ReadingSession()
		session.resume(0)
		assertFalse(session.takeSleepDue(0, 300))
		assertTrue(session.takeSleepDue(300, 300))
		session.resume(1000)
		assertFalse(session.takeSleepDue(1299, 300))
		assertTrue(session.takeSleepDue(1300, 300))
	}
}
