package com.papic.vault.core.designsystem

import androidx.compose.runtime.Composable

/**
 * Screenshots are allowed across the app; instead of blocking screenshots,
 * MainActivity detects screen capture events (Android 14+) and records them into the offline Activity Log.
 */
@Composable
fun SecureScreenEffect(enabled: Boolean = true) {
    // Intentionally no-op: screenshots are permitted and audited in Activity Log.
}
