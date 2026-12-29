package org.koitharu.kotatsu.main.ui.protect

import android.content.Context
import java.io.File
import java.security.MessageDigest

/** Access key asked once per install. Only its hash is kept in the source. */
object PassKey {

	private const val SALT = "loki-passkey-v1:"
	private const val HASH = "a425f2be26621505a69cc102a440dd77f6099b9e366e87d2c72b5a737e49f2fd"

	// noBackupFilesDir keeps the unlocked state from being restored onto another device
	private fun marker(context: Context) = File(context.noBackupFilesDir, "passkey_ok")

	// Keeps the app open for this run if the marker cannot be written (full storage)
	private var grantedNow = false

	fun isGranted(context: Context): Boolean = grantedNow || marker(context).exists()

	fun tryGrant(context: Context, input: String): Boolean {
		val digest = MessageDigest.getInstance("SHA-256").digest((SALT + input).toByteArray())
		val ok = digest.joinToString("") { "%02x".format(it) } == HASH
		if (ok) {
			grantedNow = true
			runCatching { marker(context).createNewFile() }
		}
		return ok
	}
}
