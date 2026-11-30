package com.papic.vault.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Reactive bilingual CompositionLocal (Bahasa Indonesia / English).
 * Switching language in Settings or Welcome updates the entire UI immediately.
 */
val LocalIsEnglish = staticCompositionLocalOf { false }

@Composable
fun tr(id: String, en: String): String = if (LocalIsEnglish.current) en else id
