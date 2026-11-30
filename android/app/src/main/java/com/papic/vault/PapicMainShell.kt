package com.papic.vault

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.papic.vault.core.designsystem.HeroGlowVariant
import com.papic.vault.core.designsystem.PapicColors
import com.papic.vault.core.designsystem.PapicHeroBackground
import com.papic.vault.core.designsystem.PapicPrimaryButton
import com.papic.vault.core.designsystem.PapicRadius
import com.papic.vault.core.designsystem.PapicType
import com.papic.vault.core.designsystem.tr
import com.papic.vault.core.model.CredentialCategory
import com.papic.vault.core.session.VaultSessionManager
import com.papic.vault.feature.auth.BiometricHelper
import com.papic.vault.feature.credentials.CredentialsTab
import com.papic.vault.feature.home.HomeTab
import com.papic.vault.feature.notes.NotesTab
import com.papic.vault.feature.settings.ActivityLogScreen
import com.papic.vault.feature.settings.SettingsTab
import kotlinx.coroutines.launch

private data class NavTabItem(
    val labelId: String,
    val labelEn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val NAV_TABS = listOf(
    NavTabItem("Beranda", "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    NavTabItem("Kredensial", "Vault", Icons.Rounded.Key, Icons.Outlined.Key),
    NavTabItem("Catatan", "Notes", Icons.Rounded.Description, Icons.Outlined.Description),
    NavTabItem("Pengaturan", "Settings", Icons.Rounded.Settings, Icons.Outlined.Settings)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PapicMainShell(
    sessionManager: VaultSessionManager,
    activeProfileId: String,
    activity: FragmentActivity
) {
    val dao = remember(sessionManager) { sessionManager.requireDao() }
    val profiles by dao.observeProfilesWithCounts().collectAsState(initial = emptyList())
    val headerState by sessionManager.headerState.collectAsState()
    val clipboardState by sessionManager.clipboardState.collectAsState()
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableIntStateOf(0) }
    var showActivityLog by remember { mutableStateOf(false) }
    var isFullScreenSubView by remember { mutableStateOf(false) }

    // Quick-add & direct-open triggers initiated from Home
    var pendingCreateCredentialCategory by remember { mutableStateOf<CredentialCategory?>(null) }
    var pendingViewCredentialId by remember { mutableStateOf<String?>(null) }
    var pendingCreateNote by remember { mutableStateOf(false) }

    var dismissedBioThisSession by remember { mutableStateOf(false) }
    val bioSupported = remember(activity) { BiometricHelper.isStrongBiometricAvailable(activity) }
    val shouldOfferBiometric = bioSupported && !headerState.bioEnabled && !headerState.bioPromptDismissed && !dismissedBioThisSession

    BackHandler(enabled = !showActivityLog && !isFullScreenSubView && selectedTab != 0) {
        selectedTab = 0
    }

    val activeProfileName = profiles.firstOrNull { it.id == activeProfileId }?.name
        ?: profiles.firstOrNull()?.name
        ?: "Saya"

    val glowVariant = when {
        showActivityLog -> HeroGlowVariant.SUBTLE
        selectedTab == 0 -> HeroGlowVariant.STRONG
        selectedTab in 1..2 -> HeroGlowVariant.MEDIUM
        else -> HeroGlowVariant.SUBTLE
    }

    PapicHeroBackground(variant = glowVariant) {
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
            ) {
                if (showActivityLog) {
                    ActivityLogScreen(
                        sessionManager = sessionManager,
                        onClose = { showActivityLog = false }
                    )
                } else {
                    when (selectedTab) {
                        0 -> HomeTab(
                            sessionManager = sessionManager,
                            activeProfileId = activeProfileId,
                            onQuickAddCredential = { cat ->
                                pendingCreateCredentialCategory = cat
                                selectedTab = 1
                            },
                            onQuickAddNote = {
                                pendingCreateNote = true
                                selectedTab = 2
                            },
                            onOpenCredential = { credId ->
                                pendingViewCredentialId = credId
                                selectedTab = 1
                            },
                            onNavigateToCredentials = { selectedTab = 1 },
                            onNavigateToNotes = { selectedTab = 2 },
                            onNavigateToBackup = { selectedTab = 3 },
                            onOpenActivityLog = { showActivityLog = true }
                        )

                        1 -> CredentialsTab(
                            sessionManager = sessionManager,
                            activeProfileId = activeProfileId,
                            activeProfileName = activeProfileName,
                            initialCreateCategory = pendingCreateCredentialCategory,
                            onCreateCategoryConsumed = { pendingCreateCredentialCategory = null },
                            initialViewCredentialId = pendingViewCredentialId,
                            onViewCredentialConsumed = { pendingViewCredentialId = null },
                            onFullScreenChanged = { isFullScreenSubView = it }
                        )

                        2 -> NotesTab(
                            sessionManager = sessionManager,
                            activeProfileId = activeProfileId,
                            activeProfileName = activeProfileName,
                            startInCreateMode = pendingCreateNote,
                            onCreateModeConsumed = { pendingCreateNote = false },
                            onFullScreenChanged = { isFullScreenSubView = it }
                        )

                        else -> SettingsTab(
                            sessionManager = sessionManager,
                            activity = activity,
                            onOpenActivityLog = { showActivityLog = true }
                        )
                    }
                }
            }

            // Clipboard Auto-Clear Countdown Pill
            if (clipboardState.remainingSeconds > 0) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(
                            bottom = if (showActivityLog || isFullScreenSubView) 20.dp else 88.dp,
                            start = 20.dp,
                            end = 20.dp
                        )
                        .clip(PapicRadius.Pill)
                        .background(PapicColors.SurfaceModal)
                        .border(1.dp, PapicColors.BorderDefault, PapicRadius.Pill)
                        .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = PapicColors.SuccessMain, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = tr("${clipboardState.label} disalin · ${clipboardState.remainingSeconds} dtk", "${clipboardState.label} copied · ${clipboardState.remainingSeconds}s"),
                        style = PapicType.LabelMedium.copy(color = PapicColors.TextPrimary)
                    )
                    TextButton(onClick = { sessionManager.clearClipboardNow() }) {
                        Text(tr("Hapus", "Clear"), color = PapicColors.TextLink, style = PapicType.LabelMedium)
                    }
                }
            }

            // Glass Bottom Navigation Bar — automatically hidden on full-screen Editor / Detail / Activity Log!
            if (!showActivityLog && !isFullScreenSubView) {
                val navGradient = Brush.verticalGradient(
                    listOf(PapicColors.NavBgTop, PapicColors.NavBgBottom)
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(navGradient)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(PapicColors.BorderSubtle)
                    )
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .widthIn(max = 680.dp)
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .height(74.dp)
                            .padding(horizontal = 8.dp)
                    ) {
                        NAV_TABS.forEachIndexed { index, item ->
                            val active = selectedTab == index
                            val tabLabel = tr(item.labelId, item.labelEn)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedTab = index }
                                    .padding(vertical = 8.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .width(56.dp)
                                        .height(28.dp)
                                        .clip(PapicRadius.Pill)
                                        .background(if (active) PapicColors.NavActivePill else Color.Transparent)
                                ) {
                                    Icon(
                                        imageVector = if (active) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = tabLabel,
                                        tint = if (active) PapicColors.AccentPrimary else PapicColors.TextTertiary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = tabLabel,
                                    style = PapicType.LabelSmall.copy(
                                        color = if (active) PapicColors.AccentPrimary else PapicColors.TextTertiary
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Sleek Post-Login Biometric Activation BottomSheet
    if (shouldOfferBiometric) {
        ModalBottomSheet(
            onDismissRequest = { dismissedBioThisSession = true },
            containerColor = PapicColors.SurfaceModal,
            shape = PapicRadius.Xl
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(PapicRadius.Lg)
                        .background(PapicColors.InfoContainer)
                ) {
                    Icon(Icons.Rounded.Fingerprint, contentDescription = null, tint = PapicColors.InteractiveFocus, modifier = Modifier.size(36.dp))
                }
                Text(tr("Aktifkan Buka Kunci Biometrik?", "Enable Biometric Unlock?"), style = PapicType.HeadingMedium, textAlign = TextAlign.Center)
                Text(
                    tr(
                        "Buka brankas lebih cepat dengan sidik jari atau wajah perangkat Anda.",
                        "Unlock your vault faster using your device fingerprint or face."
                    ),
                    style = PapicType.BodySmall,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                PapicPrimaryButton(
                    text = tr("Aktifkan Biometrik", "Enable Biometrics"),
                    icon = Icons.Rounded.Fingerprint,
                    onClick = {
                        BiometricHelper.promptEnrollBiometric(
                            activity = activity,
                            onSuccess = { cipher ->
                                scope.launch { sessionManager.enableBiometricsWithCipher(cipher) }
                                dismissedBioThisSession = true
                            },
                            onError = { dismissedBioThisSession = true }
                        )
                    }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    TextButton(onClick = {
                        dismissedBioThisSession = true
                        scope.launch { sessionManager.headerStore.setBioPromptDismissed(true) }
                    }) {
                        Text(tr("Jangan Tanya Lagi", "Don't Ask Again"), color = PapicColors.TextTertiary)
                    }
                    TextButton(onClick = { dismissedBioThisSession = true }) {
                        Text(tr("Nanti", "Later"), color = PapicColors.TextSecondary)
                    }
                }
            }
        }
    }
}
