package org.koitharu.kotatsu.main.ui.protect

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import org.koitharu.kotatsu.R
import org.koitharu.kotatsu.core.util.ext.getParcelableExtraCompat

class PassKeyActivity : Activity() {

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
		val input = EditText(this).apply {
			id = android.R.id.edit // lets the typed text survive rotation
			imeOptions = EditorInfo.IME_ACTION_DONE
			hint = getString(R.string.passkey_hint)
			inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
		}
		val button = Button(this).apply {
			setText(R.string.passkey_unlock)
			setOnClickListener {
				if (PassKey.tryGrant(context, input.text.toString().trim())) {
					intent.getParcelableExtraCompat<Intent>(EXTRA_INTENT)?.let(::startActivity)
					finish()
				} else {
					input.error = getString(R.string.passkey_wrong)
				}
			}
		}
		input.setOnEditorActionListener { _, actionId, _ ->
			(actionId == EditorInfo.IME_ACTION_DONE).also { if (it) button.performClick() }
		}
		val padding = (32 * resources.displayMetrics.density).toInt()
		setContentView(
			LinearLayout(this).apply {
				orientation = LinearLayout.VERTICAL
				gravity = Gravity.CENTER
				setPadding(padding, padding, padding, padding)
				addView(input, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
				addView(button)
			},
		)
	}

	companion object {

		private const val EXTRA_INTENT = "src_intent"

		fun newIntent(context: Context, sourceIntent: Intent): Intent =
			Intent(context, PassKeyActivity::class.java).putExtra(EXTRA_INTENT, sourceIntent)
	}
}
