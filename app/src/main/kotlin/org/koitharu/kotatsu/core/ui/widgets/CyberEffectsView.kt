package org.koitharu.kotatsu.core.ui.widgets

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.SystemClock
import android.view.View
import android.view.ViewGroup

/**
 * Decoration drawn over a whole screen: faint scanlines, and every few seconds a neon line
 * sweeping down with a short glitch. It takes no touches and is hidden from screen readers.
 * The sweep is skipped when the system has animations turned off.
 */
class CyberEffectsView(context: Context) : View(context) {

	private val density = resources.displayMetrics.density
	private val paint = Paint()
	private var sweepStart = 0L

	private val startSweep = Runnable {
		sweepStart = SystemClock.uptimeMillis()
		invalidate()
	}

	init {
		importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
	}

	override fun onDraw(canvas: Canvas) {
		val w = width.toFloat()
		paint.color = Color.argb(14, 0, 240, 255)
		var y = 0f
		while (y < height) {
			canvas.drawRect(0f, y, w, y + density, paint)
			y += 4 * density
		}
		if (sweepStart == 0L) return
		val progress = (SystemClock.uptimeMillis() - sweepStart) / SWEEP_MS.toFloat()
		if (progress >= 1f) {
			sweepStart = 0L
			schedule()
			return
		}
		val line = progress * height
		val shift = if ((progress * 20).toInt() % 3 == 0) 12 * density else 0f
		paint.color = Color.argb(110, 0, 240, 255)
		canvas.drawRect(0f, line, w, line + 2 * density, paint)
		paint.color = Color.argb(80, 255, 42, 109)
		canvas.drawRect(shift, line + 5 * density, w, line + 6 * density, paint)
		paint.color = Color.argb(60, 252, 238, 10)
		canvas.drawRect(0f, line - 7 * density, w * 0.35f + shift, line - 4 * density, paint)
		postInvalidateOnAnimation()
	}

	override fun onWindowVisibilityChanged(visibility: Int) {
		super.onWindowVisibilityChanged(visibility)
		removeCallbacks(startSweep)
		sweepStart = 0L
		if (visibility == VISIBLE) {
			schedule()
		}
	}

	override fun onDetachedFromWindow() {
		removeCallbacks(startSweep)
		super.onDetachedFromWindow()
	}

	private fun schedule() {
		removeCallbacks(startSweep)
		if (ValueAnimator.areAnimatorsEnabled()) {
			postDelayed(startSweep, PAUSE_MS)
		}
	}

	companion object {

		private const val SWEEP_MS = 900L
		private const val PAUSE_MS = 6_000L

		/** Adds or removes the effects on top of [root]. */
		fun sync(root: ViewGroup, isEnabled: Boolean) {
			val existing = (0 until root.childCount).map(root::getChildAt).find { it is CyberEffectsView }
			if (isEnabled && existing == null) {
				root.addView(
					CyberEffectsView(root.context),
					ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT),
				)
			} else if (!isEnabled && existing != null) {
				root.removeView(existing)
			}
		}
	}
}
