package com.papic.vault.feature.onboarding

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.papic.vault.core.backup.DecryptedBackupPreview
import com.papic.vault.core.crypto.VaultCryptoEngine
import com.papic.vault.core.designsystem.HeroGlowVariant
import com.papic.vault.core.designsystem.PapicCard
import com.papic.vault.core.designsystem.PapicColors
import com.papic.vault.core.designsystem.PapicGlassIconButton
import com.papic.vault.core.designsystem.PapicHeroBackground
import com.papic.vault.core.designsystem.PapicLogoMark
import com.papic.vault.core.designsystem.PapicPrimaryButton
import com.papic.vault.core.designsystem.PapicRadius
import com.papic.vault.core.designsystem.PapicSecondaryButton
import com.papic.vault.core.designsystem.PapicSpacing
import com.papic.vault.core.designsystem.PapicStatusChip
import com.papic.vault.core.designsystem.PapicTextField
import com.papic.vault.core.designsystem.PapicType
import com.papic.vault.core.designsystem.PinIndicatorDots
import com.papic.vault.core.designsystem.PinKeypad
import com.papic.vault.core.designsystem.RecoveryPhraseInputGrid
import com.papic.vault.core.designsystem.SecureScreenEffect
import com.papic.vault.core.designsystem.tr
import com.papic.vault.core.session.VaultSessionManager
import kotlinx.coroutines.launch

private enum class OnboardingStep(val order: Int) {
    WELCOME(0),
    SECURITY_PLEDGE(1),
    PROFILE_NAME(2),
    PIN_CREATE(3),
    PIN_CONFIRM(4),
    RECOVERY_DISPLAY(5),
    RECOVERY_VERIFY(6),
    RESTORE_PICK_FILE(2),
    RESTORE_SET_PIN(3)
}

@Composable
fun OnboardingScreen(
    sessionManager: VaultSessionManager,
    activity: FragmentActivity
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val headerState by sessionManager.headerState.collectAsState()

    var step by remember { mutableStateOf(OnboardingStep.WELCOME) }
    var isRestorePath by remember { mutableStateOf(false) }

    var securityAgreed by remember { mutableStateOf(false) }
    var primaryProfileName by remember { mutableStateOf("Saya") }
    var firstPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }

    var recoveryWords by remember { mutableStateOf<List<String>>(emptyList()) }
    var phraseRevealed by remember { mutableStateOf(false) }
    var quizIndices by remember { mutableStateOf<List<Int>>(emptyList()) }
    val quizInputs = remember { mutableStateListOf("", "", "") }
    var verifyError by remember { mutableStateOf<String?>(null) }
    var isBusy by remember { mutableStateOf(false) }

    var restoreUri by remember { mutableStateOf<Uri?>(null) }
    var restoreWords by remember { mutableStateOf(List(12) { "" }) }
    var restorePreview by remember { mutableStateOf<DecryptedBackupPreview?>(null) }
    var restoreError by remember { mutableStateOf<String?>(null) }
    var copiedNotice by remember { mutableStateOf(false) }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            restoreUri = uri
            restoreError = null
        }
    }

    fun navigateStepBack() {
        pinError = null
        verifyError = null
        restoreError = null
        step = when (step) {
            OnboardingStep.SECURITY_PLEDGE -> OnboardingStep.WELCOME
            OnboardingStep.PROFILE_NAME -> OnboardingStep.SECURITY_PLEDGE
            OnboardingStep.PIN_CREATE -> OnboardingStep.PROFILE_NAME
            OnboardingStep.PIN_CONFIRM -> {
                confirmPin = ""
                OnboardingStep.PIN_CREATE
            }
            OnboardingStep.RECOVERY_DISPLAY -> OnboardingStep.PIN_CREATE
            OnboardingStep.RECOVERY_VERIFY -> OnboardingStep.RECOVERY_DISPLAY
            OnboardingStep.RESTORE_PICK_FILE -> OnboardingStep.SECURITY_PLEDGE
            OnboardingStep.RESTORE_SET_PIN -> OnboardingStep.RESTORE_PICK_FILE
            OnboardingStep.WELCOME -> OnboardingStep.WELCOME
        }
    }

    BackHandler(enabled = step != OnboardingStep.WELCOME) {
        navigateStepBack()
    }

    val glowVariant = when (step) {
        OnboardingStep.WELCOME -> HeroGlowVariant.STRONG
        OnboardingStep.RECOVERY_DISPLAY, OnboardingStep.RECOVERY_VERIFY -> HeroGlowVariant.SUBTLE
        else -> HeroGlowVariant.MEDIUM
    }

    val progressFraction by animateFloatAsState(
        targetValue = when {
            step == OnboardingStep.WELCOME -> 0f
            isRestorePath -> step.order / 3f
            else -> step.order / 6f
        }.coerceIn(0f, 1f),
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "setupProgress"
    )

    SecureScreenEffect(enabled = false)

    PapicHeroBackground(variant = glowVariant) {
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp)
                    .padding(horizontal = PapicSpacing.S5, vertical = PapicSpacing.S4)
            ) {
                // Sleek Top Progress & Back Bar on sub-steps
                if (step != OnboardingStep.WELCOME) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        PapicGlassIconButton(
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali",
                            onClick = { navigateStepBack() }
                        )
                        Spacer(Modifier.width(14.dp))
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(PapicRadius.Pill)
                                .background(PapicColors.SurfaceCardStrong)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progressFraction)
                                    .height(4.dp)
                                    .clip(PapicRadius.Pill)
                                    .background(PapicColors.InteractiveFocus)
                            )
                        }
                    }
                    Spacer(Modifier.height(22.dp))
                }

                // Luxury Fluid Motion Transition Between Steps
                AnimatedContent(
                    targetState = step,
                    transitionSpec = {
                        val forward = targetState.order >= initialState.order
                        val slideIn = slideInHorizontally(tween(340, easing = FastOutSlowInEasing)) { w ->
                            if (forward) w / 4 else -w / 4
                        }
                        val slideOut = slideOutHorizontally(tween(260, easing = FastOutSlowInEasing)) { w ->
                            if (forward) -w / 5 else w / 5
                        }
                        (slideIn + fadeIn(tween(340)) + scaleIn(tween(340), initialScale = 0.97f)) togetherWith
                            (slideOut + fadeOut(tween(220)))
                    },
                    label = "onboardingStepTransition",
                    modifier = Modifier.weight(1f)
                ) { currentStep ->
                    when (currentStep) {
                        OnboardingStep.WELCOME -> {
                            WelcomeStepContent(
                                currentLang = headerState.languageCode,
                                onSelectLang = { code -> scope.launch { sessionManager.headerStore.setLanguageCode(code) } },
                                onStartNew = {
                                    isRestorePath = false
                                    step = OnboardingStep.SECURITY_PLEDGE
                                },
                                onStartRestore = {
                                    isRestorePath = true
                                    step = OnboardingStep.SECURITY_PLEDGE
                                }
                            )
                        }

                        OnboardingStep.SECURITY_PLEDGE -> {
                            Column(
                                verticalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                    Text(tr("Prinsip Keamanan", "Security Principles"), style = PapicType.DisplayMedium)
                                    Text(
                                        tr("Tiga hal penting sebelum Anda memulai:", "Three key things before you begin:"),
                                        style = PapicType.BodyMedium
                                    )
                                    Spacer(Modifier.height(4.dp))

                                    SecurityHighlightRow(
                                        icon = Icons.Outlined.Shield,
                                        title = tr("Terenkripsi di Perangkat", "Encrypted On-Device"),
                                        desc = tr("Data dikunci lokal dengan AES-256 dan Android Keystore.", "All data stays locked locally with AES-256 and Android Keystore.")
                                    )
                                    SecurityHighlightRow(
                                        icon = Icons.Outlined.Key,
                                        title = tr("12 Kata Pemulihan", "12-Word Recovery Key"),
                                        desc = tr("Hanya Anda pemegang kunci. Kehilangan kunci & cadangan berarti data tidak dapat dipulihkan.", "Only you hold the key. Losing both the key and backup means data cannot be recovered.")
                                    )
                                    SecurityHighlightRow(
                                        icon = Icons.Outlined.Backup,
                                        title = tr("Cadangan Berkala", "Regular Backups"),
                                        desc = tr("Buat berkas .pvault secara rutin agar aman jika perangkat hilang atau rusak.", "Export encrypted .pvault backups regularly to protect against device loss.")
                                    )

                                    Spacer(Modifier.height(4.dp))
                                    PapicCard(
                                        strong = securityAgreed,
                                        onClick = { securityAgreed = !securityAgreed },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Checkbox(
                                                checked = securityAgreed,
                                                onCheckedChange = { securityAgreed = it },
                                                colors = CheckboxDefaults.colors(
                                                    checkedColor = PapicColors.InteractiveFocus,
                                                    checkmarkColor = Color.White,
                                                    uncheckedColor = PapicColors.BorderStrong
                                                )
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                tr(
                                                    "Saya memahami dan siap menjaga PIN, 12 kata pemulihan, serta cadangan saya.",
                                                    "I understand and agree to safeguard my PIN, 12-word recovery phrase, and backups."
                                                ),
                                                style = PapicType.BodySmall.copy(color = PapicColors.TextPrimary)
                                            )
                                        }
                                    }
                                }

                                PapicPrimaryButton(
                                    text = tr("Lanjutkan", "Continue"),
                                    enabled = securityAgreed,
                                    onClick = {
                                        step = if (isRestorePath) OnboardingStep.RESTORE_PICK_FILE else OnboardingStep.PROFILE_NAME
                                    },
                                    modifier = Modifier.padding(top = 20.dp)
                                )
                            }
                        }

                        OnboardingStep.PROFILE_NAME -> {
                            Column(
                                verticalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Column {
                                    Text("Siapa Pemilik Brankas?", style = PapicType.DisplayMedium)
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        "Profil anggota keluarga lain bisa ditambahkan kapan saja dari Beranda.",
                                        style = PapicType.BodyMedium
                                    )
                                    Spacer(Modifier.height(28.dp))
                                    PapicTextField(
                                        value = primaryProfileName,
                                        onValueChange = { if (it.length <= 40) primaryProfileName = it },
                                        label = "Nama Profil Utama",
                                        placeholder = "Saya, Rahmat, Ayah..."
                                    )
                                }
                                PapicPrimaryButton(
                                    text = "Buat PIN",
                                    enabled = primaryProfileName.trim().isNotEmpty(),
                                    onClick = {
                                        firstPin = ""
                                        confirmPin = ""
                                        pinError = null
                                        step = OnboardingStep.PIN_CREATE
                                    }
                                )
                            }
                        }

                        OnboardingStep.PIN_CREATE -> {
                            Column(
                                verticalArrangement = Arrangement.SpaceBetween,
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Buat PIN 6-Digit", style = PapicType.HeadingLarge)
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        "Gunakan kombinasi yang mudah diingat namun sulit ditebak.",
                                        style = PapicType.BodyMedium,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(Modifier.height(32.dp))
                                    PinIndicatorDots(enteredCount = firstPin.length, isError = pinError != null)
                                    if (pinError != null) {
                                        Spacer(Modifier.height(12.dp))
                                        Text(pinError!!, style = PapicType.BodySmall.copy(color = PapicColors.ErrorOnContainer), textAlign = TextAlign.Center)
                                    }
                                }

                                PinKeypad(
                                    onDigit = { d ->
                                        pinError = null
                                        if (firstPin.length < 6) {
                                            firstPin += d
                                            if (firstPin.length == 6) {
                                                if (VaultCryptoEngine.isWeakPin(firstPin)) {
                                                    pinError = "PIN terlalu mudah ditebak."
                                                    firstPin = ""
                                                } else {
                                                    confirmPin = ""
                                                    step = OnboardingStep.PIN_CONFIRM
                                                }
                                            }
                                        }
                                    },
                                    onBackspace = { if (firstPin.isNotEmpty()) firstPin = firstPin.dropLast(1) }
                                )
                            }
                        }

                        OnboardingStep.PIN_CONFIRM -> {
                            Column(
                                verticalArrangement = Arrangement.SpaceBetween,
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Konfirmasi PIN", style = PapicType.HeadingLarge)
                                    Spacer(Modifier.height(8.dp))
                                    Text("Masukkan kembali 6 digit PIN Anda.", style = PapicType.BodyMedium)
                                    Spacer(Modifier.height(32.dp))
                                    PinIndicatorDots(enteredCount = confirmPin.length, isError = pinError != null)
                                    if (pinError != null) {
                                        Spacer(Modifier.height(12.dp))
                                        Text(pinError!!, style = PapicType.BodySmall.copy(color = PapicColors.ErrorOnContainer))
                                    }
                                }

                                PinKeypad(
                                    onDigit = { d ->
                                        pinError = null
                                        if (confirmPin.length < 6) {
                                            confirmPin += d
                                            if (confirmPin.length == 6) {
                                                if (confirmPin != firstPin) {
                                                    pinError = "PIN tidak cocok. Coba lagi."
                                                    confirmPin = ""
                                                } else {
                                                    recoveryWords = sessionManager.bip39.generate12Words()
                                                    phraseRevealed = false
                                                    copiedNotice = false
                                                    step = OnboardingStep.RECOVERY_DISPLAY
                                                }
                                            }
                                        }
                                    },
                                    onBackspace = { if (confirmPin.isNotEmpty()) confirmPin = confirmPin.dropLast(1) }
                                )
                            }
                        }

                        OnboardingStep.RECOVERY_DISPLAY -> {
                            Column(
                                verticalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Column {
                                    Text("Kunci Pemulihan 12 Kata", style = PapicType.HeadingLarge)
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        "Simpan urutan 12 kata ini di tempat aman untuk memulihkan brankas.",
                                        style = PapicType.BodyMedium
                                    )
                                    Spacer(Modifier.height(18.dp))

                                    AnimatedContent(
                                        targetState = phraseRevealed,
                                        label = "phraseRevealAnim"
                                    ) { revealed ->
                                        if (!revealed) {
                                            PapicCard(
                                                strong = true,
                                                onClick = { phraseRevealed = true },
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = 42.dp)
                                                ) {
                                                    Icon(Icons.Outlined.Visibility, contentDescription = null, tint = PapicColors.InteractiveFocus, modifier = Modifier.size(34.dp))
                                                    Spacer(Modifier.height(12.dp))
                                                    Text("Ketuk untuk Menampilkan", style = PapicType.Subheading)
                                                    Spacer(Modifier.height(4.dp))
                                                    Text("Pastikan layar tidak terlihat orang lain", style = PapicType.BodySmall)
                                                }
                                            }
                                        } else {
                                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                for (row in 0 until 6) {
                                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                                        for (col in 0 until 2) {
                                                            val idx = row * 2 + col
                                                            val word = recoveryWords.getOrElse(idx) { "" }
                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                modifier = Modifier
                                                                    .weight(1f)
                                                                    .clip(PapicRadius.Md)
                                                                    .background(PapicColors.SurfaceCard)
                                                                    .border(1.dp, PapicColors.BorderSubtle, PapicRadius.Md)
                                                                    .padding(horizontal = 12.dp, vertical = 12.dp)
                                                            ) {
                                                                Text(
                                                                    text = "%02d".format(idx + 1),
                                                                    style = PapicType.LabelSmall.copy(color = PapicColors.TextTertiary)
                                                                )
                                                                Spacer(Modifier.width(10.dp))
                                                                Text(text = word, style = PapicType.Mono)
                                                            }
                                                        }
                                                    }
                                                }
                                                Spacer(Modifier.height(4.dp))
                                                PapicSecondaryButton(
                                                    text = if (copiedNotice) "Tersalin ✓" else "Salin 12 Kata",
                                                    icon = Icons.Outlined.ContentCopy,
                                                    onClick = {
                                                        sessionManager.copySensitiveToClipboard("Recovery Phrase", recoveryWords.joinToString(" "))
                                                        copiedNotice = true
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }

                                PapicPrimaryButton(
                                    text = "Sudah Saya Catat",
                                    enabled = phraseRevealed,
                                    onClick = {
                                        quizIndices = (0 until 12).shuffled().take(3).sorted()
                                        for (i in 0 until 3) quizInputs[i] = ""
                                        verifyError = null
                                        step = OnboardingStep.RECOVERY_VERIFY
                                    },
                                    modifier = Modifier.padding(top = 20.dp)
                                )
                            }
                        }

                        OnboardingStep.RECOVERY_VERIFY -> {
                            Column(
                                verticalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Column {
                                    Text("Verifikasi Cepat", style = PapicType.HeadingLarge)
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        "Masukkan 3 kata sesuai nomor urut catatan Anda.",
                                        style = PapicType.BodyMedium
                                    )
                                    Spacer(Modifier.height(22.dp))

                                    quizIndices.forEachIndexed { pos, wordIdx ->
                                        PapicTextField(
                                            value = quizInputs[pos],
                                            onValueChange = {
                                                quizInputs[pos] = it.trim().lowercase()
                                                verifyError = null
                                            },
                                            label = "Kata ke-${wordIdx + 1}",
                                            placeholder = "Ketik kata #${wordIdx + 1}",
                                            useMonospace = true,
                                            modifier = Modifier.padding(bottom = 14.dp)
                                        )
                                    }

                                    if (verifyError != null) {
                                        Text(verifyError!!, style = PapicType.BodySmall.copy(color = PapicColors.ErrorOnContainer))
                                    }
                                }

                                PapicPrimaryButton(
                                    text = "Selesai & Buka Brankas",
                                    loading = isBusy,
                                    enabled = quizInputs.all { it.isNotBlank() },
                                    onClick = {
                                        val allMatch = quizIndices.mapIndexed { pos, wordIdx ->
                                            quizInputs[pos].trim().lowercase() == recoveryWords[wordIdx]
                                        }.all { it }

                                        if (!allMatch) {
                                            verifyError = "Ada kata yang belum sesuai. Periksa kembali catatan Anda."
                                        } else {
                                            isBusy = true
                                            scope.launch {
                                                val res = sessionManager.initializeNewVault(
                                                    primaryProfileName = primaryProfileName,
                                                    pin = firstPin,
                                                    recoveryWords = recoveryWords
                                                )
                                                isBusy = false
                                                if (res.isSuccess) {
                                                    recoveryWords = emptyList()
                                                } else {
                                                    verifyError = res.exceptionOrNull()?.message ?: "Gagal membuat brankas."
                                                }
                                            }
                                        }
                                    },
                                    modifier = Modifier.padding(top = 16.dp)
                                )
                            }
                        }

                        OnboardingStep.RESTORE_PICK_FILE -> {
                            Column(
                                verticalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Column {
                                    Text("Pulihkan Cadangan", style = PapicType.HeadingLarge)
                                    Spacer(Modifier.height(6.dp))
                                    Text("Pilih berkas .pvault dan masukkan 12 kata pemulihan Anda.", style = PapicType.BodyMedium)
                                    Spacer(Modifier.height(16.dp))

                                    PapicSecondaryButton(
                                        text = if (restoreUri != null) "Berkas .pvault Dipilih ✓" else "Pilih Berkas (.pvault)",
                                        icon = if (restoreUri != null) Icons.Outlined.CheckCircle else Icons.Outlined.Restore,
                                        onClick = { filePicker.launch(arrayOf("*/*")) }
                                    )
                                    Spacer(Modifier.height(16.dp))

                                    RecoveryPhraseInputGrid(
                                        words = restoreWords,
                                        onWordsChanged = {
                                            restoreWords = it
                                            restoreError = null
                                        },
                                        isKnownWord = { sessionManager.bip39.isKnownWord(it) }
                                    )

                                    if (restoreError != null) {
                                        Spacer(Modifier.height(10.dp))
                                        Text(restoreError!!, style = PapicType.BodySmall.copy(color = PapicColors.ErrorOnContainer))
                                    }
                                }

                                PapicPrimaryButton(
                                    text = "Buka Cadangan",
                                    loading = isBusy,
                                    enabled = restoreUri != null && restoreWords.all { it.isNotBlank() },
                                    onClick = {
                                        val uri = restoreUri ?: return@PapicPrimaryButton
                                        isBusy = true
                                        restoreError = null
                                        scope.launch {
                                            val stream = context.contentResolver.openInputStream(uri)
                                            if (stream == null) {
                                                isBusy = false
                                                restoreError = "Gagal membaca berkas."
                                                return@launch
                                            }
                                            val res = sessionManager.decryptBackupPreview(stream, restoreWords)
                                            isBusy = false
                                            res.onSuccess { preview ->
                                                restorePreview = preview
                                                firstPin = ""
                                                pinError = null
                                                step = OnboardingStep.RESTORE_SET_PIN
                                            }.onFailure { err ->
                                                restoreError = err.message ?: "Gagal membuka cadangan."
                                            }
                                        }
                                    },
                                    modifier = Modifier.padding(top = 20.dp)
                                )
                            }
                        }

                        OnboardingStep.RESTORE_SET_PIN -> {
                            val preview = restorePreview
                            Column(
                                verticalArrangement = Arrangement.SpaceBetween,
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    PapicStatusChip(
                                        label = "${preview?.payload?.profiles?.size ?: 0} Profil · ${preview?.payload?.credentials?.size ?: 0} Kredensial",
                                        dotColor = PapicColors.SuccessMain,
                                        containerColor = PapicColors.SuccessContainer,
                                        textColor = PapicColors.SuccessOnContainer
                                    )
                                    Spacer(Modifier.height(16.dp))
                                    Text("Buat PIN Baru", style = PapicType.HeadingLarge, textAlign = TextAlign.Center)
                                    Spacer(Modifier.height(24.dp))
                                    PinIndicatorDots(enteredCount = firstPin.length, isError = pinError != null)
                                    if (pinError != null) {
                                        Spacer(Modifier.height(10.dp))
                                        Text(pinError!!, style = PapicType.BodySmall.copy(color = PapicColors.ErrorOnContainer))
                                    }
                                }

                                PinKeypad(
                                    enabled = !isBusy,
                                    onDigit = { d ->
                                        pinError = null
                                        if (firstPin.length < 6) {
                                            firstPin += d
                                            if (firstPin.length == 6 && preview != null) {
                                                if (VaultCryptoEngine.isWeakPin(firstPin)) {
                                                    pinError = "PIN terlalu lemah."
                                                    firstPin = ""
                                                } else {
                                                    isBusy = true
                                                    scope.launch {
                                                        val res = sessionManager.restoreFreshFromBackup(preview, firstPin)
                                                        isBusy = false
                                                        res.onFailure {
                                                            pinError = it.message ?: "Gagal memulihkan brankas."
                                                            firstPin = ""
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    onBackspace = { if (firstPin.isNotEmpty()) firstPin = firstPin.dropLast(1) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomeStepContent(
    currentLang: String,
    onSelectLang: (String) -> Unit,
    onStartNew: () -> Unit,
    onStartRestore: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "welcomeLuxuryMotion")
    val pulseScale by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "haloPulse"
    )
    val floatY by infinite.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logoFloat"
    )

    val haloColor = PapicColors.InteractiveFocus

    Column(
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 12.dp)
    ) {
        // Sleek ID | EN language switcher pill at top-right
        Row(
            horizontalArrangement = Arrangement.End,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .clip(PapicRadius.Pill)
                    .background(PapicColors.SurfaceCard)
                    .border(1.dp, PapicColors.BorderSubtle, PapicRadius.Pill)
                    .padding(3.dp)
            ) {
                listOf("id" to "ID", "en" to "EN").forEach { (code, label) ->
                    val active = currentLang == code
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(PapicRadius.Pill)
                            .background(if (active) PapicColors.SurfaceInverse else Color.Transparent)
                            .clickable { onSelectLang(code) }
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = label,
                            style = PapicType.LabelSmall.copy(
                                color = if (active) PapicColors.TextOnInverse else PapicColors.TextSecondary
                            )
                        )
                    }
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(160.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = pulseScale
                            scaleY = pulseScale
                        }
                ) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(haloColor.copy(alpha = 0.24f), Color.Transparent)
                        )
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(84.dp)
                        .graphicsLayer { translationY = floatY }
                ) {
                    PapicLogoMark(size = 64.dp)
                }
            }

            Spacer(Modifier.height(24.dp))
            Text(
                text = "PAPIC Vault",
                style = PapicType.DisplayLarge,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = tr(
                    "Brankas pribadi & keluarga\nterenkripsi penuh di perangkat Anda.",
                    "Private personal & family vault\nfully encrypted on your device."
                ),
                style = PapicType.BodyLarge.copy(color = PapicColors.TextSecondary),
                textAlign = TextAlign.Center
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            PapicPrimaryButton(
                text = tr("Mulai", "Get Started"),
                icon = Icons.Outlined.Lock,
                onClick = onStartNew
            )
            PapicSecondaryButton(
                text = tr("Pulihkan Cadangan (.pvault)", "Restore Backup (.pvault)"),
                icon = Icons.Outlined.Restore,
                onClick = onStartRestore
            )
        }
    }
}

@Composable
private fun SecurityHighlightRow(
    icon: ImageVector,
    title: String,
    desc: String
) {
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(PapicColors.SurfaceCard)
                .border(1.dp, PapicColors.BorderSubtle, CircleShape)
        ) {
            Icon(icon, contentDescription = null, tint = PapicColors.InteractiveFocus, modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = PapicType.Subheading)
            Spacer(Modifier.height(2.dp))
            Text(desc, style = PapicType.BodySmall)
        }
    }
}
