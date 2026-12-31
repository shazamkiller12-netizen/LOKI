package org.koitharu.kotatsu.core.util.ext

import android.app.Notification
import android.content.Context
import android.graphics.Bitmap
import android.view.View
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.graphics.scale
import org.koitharu.kotatsu.R

private const val ART_MAX_SIZE = 256

/**
 * Builds the notification with Loki's Cyberpunk card as its content. The system header and the actions stay as they are.
 * Any style set on the builder is replaced, so pass the longer text of an inbox style as [detail].
 */
fun NotificationCompat.Builder.buildCyber(
	context: Context,
	kicker: Int,
	art: Bitmap? = null,
	detail: CharSequence? = null,
): Notification {
	// Built once first, to read back what the caller has put in
	val extras = build().extras
	val title = extras.getCharSequence(NotificationCompat.EXTRA_TITLE)
	val text = extras.getCharSequence(NotificationCompat.EXTRA_TEXT)
	val longText = detail ?: extras.getCharSequence(NotificationCompat.EXTRA_BIG_TEXT) ?: text
	val max = extras.getInt(NotificationCompat.EXTRA_PROGRESS_MAX)
	val progress = extras.getInt(NotificationCompat.EXTRA_PROGRESS)
	val isIndeterminate = extras.getBoolean(NotificationCompat.EXTRA_PROGRESS_INDETERMINATE)
	// RemoteViews cross a process boundary, so a full size cover must not go in as it is
	val smallArt = art?.scaleDown()

	fun card(layout: Int, body: CharSequence?) = RemoteViews(context.packageName, layout).apply {
		setTextViewText(R.id.cyber_title, title)
		setTextViewText(R.id.cyber_text, body)
		setViewVisibility(R.id.cyber_text, if (body.isNullOrEmpty()) View.GONE else View.VISIBLE)
		if (smallArt != null) {
			setImageViewBitmap(R.id.cyber_art, smallArt)
		}
	}

	val small = card(R.layout.notification_cyber, text)
	val big = card(R.layout.notification_cyber_big, longText).apply {
		setTextViewText(R.id.cyber_kicker, context.getString(kicker))
		if (max > 0 || isIndeterminate) {
			setViewVisibility(R.id.cyber_progress, View.VISIBLE)
			setProgressBar(R.id.cyber_progress, max, progress, isIndeterminate)
		}
	}
	setLargeIcon(null as Bitmap?)
	setStyle(NotificationCompat.DecoratedCustomViewStyle())
	setCustomContentView(small)
	setCustomBigContentView(big)
	return build()
}

private fun Bitmap.scaleDown(): Bitmap {
	val longest = maxOf(width, height)
	if (longest <= ART_MAX_SIZE) {
		return this
	}
	return scale(
		(width * ART_MAX_SIZE / longest).coerceAtLeast(1),
		(height * ART_MAX_SIZE / longest).coerceAtLeast(1),
	)
}
