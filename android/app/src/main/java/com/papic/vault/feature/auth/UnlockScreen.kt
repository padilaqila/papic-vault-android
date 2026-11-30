package com.papic.vault.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.papic.vault.core.crypto.VaultCryptoEngine
import com.papic.vault.core.designsystem.HeroGlowVariant
import com.papic.vault.core.designsystem.PapicCard
import com.papic.vault.core.designsystem.PapicColors
import com.papic.vault.core.designsystem.PapicHeroBackground
import com.papic.vault.core.designsystem.PapicLogoBadge
import com.papic.vault.core.designsystem.PapicPrimaryButton
import com.papic.vault.core.designsystem.PapicRadius
import com.papic.vault.core.designsystem.PapicSpacing
import com.papic.vault.core.designsystem.PapicTextField
import com.papic.vault.core.designsystem.PapicType
import com.papic.vault.core.designsystem.PinIndicatorDots
import com.papic.vault.core.designsystem.PinKeypad
import com.papic.vault.core.designsystem.RecoveryPhraseInputGrid
import com.papic.vault.core.designsystem.SecureScreenEffect
import com.papic.vault.core.session.VaultSessionManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun UnlockScreen(
    sessionManager: VaultSessionManager,
    activity: FragmentActivity
) {
    val headerState by sessionManager.headerState.collectAsState()
    val scope = rememberCoroutineScope()

    // Protect PIN entry & Forgot-PIN recovery from screenshots
    SecureScreenEffect(enabled = true)

    var pin by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isUnlocking by remember { mutableStateOf(false) }
    var remainingCooldownMs by remember { mutableLongStateOf(headerState.remainingCooldownMs()) }
    var showRecoveryDialog by remember { mutableStateOf(false) }

    val canUseBiometric = headerState.bioEnabled &&
        headerState.bioWrappedDekB64.isNotEmpty() &&
        remainingCooldownMs == 0L &&
        BiometricHelper.isStrongBiometricAvailable(activity)

    // Tick cooldown timer live
    LaunchedEffect(headerState.cooldownUntilElapsedMs, headerState.cooldownUntilEpochMs) {
        while (true) {
            val rem = headerState.remainingCooldownMs()
            remainingCooldownMs = rem
            if (rem <= 0L) break
            delay(1000L)
        }
    }

    fun triggerBiometric() {
        if (!canUseBiometric) return
        BiometricHelper.promptUnlockBiometric(
            activity = activity,
            bioWrappedDekB64 = headerState.bioWrappedDekB64,
            onSuccess = { cipher ->
                isUnlocking = true
                scope.launch {
                    val res = sessionManager.unlockWithBiometricCipher(cipher)
                    isUnlocking = false
                    res.onFailure { errorMsg = "Biometrik gagal membuka brankas. Gunakan PIN 6-digit." }
                }
            },
            onKeyInvalidated = {
                scope.launch { sessionManager.disableBiometrics() }
                errorMsg = "Data biometrik perangkat berubah. Masuk dengan PIN lalu aktifkan ulang biometrik di Pengaturan."
            },
            onError = { msg -> errorMsg = msg }
        )
    }

    // Auto-trigger biometric once on lock screen entry
    LaunchedEffect(canUseBiometric) {
        if (canUseBiometric) {
            delay(250L)
            triggerBiometric()
        }
    }

    PapicHeroBackground(variant = HeroGlowVariant.STRONG) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = PapicSpacing.S5, vertical = PapicSpacing.S6)
        ) {
            // Top Vault Emblem + Status
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 24.dp)) {
                PapicLogoBadge(boxSize = 68.dp, logoSize = 38.dp)
                Spacer(Modifier.height(16.dp))
                Text("PAPIC Vault", style = PapicType.HeadingLarge)
                Spacer(Modifier.height(4.dp))
                Text(
                    if (remainingCooldownMs > 0L) "Brankas dalam jeda keamanan" else "Masukkan PIN 6-digit untuk membuka",
                    style = PapicType.BodyMedium
                )
                Spacer(Modifier.height(28.dp))

                PinIndicatorDots(
                    enteredCount = pin.length,
                    isError = errorMsg != null
                )

                if (remainingCooldownMs > 0L) {
                    Spacer(Modifier.height(16.dp))
                    val sec = ((remainingCooldownMs / 1000L) + 1L)
                    val formatted = "%02d:%02d".format(sec / 60, sec % 60)
                    PapicCard(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = PapicColors.WarningMain, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "Terlalu banyak percobaan gagal. Coba lagi dalam $formatted",
                                style = PapicType.BodySmall.copy(color = PapicColors.WarningOnContainer)
                            )
                        }
                    }
                } else if (errorMsg != null) {
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = errorMsg!!,
                        style = PapicType.BodySmall.copy(color = PapicColors.ErrorOnContainer),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Keypad + Recovery Trigger
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                PinKeypad(
                    enabled = !isUnlocking && remainingCooldownMs == 0L,
                    showBiometric = canUseBiometric,
                    onBiometricClick = { triggerBiometric() },
                    onDigit = { d ->
                        errorMsg = null
                        if (pin.length < 6) {
                            pin += d
                            if (pin.length == 6) {
                                val attempt = pin
                                isUnlocking = true
                                scope.launch {
                                    val res = sessionManager.unlockWithPin(attempt)
                                    isUnlocking = false
                                    if (res.isFailure) {
                                        errorMsg = res.exceptionOrNull()?.message ?: "PIN salah."
                                        pin = ""
                                    }
                                }
                            }
                        }
                    },
                    onBackspace = { if (pin.isNotEmpty()) pin = pin.dropLast(1) }
                )

                Spacer(Modifier.height(12.dp))
                TextButton(onClick = { showRecoveryDialog = true }) {
                    Icon(Icons.Rounded.Key, contentDescription = null, tint = PapicColors.TextLink, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Lupa PIN? Pulihkan dengan 12 Kata", color = PapicColors.TextLink, style = PapicType.LabelLarge)
                }
            }
        }
    }

    if (showRecoveryDialog) {
        ForgotPinRecoveryDialog(
            sessionManager = sessionManager,
            onDismiss = { showRecoveryDialog = false }
        )
    }
}

@Composable
private fun ForgotPinRecoveryDialog(
    sessionManager: VaultSessionManager,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var words by remember { mutableStateOf(List(12) { "" }) }
    var newPin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        containerColor = PapicColors.SurfaceModal,
        shape = PapicRadius.Xl,
        title = { Text("Pulihkan Akses Brankas", style = PapicType.HeadingSmall) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text(
                    "Masukkan 12 kata Recovery Phrase Anda pada kotak masing-masing dan tentukan PIN 6-digit baru.",
                    style = PapicType.BodySmall
                )
                RecoveryPhraseInputGrid(
                    words = words,
                    onWordsChanged = { words = it; error = null },
                    isKnownWord = { sessionManager.bip39.isKnownWord(it) }
                )
                PapicTextField(
                    value = newPin,
                    onValueChange = { v -> newPin = v.filter { it.isDigit() }.take(6); error = null },
                    label = "PIN 6-Digit Baru",
                    placeholder = "••••••",
                    isSecret = true,
                    useMonospace = true
                )
                if (error != null) {
                    Text(error!!, style = PapicType.BodySmall.copy(color = PapicColors.ErrorOnContainer))
                }
            }
        },
        confirmButton = {
            PapicPrimaryButton(
                text = "Pulihkan & Buka",
                loading = busy,
                enabled = words.all { it.isNotBlank() } && newPin.length == 6,
                onClick = {
                    if (VaultCryptoEngine.isWeakPin(newPin)) {
                        error = "PIN baru harus 6 digit dan tidak boleh pola mudah ditebak."
                        return@PapicPrimaryButton
                    }
                    busy = true
                    scope.launch {
                        val res = sessionManager.recoverWithPhraseAndSetNewPin(words, newPin)
                        busy = false
                        res.onSuccess { onDismiss() }
                            .onFailure { error = it.message ?: "Recovery Phrase tidak cocok." }
                    }
                }
            )
        },
        dismissButton = {
            TextButton(onClick = { if (!busy) onDismiss() }) {
                Text("Batal", color = PapicColors.TextSecondary)
            }
        }
    )
}

/**
 * Reusable Re-Authentication Dialog for Tier-1 Critical secrets, Backup, and destructive actions.
 */
@Composable
fun ReauthPinDialog(
    title: String,
    subtitle: String,
    sessionManager: VaultSessionManager,
    onDismiss: () -> Unit,
    onAuthenticated: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var checking by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!checking) onDismiss() },
        containerColor = PapicColors.SurfaceModal,
        shape = PapicRadius.Xl,
        title = { Text(title, style = PapicType.HeadingSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(subtitle, style = PapicType.BodySmall)
                PapicTextField(
                    value = pin,
                    onValueChange = { v -> pin = v.filter { it.isDigit() }.take(6); error = null },
                    label = "PIN Brankas (6 Digit)",
                    placeholder = "••••••",
                    isSecret = true,
                    useMonospace = true
                )
                if (error != null) {
                    Text(error!!, style = PapicType.BodySmall.copy(color = PapicColors.ErrorOnContainer))
                }
            }
        },
        confirmButton = {
            PapicPrimaryButton(
                text = "Verifikasi",
                loading = checking,
                enabled = pin.length == 6,
                onClick = {
                    checking = true
                    scope.launch {
                        val ok = sessionManager.verifyPinForReauth(pin)
                        checking = false
                        if (ok) {
                            onAuthenticated()
                        } else {
                            error = "PIN salah."
                            pin = ""
                        }
                    }
                }
            )
        },
        dismissButton = {
            TextButton(onClick = { if (!checking) onDismiss() }) {
                Text("Batal", color = PapicColors.TextSecondary)
            }
        }
    )
}
