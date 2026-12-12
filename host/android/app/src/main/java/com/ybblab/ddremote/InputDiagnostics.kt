// SPDX-FileCopyrightText: 2026 ybblab
// SPDX-License-Identifier: Apache-2.0

package com.ybblab.ddremote

import android.view.KeyEvent
import android.view.MotionEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject

/** Tracks the most recent Android input-injection SecurityException so the host UI can guide the owner. */
class InputDiagnostics(
    private val nowMs: () -> Long = System::currentTimeMillis,
) {
    data class Denial(
        val atMs: Long,
        val operation: String,
        val screenInteractive: Boolean,
    )

    private val _lastDenial = MutableStateFlow<Denial?>(null)
    val lastDenial: StateFlow<Denial?> = _lastDenial.asStateFlow()

    fun recordDenial(operation: String, screenInteractive: Boolean) {
        _lastDenial.value = Denial(nowMs(), operation, screenInteractive)
    }

    fun clear() {
        _lastDenial.value = null
    }

    companion object {
        /** Some successful commands can be no-ops or use an input path other than Android input injection. */
        internal fun confirmsInjection(command: JSONObject): Boolean = when (command.optString("op")) {
            "touch" -> command.optInt("action", -1) == MotionEvent.ACTION_DOWN
            "scroll" -> command.optDouble("dx", 0.0) != 0.0 || command.optDouble("dy", 0.0) != 0.0
            "key" -> command.optInt("key", KeyEvent.KEYCODE_HOME) != KeyEvent.KEYCODE_HOME
            "tap", "swipe", "keyev" -> true
            else -> false
        }
    }
}
