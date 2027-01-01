package org.koitharu.kotatsu.core.background

/** What is chosen as the picture behind a section, and how it is written in the preferences. */
object BackgroundChoice {

	const val SAME_AS_ALL = "same"
	const val NONE = "none"
	const val VISOR = "builtin:visor"
	const val DANCER = "builtin:dancer"
	const val CRIMSON = "builtin:crimson"
	private const val FILE_PREFIX = "file:"

	fun ofFile(name: String) = FILE_PREFIX + name

	fun fileName(choice: String): String? = choice.takeIf { it.startsWith(FILE_PREFIX) }?.removePrefix(FILE_PREFIX)

	/**
	 * The picture to show in a section, given what is stored for it ([own]) and for all screens ([all]).
	 * [sectionDefault] only counts until the user has chosen something for all screens, so that choosing one
	 * picture for everything really does change everything that was not set by hand.
	 */
	fun resolve(own: String?, all: String?, sectionDefault: String?): String {
		val section = own ?: sectionDefault.takeIf { all == null } ?: SAME_AS_ALL
		return if (section == SAME_AS_ALL) all ?: VISOR else section
	}
}
