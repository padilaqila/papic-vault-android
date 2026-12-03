package com.papic.vault.feature.home

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.papic.vault.core.database.FamilyProfileEntity
import com.papic.vault.core.database.ProfileWithCounts
import com.papic.vault.core.designsystem.BrandAvatarTile
import com.papic.vault.core.designsystem.PapicCard
import com.papic.vault.core.designsystem.PapicColors
import com.papic.vault.core.designsystem.PapicDangerButton
import com.papic.vault.core.designsystem.PapicGlassIconButton
import com.papic.vault.core.designsystem.PapicLogoMark
import com.papic.vault.core.designsystem.PapicPrimaryButton
import com.papic.vault.core.designsystem.PapicRadius
import com.papic.vault.core.designsystem.PapicSecondaryButton
import com.papic.vault.core.designsystem.PapicSpacing
import com.papic.vault.core.designsystem.PapicTextField
import com.papic.vault.core.designsystem.PapicType
import com.papic.vault.core.designsystem.tr
import com.papic.vault.core.model.CredentialCategory
import com.papic.vault.core.model.CredentialTemplates
import com.papic.vault.core.model.VaultInputValidator
import com.papic.vault.core.session.VaultSessionManager
import kotlinx.coroutines.launch
import java.util.UUID

private data class HomeFilterOption(
    val code: String,
    val labelId: String,
    val labelEn: String,
    val icon: ImageVector
)

private val HOME_FILTERS = listOf(
    HomeFilterOption("ALL", "Semua", "All", Icons.Outlined.GridView),
    HomeFilterOption("FAV", "Favorit", "Favorites", Icons.Outlined.StarOutline),
    HomeFilterOption("EMAIL", "Email", "Email", Icons.Outlined.Email),
    HomeFilterOption("SOCIAL_MEDIA", "Sosmed", "Social", Icons.Outlined.AlternateEmail),
    HomeFilterOption("LOGIN", "Akun", "Accounts", Icons.Outlined.Key),
    HomeFilterOption("CARD", "Kartu", "Cards", Icons.Outlined.CreditCard),
    HomeFilterOption("BANK", "Bank", "Banks", Icons.Outlined.AccountBalance),
    HomeFilterOption("IDENTITY", "Identitas", "Identity", Icons.Outlined.Badge)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTab(
    sessionManager: VaultSessionManager,
    activeProfileId: String,
    onQuickAddCredential: (CredentialCategory) -> Unit,
    onQuickAddNote: () -> Unit,
    onOpenCredential: (String) -> Unit,
    onNavigateToCredentials: () -> Unit,
    onNavigateToNotes: () -> Unit,
    onNavigateToBackup: () -> Unit,
    onOpenActivityLog: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val dao = remember(sessionManager) { sessionManager.requireDao() }
    val profiles by dao.observeProfilesWithCounts().collectAsState(initial = emptyList())
    val activeCredentials by dao.observeCredentialsForProfile(activeProfileId).collectAsState(initial = emptyList())
    val activeNotes by dao.observeNotesForProfile(activeProfileId).collectAsState(initial = emptyList())
    val activityLogs by dao.observeActivityLogs().collectAsState(initial = emptyList())
    val headerState by sessionManager.headerState.collectAsState()
    val scope = rememberCoroutineScope()

    var showCreateProfileSheet by remember { mutableStateOf(false) }
    var editingProfile by remember { mutableStateOf<ProfileWithCounts?>(null) }
    var deletingProfile by remember { mutableStateOf<ProfileWithCounts?>(null) }
    var showQuickAddSheet by remember { mutableStateOf(false) }
    var sharingBackup by remember { mutableStateOf(false) }

    // Collapsible horizontal slider for Family Profiles
    var showProfilesSlider by remember { mutableStateOf(false) }
    // Data filter controlled by the clean icon bar
    var activeFilter by remember { mutableStateOf("ALL") }

    val activeProfile = profiles.firstOrNull { it.id == activeProfileId } ?: profiles.firstOrNull()
    val credCount = activeProfile?.credentialCount ?: activeCredentials.size
    val noteCount = activeProfile?.noteCount ?: activeNotes.size
    val totalItems = credCount + noteCount

    val openFrequencyByTitle = remember(activityLogs) {
        activityLogs
            .asSequence()
            .filter { it.actionType == "VIEW_CREDENTIAL" }
            .groupingBy { it.title.removePrefix("Membuka ").trim() }
            .eachCount()
    }

    val filteredCredentials = remember(activeCredentials, activeFilter, openFrequencyByTitle) {
        val mostOpenedFirst = activeCredentials.sortedWith(
            compareByDescending<com.papic.vault.core.database.CredentialEntity> { openFrequencyByTitle[it.title] ?: 0 }
                .thenByDescending { it.updatedAt }
        )
        when (activeFilter) {
            "FAV" -> mostOpenedFirst.filter { it.isFavorite }
            "EMAIL" -> mostOpenedFirst.filter { CredentialTemplates.resolveCategory(it.categoryType) == CredentialCategory.EMAIL }
            "SOCIAL_MEDIA" -> mostOpenedFirst.filter { CredentialTemplates.resolveCategory(it.categoryType) == CredentialCategory.SOCIAL_MEDIA }
            "LOGIN" -> mostOpenedFirst.filter { CredentialTemplates.resolveCategory(it.categoryType) == CredentialCategory.LOGIN }
            "CARD" -> mostOpenedFirst.filter { CredentialTemplates.resolveCategory(it.categoryType) == CredentialCategory.CARD }
            "BANK" -> mostOpenedFirst.filter { CredentialTemplates.resolveCategory(it.categoryType) == CredentialCategory.BANK }
            "IDENTITY" -> mostOpenedFirst.filter { CredentialTemplates.resolveCategory(it.categoryType) == CredentialCategory.IDENTITY }
            else -> mostOpenedFirst
        }.take(10)
    }

    val showDailyBackupWarning = remember(headerState.lastBackupEpochMs, headerState.lastDataModifiedEpochMs) {
        headerState.needsDailyBackupReminder()
    }

    fun shareBackupToCloudDrive() {
        sharingBackup = true
        scope.launch {
            val res = sessionManager.exportBackupToShareFile(includeAttachments = true)
            sharingBackup = false
            res.onSuccess { (file, _) ->
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/octet-stream"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, "Backup PAPIC Vault (.pvault)")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                sessionManager.suppressNextBackgroundLock = true
                context.startActivity(Intent.createChooser(shareIntent, "Simpan ke Google Drive"))
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(
                start = PapicSpacing.S5,
                end = PapicSpacing.S5,
                top = 14.dp,
                bottom = 148.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // ─── Minimal Top Bar: Pure Logo + Thin Outlined Actions ──────────
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PapicLogoMark(size = 26.dp)
                        Spacer(Modifier.width(10.dp))
                        Text("PAPIC Vault", style = PapicType.HeadingSmall)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PapicGlassIconButton(
                            icon = if (headerState.isLightTheme) Icons.Outlined.DarkMode else Icons.Outlined.LightMode,
                            contentDescription = "Ganti Tema",
                            onClick = {
                                scope.launch { sessionManager.headerStore.setLightTheme(!headerState.isLightTheme) }
                            }
                        )
                        PapicGlassIconButton(
                            icon = Icons.Outlined.History,
                            contentDescription = "Log Aktivitas",
                            onClick = onOpenActivityLog
                        )
                        PapicGlassIconButton(
                            icon = Icons.Outlined.Lock,
                            contentDescription = "Kunci Brankas",
                            onClick = { sessionManager.lockVault() }
                        )
                    }
                }
            }

            // ─── Seamless, Borderless Hero Overview (Zero Floating Box!) ─────
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                ) {
                    // Profile switcher pill (toggles collapsible horizontal slider)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(PapicRadius.Pill)
                                .background(PapicColors.SurfaceCard)
                                .clickable { showProfilesSlider = !showProfilesSlider }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                Icons.Outlined.Person,
                                contentDescription = null,
                                tint = PapicColors.InteractiveFocus,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = activeProfile?.name ?: "Saya",
                                style = PapicType.LabelLarge
                            )
                            if (profiles.size > 1) {
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "· ${profiles.size}",
                                    style = PapicType.LabelSmall.copy(color = PapicColors.TextTertiary)
                                )
                            }
                            Spacer(Modifier.width(2.dp))
                            Icon(
                                imageVector = if (showProfilesSlider) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = "Pilih Profil",
                                tint = PapicColors.TextTertiary,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        if (showDailyBackupWarning) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(PapicRadius.Pill)
                                    .background(PapicColors.WarningContainer)
                                    .clickable { onNavigateToBackup() }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(PapicColors.WarningMain)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    tr("Perlu Backup", "Backup Needed"),
                                    style = PapicType.LabelSmall.copy(color = PapicColors.WarningOnContainer, fontWeight = FontWeight.Medium)
                                )
                            }
                        }
                    }

                    // Collapsible Horizontal Family Profile Slider
                    AnimatedVisibility(
                        visible = showProfilesSlider,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp)
                        ) {
                            items(profiles, key = { it.id }) { profile ->
                                CompactProfileSliderChip(
                                    profile = profile,
                                    isActive = profile.id == activeProfileId,
                                    onClick = {
                                        scope.launch { sessionManager.selectProfile(profile.id) }
                                        showProfilesSlider = false
                                    },
                                    onEdit = { editingProfile = profile }
                                )
                            }
                            item {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(PapicRadius.Lg)
                                        .background(PapicColors.SurfaceCard)
                                        .border(1.dp, PapicColors.BorderSubtle, PapicRadius.Lg)
                                        .clickable { showCreateProfileSheet = true }
                                        .padding(horizontal = 14.dp, vertical = 14.dp)
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, tint = PapicColors.InteractiveFocus, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(tr("Profil", "Profile"), style = PapicType.LabelMedium.copy(color = PapicColors.TextLink))
                                }
                            }
                        }
                    }

                    // Clean Borderless Vault Metric Display
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Text(
                            text = "$totalItems",
                            style = PapicType.DisplayLarge
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = tr("Data Tersimpan", "Saved Items"),
                            style = PapicType.BodyMedium.copy(color = PapicColors.TextTertiary),
                            modifier = Modifier.padding(bottom = 7.dp)
                        )
                    }

                    // Subtle inline stats links (Kredensial & Catatan)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(PapicRadius.Sm)
                                .clickable(onClick = onNavigateToCredentials)
                                .padding(vertical = 2.dp)
                        ) {
                            Text(tr("$credCount Kredensial", "$credCount Credentials"), style = PapicType.LabelMedium.copy(color = PapicColors.TextSecondary))
                            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = PapicColors.TextTertiary, modifier = Modifier.size(15.dp))
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(PapicRadius.Sm)
                                .clickable(onClick = onNavigateToNotes)
                                .padding(vertical = 2.dp)
                        ) {
                            Text(tr("$noteCount Catatan", "$noteCount Notes"), style = PapicType.LabelMedium.copy(color = PapicColors.TextSecondary))
                            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = PapicColors.TextTertiary, modifier = Modifier.size(15.dp))
                        }
                    }
                }
            }

            // ─── Daily Backup Reminder (only when needed) ────────────────────
            if (showDailyBackupWarning) {
                item {
                    PapicCard(strong = true, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = PapicColors.WarningMain, modifier = Modifier.size(19.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(tr("Belum Dicadangkan", "Not Backed Up"), style = PapicType.Subheading.copy(color = PapicColors.WarningOnContainer))
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    tr(
                                        "Cadangkan data baru agar aman jika HP hilang atau rusak.",
                                        "Back up your latest data to avoid losing it if your phone is lost or damaged."
                                    ),
                                    style = PapicType.BodySmall
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            PapicPrimaryButton(
                                text = "Google Drive",
                                icon = Icons.Outlined.CloudUpload,
                                loading = sharingBackup,
                                onClick = { shareBackupToCloudDrive() },
                                modifier = Modifier.weight(1f)
                            )
                            PapicSecondaryButton(
                                text = tr("Simpan Lokal", "Save Locally"),
                                onClick = onNavigateToBackup,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // ─── Clean Outlined Category Filter Row (Filters Data Below!) ────
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(HOME_FILTERS, key = { it.code }) { option ->
                        val selected = activeFilter == option.code
                        HomeFilterTile(
                            option = option,
                            selected = selected,
                            onClick = { activeFilter = option.code }
                        )
                    }
                }
            }

            // ─── Filtered Vault Items (Most Frequently Opened in "Semua") ────
            if (filteredCredentials.isEmpty()) {
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp)
                    ) {
                        Text(
                            text = if (activeCredentials.isEmpty()) tr("Belum ada data", "No items yet") else tr("Tidak ada data di filter ini", "No items in this filter"),
                            style = PapicType.Subheading
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (activeCredentials.isEmpty()) tr("Ketuk + Tambah di kanan bawah untuk menyimpan data pertama.", "Tap + Add below to save your first item.")
                            else tr("Pilih kategori lain atau ketuk + Tambah.", "Try another filter or tap + Add."),
                            style = PapicType.BodySmall
                        )
                    }
                }
            } else {
                items(filteredCredentials, key = { "home_${it.id}" }) { cred ->
                    val cat = CredentialTemplates.resolveCategory(cred.categoryType)
                    PapicCard(
                        onClick = { onOpenCredential(cred.id) },
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BrandAvatarTile(
                                title = cred.title,
                                subtitle = cred.subtitlePreview,
                                category = cat,
                                size = 40.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(cred.title, style = PapicType.Subheading, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (cred.subtitlePreview.isNotEmpty()) {
                                    Text(cred.subtitlePreview, style = PapicType.BodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            if (cred.isFavorite) {
                                Icon(
                                    Icons.Rounded.Star,
                                    contentDescription = "Favorit",
                                    tint = PapicColors.WarningMain,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                            }
                            Icon(
                                Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = PapicColors.TextTertiary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // ─── Clear, Dedicated "+ Tambah" FAB on Beranda ──────────────────────
        ExtendedFloatingActionButton(
            onClick = { showQuickAddSheet = true },
            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
            text = { Text(tr("Tambah", "Add"), style = PapicType.LabelLarge.copy(color = PapicColors.TextOnInverse)) },
            containerColor = PapicColors.SurfaceInverse,
            contentColor = PapicColors.TextOnInverse,
            shape = PapicRadius.Pill,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 20.dp, bottom = 104.dp)
        )
    }

    // ─── Dedicated Quick-Add BottomSheet ─────────────────────────────────────
    if (showQuickAddSheet) {
        ModalBottomSheet(
            onDismissRequest = { showQuickAddSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = PapicColors.SurfaceModal,
            shape = PapicRadius.Xl
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp)
            ) {
                Text(tr("Tambah Data", "Add Item"), style = PapicType.HeadingMedium)
                Spacer(Modifier.height(4.dp))

                val addItems = listOf(
                    Triple(Icons.Outlined.Email, tr("Akun Email", "Email Account")) { onQuickAddCredential(CredentialCategory.EMAIL) },
                    Triple(Icons.Outlined.AlternateEmail, tr("Media Sosial", "Social Media")) { onQuickAddCredential(CredentialCategory.SOCIAL_MEDIA) },
                    Triple(Icons.Outlined.Key, tr("Akun & Website Lain", "Other Account / Web")) { onQuickAddCredential(CredentialCategory.LOGIN) },
                    Triple(Icons.Outlined.AccountBalance, tr("Rekening Bank & E-Wallet", "Bank & E-Wallet")) { onQuickAddCredential(CredentialCategory.BANK) },
                    Triple(Icons.Outlined.CreditCard, tr("Kartu Debit / Kredit", "Debit / Credit Card")) { onQuickAddCredential(CredentialCategory.CARD) },
                    Triple(Icons.Outlined.Badge, tr("Identitas (KTP / KK / Paspor)", "Identity (ID / Passport)")) { onQuickAddCredential(CredentialCategory.IDENTITY) },
                    Triple(Icons.Outlined.AccountBalanceWallet, tr("Dompet Kripto", "Crypto Wallet")) { onQuickAddCredential(CredentialCategory.CRYPTO) },
                    Triple(Icons.Outlined.Description, tr("Catatan", "Note")) { onQuickAddNote() }
                )

                addItems.forEachIndexed { idx, (icon, label, action) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(PapicRadius.Md)
                            .clickable {
                                showQuickAddSheet = false
                                action()
                            }
                            .padding(vertical = 12.dp, horizontal = 8.dp)
                    ) {
                        Icon(icon, contentDescription = null, tint = PapicColors.InteractiveFocus, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(14.dp))
                        Text(label, style = PapicType.Subheading, modifier = Modifier.weight(1f))
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = PapicColors.TextTertiary, modifier = Modifier.size(18.dp))
                    }
                    if (idx < addItems.lastIndex) {
                        HorizontalDivider(color = PapicColors.BorderSubtle, thickness = 0.5.dp)
                    }
                }
            }
        }
    }

    // ─── Create / Edit Profile BottomSheet ───────────────────────────────────
    if (showCreateProfileSheet || editingProfile != null) {
        val prof = editingProfile
        var name by remember(prof) { mutableStateOf(prof?.name ?: "") }
        var relation by remember(prof) { mutableStateOf(prof?.relationshipLabel ?: "Keluarga") }
        val cleanProfileName = VaultInputValidator.sanitizeSingleLine(name, 40).trim()
        val isDuplicateProfile = cleanProfileName.isNotEmpty() && profiles.any {
            it.id != prof?.id && VaultInputValidator.normalizeForComparison(it.name) == VaultInputValidator.normalizeForComparison(cleanProfileName)
        }

        ModalBottomSheet(
            onDismissRequest = {
                showCreateProfileSheet = false
                editingProfile = null
            },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = PapicColors.SurfaceModal,
            shape = PapicRadius.Xl
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    text = if (prof == null) "Tambah Profil" else "Edit Profil",
                    style = PapicType.HeadingMedium
                )
                PapicTextField(
                    value = name,
                    onValueChange = { name = VaultInputValidator.sanitizeSingleLine(it, 40) },
                    label = "Nama",
                    placeholder = "Ayah, Ibu, Pasangan, Adik...",
                    isError = isDuplicateProfile,
                    helperText = if (isDuplicateProfile) tr("Nama profil sudah digunakan.", "A profile with this name already exists.") else null
                )
                PapicTextField(
                    value = relation,
                    onValueChange = { relation = VaultInputValidator.sanitizeSingleLine(it, 24) },
                    label = "Hubungan",
                    placeholder = "Orang Tua / Pasangan / Anak"
                )
                Spacer(Modifier.height(4.dp))
                PapicPrimaryButton(
                    text = "Simpan",
                    enabled = cleanProfileName.isNotEmpty() && !isDuplicateProfile,
                    onClick = {
                        scope.launch {
                            val now = System.currentTimeMillis()
                            val cleanRel = VaultInputValidator.sanitizeSingleLine(relation, 24).trim().ifEmpty { "Keluarga" }
                            if (prof == null) {
                                dao.upsertProfile(
                                    FamilyProfileEntity(
                                        id = UUID.randomUUID().toString(),
                                        name = cleanProfileName,
                                        relationshipLabel = cleanRel,
                                        isPrimary = false,
                                        requireReauth = false,
                                        sortOrder = profiles.size,
                                        createdAt = now,
                                        updatedAt = now
                                    )
                                )
                                sessionManager.markDataModified("CREATE", "Tambah Profil: $cleanProfileName")
                            } else {
                                val existing = dao.getProfileById(prof.id)
                                if (existing != null) {
                                    dao.upsertProfile(
                                        existing.copy(
                                            name = cleanProfileName,
                                            relationshipLabel = cleanRel,
                                            updatedAt = now
                                        )
                                    )
                                    sessionManager.markDataModified("UPDATE", "Edit Profil: $cleanProfileName")
                                }
                            }
                            showCreateProfileSheet = false
                            editingProfile = null
                        }
                    }
                )
                if (prof != null && !prof.isPrimary && profiles.size > 1) {
                    TextButton(
                        onClick = {
                            editingProfile = null
                            deletingProfile = prof
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = PapicColors.ErrorMain, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Hapus Profil", color = PapicColors.ErrorMain)
                    }
                }
            }
        }
    }

    deletingProfile?.let { prof ->
        var typedName by remember { mutableStateOf("") }
        ModalBottomSheet(
            onDismissRequest = { deletingProfile = null },
            containerColor = PapicColors.SurfaceModal,
            shape = PapicRadius.Xl
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp)
            ) {
                Text("Hapus Profil ${prof.name}?", style = PapicType.HeadingMedium.copy(color = PapicColors.ErrorOnContainer))
                Text(
                    "Seluruh ${prof.credentialCount} kredensial dan ${prof.noteCount} catatan milik ${prof.name} akan dihapus permanen.",
                    style = PapicType.BodySmall
                )
                PapicTextField(
                    value = typedName,
                    onValueChange = { typedName = it },
                    label = "Ketik \"${prof.name}\" untuk konfirmasi",
                    placeholder = prof.name
                )
                PapicDangerButton(
                    text = "Hapus Permanen",
                    enabled = typedName.trim() == prof.name,
                    onClick = {
                        scope.launch {
                            val blobs = dao.getAttachmentsForProfile(prof.id)
                            blobs.forEach { sessionManager.blobStore.deleteBlob(it.id) }
                            dao.deleteProfile(prof.id)
                            sessionManager.markDataModified("DELETE", "Hapus Profil: ${prof.name}")
                            if (activeProfileId == prof.id) {
                                profiles.firstOrNull { it.id != prof.id }?.let { sessionManager.selectProfile(it.id) }
                            }
                            deletingProfile = null
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun HomeFilterTile(
    option: HomeFilterOption,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(PapicRadius.Pill)
            .background(if (selected) PapicColors.SurfaceInverse else PapicColors.SurfaceCard)
            .border(1.dp, if (selected) PapicColors.SurfaceInverse else PapicColors.BorderSubtle, PapicRadius.Pill)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp)
    ) {
        Icon(
            imageVector = if (selected && option.code == "FAV") Icons.Rounded.Star else option.icon,
            contentDescription = null,
            tint = if (selected) PapicColors.TextOnInverse else PapicColors.TextSecondary,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = tr(option.labelId, option.labelEn),
            style = PapicType.LabelMedium.copy(
                color = if (selected) PapicColors.TextOnInverse else PapicColors.TextSecondary,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            )
        )
    }
}

@Composable
private fun CompactProfileSliderChip(
    profile: ProfileWithCounts,
    isActive: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit
) {
    val borderColor = if (isActive) PapicColors.InteractiveFocus else PapicColors.BorderSubtle
    val bgColor = if (isActive) PapicColors.SurfaceCardStrong else PapicColors.SurfaceCard
    val initial = profile.name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "P"

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(PapicRadius.Lg)
            .background(bgColor)
            .border(BorderStroke(if (isActive) 1.5.dp else 1.dp, borderColor), PapicRadius.Lg)
            .clickable(onClick = onClick)
            .padding(start = 10.dp, end = if (isActive) 8.dp else 14.dp, top = 8.dp, bottom = 8.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(if (isActive) PapicColors.InteractiveFocus else PapicColors.SurfaceCardStrong)
        ) {
            Text(
                text = initial,
                color = if (isActive) Color.White else PapicColors.TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                text = profile.name,
                style = PapicType.LabelLarge.copy(
                    color = if (isActive) PapicColors.TextPrimary else PapicColors.TextSecondary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${profile.credentialCount + profile.noteCount} data",
                style = PapicType.LabelSmall.copy(color = PapicColors.TextTertiary),
                maxLines = 1
            )
        }
        if (isActive) {
            Spacer(Modifier.width(4.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onEdit)
            ) {
                Icon(
                    Icons.Outlined.Edit,
                    contentDescription = "Edit ${profile.name}",
                    tint = PapicColors.TextTertiary,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}
