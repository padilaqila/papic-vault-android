package com.papic.vault

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.MotionEvent
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import com.papic.vault.core.designsystem.LocalIsEnglish
import com.papic.vault.core.designsystem.PapicColors
import com.papic.vault.core.designsystem.PapicVaultTheme
import com.papic.vault.core.designsystem.RecentAppsPrivacyVeil
import com.papic.vault.core.session.VaultLockState
import com.papic.vault.feature.auth.UnlockScreen
import com.papic.vault.feature.onboarding.OnboardingScreen

class MainActivity : FragmentActivity() {

    private val sessionManager by lazy { (application as PapicVaultApplication).sessionManager }

    private val screenOffReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_SCREEN_OFF) {
                sessionManager.lockVault()
            }
        }
    }

    private val screenCaptureCallback: Any? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        Activity.ScreenCaptureCallback {
            sessionManager.logActivity(
                actionType = "SCREENSHOT",
                title = "Tangkapan Layar Diambil",
                detail = "Screenshot terdeteksi saat aplikasi PAPIC Vault aktif"
            )
        }
    } else null

    override fun onStart() {
        super.onStart()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE && screenCaptureCallback != null) {
            runCatching {
                registerScreenCaptureCallback(mainExecutor, screenCaptureCallback as Activity.ScreenCaptureCallback)
            }
        }
    }

    override fun onStop() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE && screenCaptureCallback != null) {
            runCatching {
                unregisterScreenCaptureCallback(screenCaptureCallback as Activity.ScreenCaptureCallback)
            }
        }
        super.onStop()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()

        // Selective FLAG_SECURE is now managed per-screen via SecureScreenEffect
        // so normal screens allow screenshots while PIN, Recovery Phrase & Credential Detail stay protected.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        super.onCreate(savedInstanceState)

        registerReceiver(screenOffReceiver, IntentFilter(Intent.ACTION_SCREEN_OFF))

        setContent {
            val headerState by sessionManager.headerState.collectAsState()
            val isLight = headerState.isLightTheme

            val isEnglish = headerState.languageCode == "en"

            LaunchedEffect(isLight) {
                val barStyle = if (isLight) {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                } else {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }

            CompositionLocalProvider(LocalIsEnglish provides isEnglish) {
                PapicVaultTheme(isLightTheme = isLight) {
                val lockState by sessionManager.lockState.collectAsState()
                val veilVisible by sessionManager.isPrivacyVeilVisible.collectAsState()

                Box(modifier = Modifier.fillMaxSize()) {
                    when (val state = lockState) {
                        VaultLockState.Loading -> {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(PapicColors.BackgroundPrimary)
                            ) {
                                CircularProgressIndicator(color = PapicColors.AccentPrimary)
                            }
                        }

                        VaultLockState.OnboardingRequired -> {
                            OnboardingScreen(
                                sessionManager = sessionManager,
                                activity = this@MainActivity
                            )
                        }

                        VaultLockState.Locked -> {
                            UnlockScreen(
                                sessionManager = sessionManager,
                                activity = this@MainActivity
                            )
                        }

                        is VaultLockState.Unlocked -> {
                            PapicMainShell(
                                sessionManager = sessionManager,
                                activeProfileId = state.activeProfileId,
                                activity = this@MainActivity
                            )
                        }
                    }

                    if (veilVisible) {
                        RecentAppsPrivacyVeil()
                    }
                }
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        sessionManager.setPrivacyVeil(true)
    }

    override fun onResume() {
        super.onResume()
        sessionManager.setPrivacyVeil(false)
        sessionManager.onUserInteraction()
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(screenOffReceiver) }
        super.onDestroy()
    }

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        sessionManager.onUserInteraction()
        return super.dispatchTouchEvent(ev)
    }
}
