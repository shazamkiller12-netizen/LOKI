package org.koitharu.kotatsu.settings

import android.net.Uri
import android.os.Bundle
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import androidx.preference.Preference
import androidx.preference.SeekBarPreference
import coil3.ImageLoader
import coil3.request.ImageRequest
import coil3.request.allowHardware
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koitharu.kotatsu.R
import org.koitharu.kotatsu.core.background.BackgroundChoice
import org.koitharu.kotatsu.core.background.Backgrounds
import org.koitharu.kotatsu.core.prefs.AppSettings
import org.koitharu.kotatsu.core.prefs.NavItem
import org.koitharu.kotatsu.core.ui.BasePreferenceFragment
import org.koitharu.kotatsu.core.util.ext.toBitmapOrNull
import org.koitharu.kotatsu.parsers.util.runCatchingCancellable
import java.io.File
import javax.inject.Inject

private const val STATE_PICKING = "picking"
private const val MAX_SIZE = 2048

@AndroidEntryPoint
class BackgroundSettingsFragment : BasePreferenceFragment(R.string.background_pictures) {

	@Inject
	lateinit var coil: ImageLoader

	/** The preference a picture is being picked for. Kept over a restart, which the picker can cause. */
	private var pickingKey: String? = null

	private val picker = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
		val key = pickingKey
		pickingKey = null
		if (uri != null && key != null) {
			import(key, uri)
		}
	}

	override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
		pickingKey = savedInstanceState?.getString(STATE_PICKING)
		val context = preferenceManager.context
		val screen = preferenceManager.createPreferenceScreen(context)
		screen.addPreference(
			SeekBarPreference(context).apply {
				key = AppSettings.KEY_BACKGROUND_DIM
				setTitle(R.string.background_dim)
				min = 0
				max = 90
				showSeekBarValue = true
				setDefaultValue(settings.backgroundDim)
				isIconSpaceReserved = false
			},
		)
		addChoice(screen, Backgrounds.KEY_ALL, getString(R.string.background_all), null)
		for (section in NavItem.entries) {
			addChoice(screen, Backgrounds.key(section), getString(section.title), section)
		}
		preferenceScreen = screen
		updateSummaries()
	}

	override fun onSaveInstanceState(outState: Bundle) {
		super.onSaveInstanceState(outState)
		outState.putString(STATE_PICKING, pickingKey)
	}

	private fun addChoice(screen: androidx.preference.PreferenceScreen, prefKey: String, name: String, section: NavItem?) {
		screen.addPreference(
			Preference(screen.context).apply {
				key = prefKey
				title = name
				isPersistent = false
				isIconSpaceReserved = false
				setOnPreferenceClickListener {
					showChoices(prefKey, name, section)
					true
				}
			},
		)
	}

	private fun choices(isSection: Boolean): List<Pair<String?, Int>> = buildList {
		if (isSection) add(BackgroundChoice.SAME_AS_ALL to R.string.background_same)
		add(BackgroundChoice.VISOR to R.string.background_visor)
		add(BackgroundChoice.DANCER to R.string.background_dancer)
		add(BackgroundChoice.CRIMSON to R.string.background_crimson)
		add(null to R.string.background_pick)
		add(BackgroundChoice.NONE to R.string.background_none)
	}

	private fun showChoices(key: String, name: String, section: NavItem?) {
		val choices = choices(section != null)
		MaterialAlertDialogBuilder(requireContext())
			.setTitle(name)
			.setItems(choices.map { getString(it.second) }.toTypedArray()) { _, which ->
				val choice = choices[which].first
				if (choice != null) {
					apply(key, choice)
				} else {
					pickingKey = key
					picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
				}
			}
			.setNegativeButton(android.R.string.cancel, null)
			.show()
	}

	private fun import(key: String, uri: Uri) {
		val context = requireContext().applicationContext
		viewLifecycleOwner.lifecycleScope.launch {
			// Copied into the app, as access to the picked picture does not last
			val name = runCatchingCancellable {
				val request = ImageRequest.Builder(context)
					.data(uri)
					.size(MAX_SIZE)
					.allowHardware(false)
					.build()
				val bitmap = checkNotNull(coil.execute(request).toBitmapOrNull())
				withContext(Dispatchers.IO) {
					val dir = Backgrounds.directory(context).apply { mkdirs() }
					val file = File(dir, "${key}_${System.currentTimeMillis()}.jpg")
					file.outputStream().use {
						check(bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 90, it))
					}
					file.name
				}
			}.getOrNull()
			if (name == null) {
				view?.let { Snackbar.make(it, R.string.background_failed, Snackbar.LENGTH_LONG).show() }
			} else {
				apply(key, BackgroundChoice.ofFile(name))
			}
		}
	}

	private fun apply(key: String, choice: String) {
		val old = settings.getBackground(key)?.let(BackgroundChoice::fileName)
		settings.setBackground(key, choice)
		if (old != null && old != BackgroundChoice.fileName(choice)) {
			File(Backgrounds.directory(requireContext()), old).delete()
		}
		updateSummaries()
	}

	private fun updateSummaries() {
		val all = settings.getBackground(Backgrounds.KEY_ALL)
		findPreference<Preference>(Backgrounds.KEY_ALL)?.summary = label(all ?: BackgroundChoice.VISOR)
		for (section in NavItem.entries) {
			val key = Backgrounds.key(section)
			val own = settings.getBackground(key)
			val shown = own ?: Backgrounds.defaultFor(section)?.takeIf { all == null } ?: BackgroundChoice.SAME_AS_ALL
			findPreference<Preference>(key)?.summary = label(shown)
		}
	}

	private fun label(choice: String): String = getString(
		if (BackgroundChoice.fileName(choice) != null) {
			R.string.background_own
		} else {
			choices(isSection = true).firstOrNull { it.first == choice }?.second ?: R.string.background_none
		},
	)
}
