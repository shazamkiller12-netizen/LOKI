package org.koitharu.kotatsu.core.background

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import org.koitharu.kotatsu.R
import org.koitharu.kotatsu.core.prefs.AppSettings
import org.koitharu.kotatsu.core.prefs.NavItem
import java.io.File

object Backgrounds {

	const val KEY_ALL = "bg_all"

	fun key(section: NavItem) = "bg_" + section.name.lowercase()

	val keys: Array<String>
		get() = (listOf(KEY_ALL, AppSettings.KEY_BACKGROUND_DIM) + NavItem.entries.map(::key)).toTypedArray()

	fun defaultFor(section: NavItem): String? = when (section) {
		NavItem.HISTORY -> BackgroundChoice.DANCER
		NavItem.FAVORITES -> BackgroundChoice.CRIMSON
		else -> null
	}

	fun choiceFor(settings: AppSettings, section: NavItem) = BackgroundChoice.resolve(
		own = settings.getBackground(key(section)),
		all = settings.getBackground(KEY_ALL),
		sectionDefault = defaultFor(section),
	)

	fun directory(context: Context) = File(context.filesDir, "backgrounds")

	@DrawableRes
	fun builtIn(choice: String): Int = when (choice) {
		BackgroundChoice.VISOR -> R.drawable.bg_visor
		BackgroundChoice.DANCER -> R.drawable.bg_dancer
		BackgroundChoice.CRIMSON -> R.drawable.bg_crimson
		else -> 0
	}

	/** The choice itself, or the built-in picture if it names a file that is gone, as after restoring a backup. */
	fun usable(context: Context, choice: String): String {
		val name = BackgroundChoice.fileName(choice) ?: return choice
		return if (File(directory(context), name).isFile) choice else BackgroundChoice.VISOR
	}

	/** Reads the picture, so not to be called on the main thread. Null for no picture or an unreadable one. */
	fun load(context: Context, choice: String): Bitmap? {
		val res = builtIn(choice)
		if (res != 0) {
			return BitmapFactory.decodeResource(context.resources, res)
		}
		val name = BackgroundChoice.fileName(choice) ?: return null
		return BitmapFactory.decodeFile(File(directory(context), name).path)
	}
}
