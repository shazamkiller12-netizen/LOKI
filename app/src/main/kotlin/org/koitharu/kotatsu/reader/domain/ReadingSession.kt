package org.koitharu.kotatsu.reader.domain

/**
 * Time spent in the reader. A short absence (settings, another app) keeps the session going,
 * a long one starts a new one. Times are milliseconds from a monotonic clock.
 */
class ReadingSession(private val maxGapMs: Long = 5 * 60_000L) {

	private var readMs = 0L
	private var resumedAt: Long? = null
	private var pausedAt: Long? = null
	private var lastBreakAt = 0L
	private var sleepLimitMs = 0L
	private var sleepFrom = 0L

	fun resume(now: Long) {
		if (resumedAt != null) return
		val paused = pausedAt
		if (paused != null && now - paused > maxGapMs) {
			reset()
		}
		resumedAt = now
	}

	fun pause(now: Long) {
		val resumed = resumedAt ?: return
		readMs += now - resumed
		resumedAt = null
		pausedAt = now
	}

	fun elapsed(now: Long): Long = readMs + (resumedAt?.let { now - it } ?: 0L)

	/** True once per [intervalMs] of reading. */
	fun takeBreakDue(now: Long, intervalMs: Long): Boolean {
		val elapsed = elapsed(now)
		if (intervalMs <= 0 || elapsed - lastBreakAt < intervalMs) return false
		lastBreakAt = elapsed
		return true
	}

	/**
	 * True when [limitMs] of reading has passed since the sleep timer was set, so that turning the timer on
	 * in the middle of a long session does not close the reader at once. Starts a new session when due.
	 */
	fun takeSleepDue(now: Long, limitMs: Long): Boolean {
		if (limitMs != sleepLimitMs) {
			sleepLimitMs = limitMs
			sleepFrom = elapsed(now)
		}
		if (limitMs <= 0 || elapsed(now) - sleepFrom < limitMs) return false
		reset()
		return true
	}

	fun reset() {
		sleepFrom = 0L
		readMs = 0L
		lastBreakAt = 0L
		resumedAt = null
		pausedAt = null
	}

	companion object {

		val shared = ReadingSession()
	}
}
