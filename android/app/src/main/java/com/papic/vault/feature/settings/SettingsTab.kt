package com.papic.vault.feature.settings

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Pin
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.fragment.app.FragmentActivity
import com.papic.vault.core.backup.DecryptedBackupPreview
import com.papic.vault.core.crypto.VaultCryptoEngine
import com.papic.vault.core.designsystem.PapicCard
import com.papic.vault.core.designsystem.PapicColors
import com.papic.vault.core.designsystem.PapicDangerButton
import com.papic.vault.core.designsystem.PapicPrimaryButton
import com.papic.vault.core.designsystem.PapicRadius
import com.papic.vault.core.designsystem.PapicSecondaryButton
import com.papic.vault.core.designsystem.PapicSpacing
import com.papic.vault.core.designsystem.PapicStatusChip
import com.papic.vault.core.designsystem.PapicTextField
import com.papic.vault.core.designsystem.PapicType
import com.papic.vault.core.designsystem.QrCodeHelper
import com.papic.vault.core.designsystem.RecoveryPhraseInputGrid
import com.papic.vault.core.designsystem.SecureScreenEffect
import com.papic.vault.core.designsystem.tr
import com.papic.vault.core.session.VaultSessionManager
import com.papic.vault.feature.auth.BiometricHelper
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsTab(
    sessionManager: VaultSessionManager,
    activity: FragmentActivity,
    onOpenActivityLog: () -> Unit
) {
    val context = LocalContext.current
    val headerState by sessionManager.headerState.collectAsState()
    val scope = rememberCoroutineScope()

    var statusBanner by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var includeAttachmentsInBackup by remember { mutableStateOf(true) }
    var sharingToDrive by remember { mutableStateOf(false) }

    var showChangePinSheet by remember { mutableStateOf(false) }
    var showRotatePhraseSheet by remember { mutableStateOf(false) }
    var showRestoreSheet by remember { mutableStateOf(false) }
    var showPrivacySheet by remember { mutableStateOf(false) }
    var showQrisDonationSheet by remember { mutableStateOf(false) }
    var showPermissionsSheet by remember { mutableStateOf(false) }
    var showResetSheet by remember { mutableStateOf(false) }

    val bioHardwareAvailable = remember(context) { BiometricHelper.isStrongBiometricAvailable(context) }

    val backupSaver = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val out = context.contentResolver.openOutputStream(uri)
            if (out == null) {
                statusBanner = true to "Gagal membuka lokasi penyimpanan berkas backup."
                return@launch
            }
            val res = sessionManager.exportBackup(includeAttachmentsInBackup, out)
            res.onSuccess { count ->
                statusBanner = false to "Backup terenkripsi berhasil disimpan ($count item). Buka kembali dengan 12 kata Recovery Phrase."
            }.onFailure { err ->
                statusBanner = true to (err.message ?: "Gagal membuat berkas backup.")
            }
        }
    }

    fun launchLocalBackup() {
        val stamp = SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date())
        sessionManager.suppressNextBackgroundLock = true
        backupSaver.launch("papic-vault-backup-$stamp.pvault")
    }

    fun launchShareToCloudDrive() {
        sharingToDrive = true
        scope.launch {
            val res = sessionManager.exportBackupToShareFile(includeAttachmentsInBackup)
            sharingToDrive = false
            res.onSuccess { (file, count) ->
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/octet-stream"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, "Backup Terenkripsi PAPIC Vault (.pvault)")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                sessionManager.suppressNextBackgroundLock = true
                context.startActivity(Intent.createChooser(shareIntent, "Simpan ke Google Drive / Cloud"))
                statusBanner = false to "Berkas backup ($count item) siap disimpan ke Google Drive / Cloud."
            }.onFailure { err ->
                statusBanner = true to (err.message ?: "Gagal menyiapkan berkas backup.")
            }
        }
    }

    fun openContactDeveloperEmail() {
        val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:padilaqila@gmail.com")
            putExtra(Intent.EXTRA_SUBJECT, "PAPIC Vault — Masukan & Dukungan")
        }
        runCatching {
            sessionManager.suppressNextBackgroundLock = true
            context.startActivity(Intent.createChooser(emailIntent, "Hubungi Developer"))
        }.onFailure {
            sessionManager.copySensitiveToClipboard("Email Developer", "padilaqila@gmail.com")
            statusBanner = false to "Email developer (padilaqila@gmail.com) disalin ke clipboard."
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(
            start = PapicSpacing.S5,
            end = PapicSpacing.S5,
            top = 14.dp,
            bottom = 128.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(tr("Pengaturan", "Settings"), style = PapicType.HeadingLarge)
                Text("v1.5.0", style = PapicType.LabelMedium.copy(color = PapicColors.TextTertiary))
            }
        }

        if (statusBanner != null) {
            val (isErr, msg) = statusBanner!!
            item {
                PapicCard(strong = true, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = msg,
                        style = PapicType.BodySmall.copy(
                            color = if (isErr) PapicColors.ErrorOnContainer else PapicColors.SuccessOnContainer
                        )
                    )
                }
            }
        }

        // ─── Section 1: Language & Theme Toggle ──────────────────────────────
        item {
            PapicCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Language, contentDescription = null, tint = PapicColors.InteractiveFocus, modifier = Modifier.size(21.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(tr("Bahasa", "Language"), style = PapicType.Subheading)
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("id" to "Indonesia", "en" to "English").forEach { (code, label) ->
                        val active = headerState.languageCode == code
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(PapicRadius.Md)
                                .background(if (active) PapicColors.SurfaceInverse else PapicColors.SurfaceCardStrong)
                                .border(1.dp, if (active) PapicColors.SurfaceInverse else PapicColors.BorderSubtle, PapicRadius.Md)
                                .clickable { scope.launch { sessionManager.headerStore.setLanguageCode(code) } }
                        ) {
                            Text(
                                text = label,
                                style = PapicType.LabelLarge.copy(
                                    color = if (active) PapicColors.TextOnInverse else PapicColors.TextSecondary
                                )
                            )
                        }
                    }
                }
            }
        }

        item {
            PapicCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (headerState.isLightTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                        contentDescription = null,
                        tint = PapicColors.InteractiveFocus,
                        modifier = Modifier.size(21.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(tr("Tampilan", "Appearance"), style = PapicType.Subheading)
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(false to tr("Gelap", "Dark"), true to tr("Terang", "Light")).forEach { (isLight, label) ->
                        val active = headerState.isLightTheme == isLight
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(PapicRadius.Md)
                                .background(if (active) PapicColors.SurfaceInverse else PapicColors.SurfaceCardStrong)
                                .border(1.dp, if (active) PapicColors.SurfaceInverse else PapicColors.BorderSubtle, PapicRadius.Md)
                                .clickable { scope.launch { sessionManager.headerStore.setLightTheme(isLight) } }
                        ) {
                            Text(
                                text = label,
                                style = PapicType.LabelLarge.copy(
                                    color = if (active) PapicColors.TextOnInverse else PapicColors.TextSecondary
                                )
                            )
                        }
                    }
                }
            }
        }

        // ─── Section 2: Offline Backup + Direct Google Drive Share ───────────
        item {
            Text(tr("Cadangan (.pvault)", "Backup (.pvault)"), style = PapicType.HeadingSmall)
        }

        item {
            PapicCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Backup, contentDescription = null, tint = PapicColors.InteractiveFocus, modifier = Modifier.size(21.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(tr("Cadangan Terenkripsi", "Encrypted Backup"), style = PapicType.Subheading)
                        val lastStr = if (headerState.lastBackupEpochMs > 0L) {
                            SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(headerState.lastBackupEpochMs))
                        } else tr("Belum dicadangkan", "Never backed up")
                        Text(tr("Terakhir: $lastStr", "Last: $lastStr"), style = PapicType.LabelSmall)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(tr("Sertakan lampiran foto / PDF", "Include photo / PDF attachments"), style = PapicType.BodySmall)
                    Switch(
                        checked = includeAttachmentsInBackup,
                        onCheckedChange = { includeAttachmentsInBackup = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = PapicColors.InteractiveFocus)
                    )
                }
                Spacer(Modifier.height(12.dp))
                PapicPrimaryButton(
                    text = tr("Bagikan ke Google Drive", "Share to Google Drive"),
                    icon = Icons.Outlined.CloudUpload,
                    loading = sharingToDrive,
                    onClick = { launchShareToCloudDrive() }
                )
                Spacer(Modifier.height(10.dp))
                PapicSecondaryButton(
                    text = tr("Simpan ke Perangkat", "Save to Device"),
                    icon = Icons.Outlined.Backup,
                    onClick = { launchLocalBackup() }
                )
                Spacer(Modifier.height(10.dp))
                PapicSecondaryButton(
                    text = tr("Pulihkan dari .pvault", "Restore from .pvault"),
                    icon = Icons.Outlined.Restore,
                    onClick = { showRestoreSheet = true }
                )
            }
        }

        // ─── Section 3: Security & Activity Log ──────────────────────────────
        item {
            Text(tr("Keamanan", "Security"), style = PapicType.HeadingSmall)
        }

        item {
            PapicCard(onClick = onOpenActivityLog, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.History, contentDescription = null, tint = PapicColors.InteractiveFocus, modifier = Modifier.size(21.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(tr("Log Aktivitas", "Activity Log"), style = PapicType.Subheading)
                        Text(tr("Riwayat login, akses data, salin & screenshot", "Login, item views, copies & screenshot history"), style = PapicType.LabelSmall)
                    }
                }
            }
        }

        item {
            PapicCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Outlined.Fingerprint, contentDescription = null, tint = PapicColors.AccentSecondary, modifier = Modifier.size(21.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(tr("Biometrik", "Biometrics"), style = PapicType.Subheading)
                            Text(
                                if (bioHardwareAvailable) tr("Sidik jari / wajah", "Fingerprint / face") else tr("Sensor belum aktif", "Sensor unavailable"),
                                style = PapicType.LabelSmall
                            )
                        }
                    }
                    Switch(
                        checked = headerState.bioEnabled,
                        enabled = bioHardwareAvailable,
                        onCheckedChange = { wantEnable ->
                            if (wantEnable) {
                                BiometricHelper.promptEnrollBiometric(
                                    activity = activity,
                                    onSuccess = { cipher ->
                                        scope.launch {
                                            sessionManager.enableBiometricsWithCipher(cipher)
                                            statusBanner = false to "Biometrik berhasil diaktifkan."
                                        }
                                    },
                                    onError = { msg -> statusBanner = true to msg }
                                )
                            } else {
                                scope.launch {
                                    sessionManager.disableBiometrics()
                                    statusBanner = false to "Biometrik dinonaktifkan."
                                }
                            }
                        },
                        colors = SwitchDefaults.colors(checkedTrackColor = PapicColors.InteractiveFocus)
                    )
                }
            }
        }

        item {
            PapicCard(onClick = { showChangePinSheet = true }, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Pin, contentDescription = null, tint = PapicColors.AccentSecondary, modifier = Modifier.size(21.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(tr("Ganti PIN", "Change PIN"), style = PapicType.Subheading)
                        Text(tr("Perbarui PIN 6-digit pembuka brankas", "Update your 6-digit vault PIN"), style = PapicType.LabelSmall)
                    }
                }
            }
        }

        item {
            PapicCard(onClick = { showRotatePhraseSheet = true }, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Key, contentDescription = null, tint = PapicColors.AccentSecondary, modifier = Modifier.size(21.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(tr("Ganti 12 Kata Recovery", "Rotate 12-Word Recovery"), style = PapicType.Subheading)
                        Text(tr("Memerlukan verifikasi PIN sebelum membuat kunci baru", "Requires PIN verification before generating new words"), style = PapicType.LabelSmall)
                    }
                }
            }
        }

        item {
            PapicCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Timer, contentDescription = null, tint = PapicColors.AccentSecondary, modifier = Modifier.size(21.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(tr("Kunci Otomatis", "Auto-Lock"), style = PapicType.Subheading)
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(60 to tr("1 mnt", "1 min"), 180 to tr("3 mnt", "3 min"), 300 to tr("5 mnt", "5 min"), 600 to tr("10 mnt", "10 min")).forEach { (sec, label) ->
                        val active = headerState.autoLockSeconds == sec
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(PapicRadius.Md)
                                .background(if (active) PapicColors.SurfaceInverse else PapicColors.SurfaceCardStrong)
                                .border(1.dp, if (active) PapicColors.SurfaceInverse else PapicColors.BorderSubtle, PapicRadius.Md)
                                .clickable {
                                    scope.launch {
                                        sessionManager.headerStore.updateAutoLockSeconds(sec)
                                        sessionManager.onUserInteraction()
                                    }
                                }
                        ) {
                            Text(
                                text = label,
                                style = PapicType.LabelMedium.copy(
                                    color = if (active) PapicColors.TextOnInverse else PapicColors.TextSecondary
                                )
                            )
                        }
                    }
                }
            }
        }

        // ─── Section 4: System Permissions, Support & Donation ───────────────
        item {
            Text(tr("Lainnya", "More"), style = PapicType.HeadingSmall)
        }

        item {
            PapicCard(onClick = { showPermissionsSheet = true }, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = PapicColors.SuccessMain, modifier = Modifier.size(21.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(tr("Izin Sistem Android", "Android Permissions"), style = PapicType.Subheading)
                }
            }
        }

        item {
            PapicCard(onClick = { showQrisDonationSheet = true }, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, tint = Color(0xFFFB7185), modifier = Modifier.size(21.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(tr("Donasi QRIS", "Donate via QRIS"), style = PapicType.Subheading)
                        Text(tr("Dukung pengembangan aplikasi", "Support ongoing development"), style = PapicType.LabelSmall)
                    }
                    Icon(Icons.Outlined.QrCode2, contentDescription = null, tint = PapicColors.TextTertiary, modifier = Modifier.size(20.dp))
                }
            }
        }

        item {
            PapicCard(onClick = { openContactDeveloperEmail() }, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Email, contentDescription = null, tint = PapicColors.InteractiveFocus, modifier = Modifier.size(21.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(tr("Hubungi Developer", "Contact Developer"), style = PapicType.Subheading)
                        Text("padilaqila@gmail.com", style = PapicType.LabelSmall.copy(color = PapicColors.TextLink))
                    }
                }
            }
        }

        item {
            PapicCard(onClick = { showPrivacySheet = true }, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Info, contentDescription = null, tint = PapicColors.AccentSecondary, modifier = Modifier.size(21.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(tr("Privasi & Keamanan", "Privacy & Security"), style = PapicType.Subheading)
                }
            }
        }

        item {
            PapicCard(onClick = { sessionManager.lockVault() }, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Lock, contentDescription = null, tint = PapicColors.TextPrimary, modifier = Modifier.size(21.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(tr("Kunci Brankas", "Lock Vault"), style = PapicType.Subheading)
                }
            }
        }

        item {
            PapicCard(onClick = { showResetSheet = true }, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = PapicColors.ErrorMain, modifier = Modifier.size(21.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(tr("Reset Brankas", "Reset Vault"), style = PapicType.Subheading.copy(color = PapicColors.ErrorOnContainer))
                        Text(tr("Hapus permanen seluruh data lokal", "Permanently wipe all local data"), style = PapicType.LabelSmall)
                    }
                }
            }
        }
    }

    // ─── Aesthetic ModalBottomSheet: Donasi QRIS (Download PNG & Share) ──────
    if (showQrisDonationSheet) {
        val qrBitmap = remember { QrCodeHelper.generateQrBitmap(QrCodeHelper.PAPIC_QRIS_PAYLOAD, 640) }
        var qrisFeedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
        ModalBottomSheet(
            onDismissRequest = { showQrisDonationSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = PapicColors.SurfaceModal,
            shape = PapicRadius.Xl
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp)
            ) {
                PapicStatusChip(
                    label = "QRIS · PAPIC ID · Kab. Kuningan",
                    dotColor = PapicColors.SuccessMain,
                    containerColor = PapicColors.SuccessContainer,
                    textColor = PapicColors.SuccessOnContainer
                )
                Text("Dukung Pengembangan PAPIC Vault", style = PapicType.HeadingMedium, textAlign = TextAlign.Center)
                Text(
                    "Simpan gambar QRIS ke galeri atau bagikan langsung ke DANA, GoPay, OVO, ShopeePay, atau aplikasi M-Banking untuk memindai dari galeri.",
                    style = PapicType.BodySmall,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(PapicRadius.Lg)
                        .background(Color.White)
                        .padding(18.dp)
                ) {
                    if (qrBitmap != null) {
                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = "QRIS Donasi PAPIC ID",
                            modifier = Modifier.size(230.dp)
                        )
                    }
                }
                if (qrisFeedback != null) {
                    val (isErr, msg) = qrisFeedback!!
                    Text(
                        text = msg,
                        style = PapicType.BodySmall.copy(
                            color = if (isErr) PapicColors.ErrorOnContainer else PapicColors.SuccessOnContainer
                        ),
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(Modifier.height(4.dp))
                PapicPrimaryButton(
                    text = "Simpan Gambar QRIS ke Galeri",
                    icon = Icons.Outlined.Download,
                    onClick = {
                        val res = QrCodeHelper.saveQrisToGallery(context)
                        res.onSuccess { msg ->
                            qrisFeedback = false to msg
                            statusBanner = false to msg
                        }.onFailure { err ->
                            qrisFeedback = true to (err.message ?: "Gagal menyimpan gambar QRIS.")
                        }
                    }
                )
                PapicSecondaryButton(
                    text = "Bagikan QRIS ke DANA / Pembayaran",
                    icon = Icons.Outlined.Share,
                    onClick = {
                        val res = QrCodeHelper.exportQrisToShareFile(context)
                        res.onSuccess { file ->
                            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "image/png"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                putExtra(Intent.EXTRA_SUBJECT, "QRIS Donasi PAPIC ID")
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            sessionManager.suppressNextBackgroundLock = true
                            context.startActivity(Intent.createChooser(shareIntent, "Bagikan Gambar QRIS"))
                        }.onFailure { err ->
                            qrisFeedback = true to (err.message ?: "Gagal menyiapkan gambar QRIS.")
                        }
                    }
                )
            }
        }
    }

    // ─── Aesthetic ModalBottomSheet: Privacy & Security Info ─────────────────
    if (showPrivacySheet) {
        ModalBottomSheet(
            onDismissRequest = { showPrivacySheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = PapicColors.SurfaceModal,
            shape = PapicRadius.Xl
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Security, contentDescription = null, tint = PapicColors.InteractiveFocus, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("Privasi & Keamanan", style = PapicType.HeadingMedium)
                }
                PrivacyInfoPoint("100% Offline Tanpa Internet", "PAPIC Vault tidak memiliki izin akses internet sama sekali di level sistem Android.")
                PrivacyInfoPoint("Jauh Lebih Aman dari Catatan/Chat", "Meski tidak ada aplikasi yang menjamin keamanan 100% absolut, menyimpan data terenkripsi di sini jauh lebih aman dibandingkan catatan bawaan HP atau chat pesan.")
                PrivacyInfoPoint("Kunci Pemulihan 12 Kata (BIP39)", "Catat 12 kata Recovery Phrase secara fisik dan buat backup .pvault secara berkala ke penyimpanan lokal atau Google Drive.")
                PrivacyInfoPoint("Tanpa Backdoor", "Kehilangan HP/PIN sekaligus kehilangan 12 kata & backup membuat data tidak dapat dipulihkan oleh siapa pun.")
                Spacer(Modifier.height(4.dp))
                PapicPrimaryButton(text = "Mengerti", onClick = { showPrivacySheet = false })
            }
        }
    }

    // ─── Aesthetic ModalBottomSheet: Android System Permissions Flow ─────────
    if (showPermissionsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPermissionsSheet = false },
            containerColor = PapicColors.SurfaceModal,
            shape = PapicRadius.Xl
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp)
            ) {
                Text("Alur & Status Izin Android", style = PapicType.HeadingMedium)
                PrivacyInfoPoint("Izin Internet: TIDAK DIMINTA", "Diblokir secara permanen di AndroidManifest untuk menjamin 0 pengiriman data keluar.")
                PrivacyInfoPoint(
                    "Biometrik (Sidik Jari / Wajah)",
                    if (bioHardwareAvailable) "Tersedia dan siap digunakan melalui Android Keystore." else "Belum terdaftar di pengaturan keamanan HP Anda."
                )
                PrivacyInfoPoint("Penyimpanan & File (SAF)", "Menggunakan pemilih berkas aman bawaan Android tanpa meminta izin akses seluruh galeri/penyimpanan.")
                Spacer(Modifier.height(4.dp))
                PapicSecondaryButton(
                    text = "Buka Pengaturan Aplikasi Android",
                    onClick = {
                        sessionManager.suppressNextBackgroundLock = true
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        context.startActivity(intent)
                    }
                )
            }
        }
    }

    if (showChangePinSheet) {
        ChangePinSheet(
            sessionManager = sessionManager,
            onDismiss = { showChangePinSheet = false },
            onSuccess = {
                showChangePinSheet = false
                statusBanner = false to "PIN 6-digit berhasil diperbarui."
            }
        )
    }

    if (showRotatePhraseSheet) {
        RotatePhraseSheet(
            sessionManager = sessionManager,
            onDismiss = { showRotatePhraseSheet = false },
            onRotated = {
                showRotatePhraseSheet = false
                statusBanner = false to "12 kata Recovery Phrase diperbarui. Segera buat file Backup .pvault baru!"
            }
        )
    }

    if (showRestoreSheet) {
        RestoreBackupSheet(
            sessionManager = sessionManager,
            onDismiss = { showRestoreSheet = false },
            onRestored = { msg ->
                showRestoreSheet = false
                statusBanner = false to msg
            }
        )
    }

    if (showResetSheet) {
        var confirmWord by remember { mutableStateOf("") }
        ModalBottomSheet(
            onDismissRequest = { showResetSheet = false },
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
                Text("Reset Total Brankas?", style = PapicType.HeadingMedium.copy(color = PapicColors.ErrorOnContainer))
                Text("Seluruh profil keluarga, catatan, kredensial, lampiran, log aktivitas, dan kunci lokal akan dimusnahkan permanen.", style = PapicType.BodySmall)
                PapicTextField(value = confirmWord, onValueChange = { confirmWord = it }, label = "Ketik RESET untuk konfirmasi", placeholder = "RESET")
                PapicDangerButton(
                    text = "Musnahkan & Reset",
                    enabled = confirmWord.trim().uppercase() == "RESET",
                    onClick = {
                        scope.launch {
                            showResetSheet = false
                            sessionManager.resetVaultCompletely()
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun PrivacyInfoPoint(title: String, body: String) {
    PapicCard(contentPadding = PaddingValues(14.dp), modifier = Modifier.fillMaxWidth()) {
        Text(title, style = PapicType.Subheading)
        Spacer(Modifier.height(4.dp))
        Text(body, style = PapicType.BodySmall)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChangePinSheet(
    sessionManager: VaultSessionManager,
    onDismiss: () -> Unit,
    onSuccess: () -> Unit
) {
    SecureScreenEffect(enabled = true)
    val scope = rememberCoroutineScope()
    var oldPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = { if (!busy) onDismiss() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = PapicColors.SurfaceModal,
        shape = PapicRadius.Xl
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            Text("Ganti PIN 6-Digit", style = PapicType.HeadingMedium)
            PapicTextField(
                value = oldPin,
                onValueChange = { oldPin = it.filter { c -> c.isDigit() }.take(6) },
                label = "PIN Saat Ini",
                placeholder = "••••••",
                isSecret = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
            )
            PapicTextField(
                value = newPin,
                onValueChange = { newPin = it.filter { c -> c.isDigit() }.take(6) },
                label = "PIN Baru (6 Digit)",
                placeholder = "••••••",
                isSecret = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
            )
            PapicTextField(
                value = confirmPin,
                onValueChange = { confirmPin = it.filter { c -> c.isDigit() }.take(6) },
                label = "Konfirmasi PIN Baru",
                placeholder = "••••••",
                isSecret = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
            )
            if (error != null) Text(error!!, style = PapicType.BodySmall.copy(color = PapicColors.ErrorOnContainer))
            PapicPrimaryButton(
                text = "Simpan PIN Baru",
                loading = busy,
                enabled = oldPin.length == 6 && newPin.length == 6 && confirmPin.length == 6,
                onClick = {
                    if (newPin != confirmPin) { error = "Konfirmasi PIN tidak cocok."; return@PapicPrimaryButton }
                    if (VaultCryptoEngine.isWeakPin(newPin)) { error = "PIN baru terlalu mudah ditebak."; return@PapicPrimaryButton }
                    busy = true
                    scope.launch {
                        val res = sessionManager.changePin(oldPin, newPin)
                        busy = false
                        res.onSuccess { onSuccess() }.onFailure { error = it.message ?: "Gagal mengganti PIN." }
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RotatePhraseSheet(
    sessionManager: VaultSessionManager,
    onDismiss: () -> Unit,
    onRotated: () -> Unit
) {
    SecureScreenEffect(enabled = true)
    val scope = rememberCoroutineScope()
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }
    var pinVerified by remember { mutableStateOf(false) }
    var newWords by remember { mutableStateOf<List<String>>(emptyList()) }
    var busy by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = { if (!busy) onDismiss() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = PapicColors.SurfaceModal,
        shape = PapicRadius.Xl
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            if (!pinVerified) {
                Text("Verifikasi PIN Diperlukan", style = PapicType.HeadingMedium)
                Text(
                    "Masukkan PIN 6-digit Anda terlebih dahulu untuk membuat 12 kata Recovery Phrase baru.",
                    style = PapicType.BodySmall
                )
                PapicTextField(
                    value = pinInput,
                    onValueChange = {
                        pinInput = it.filter { c -> c.isDigit() }.take(6)
                        pinError = null
                    },
                    label = "PIN 6-Digit Saat Ini",
                    placeholder = "••••••",
                    isSecret = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                )
                if (pinError != null) {
                    Text(pinError!!, style = PapicType.BodySmall.copy(color = PapicColors.ErrorOnContainer))
                }
                PapicPrimaryButton(
                    text = "Verifikasi & Buat 12 Kata Baru",
                    loading = busy,
                    enabled = pinInput.length == 6,
                    onClick = {
                        busy = true
                        pinError = null
                        scope.launch {
                            val ok = sessionManager.verifyPinForReauth(pinInput)
                            busy = false
                            if (ok) {
                                newWords = sessionManager.bip39.generate12Words()
                                pinVerified = true
                            } else {
                                pinError = "PIN salah. Akses ditolak."
                                pinInput = ""
                            }
                        }
                    }
                )
            } else {
                Text("12 Kata Recovery Phrase Baru", style = PapicType.HeadingMedium)
                Text("Catat 12 kata baru di tempat aman lalu segera buat Backup .pvault baru.", style = PapicType.BodySmall)
                for (r in 0 until 6) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        for (c in 0 until 2) {
                            val i = r * 2 + c
                            Text(
                                text = "%02d. %s".format(i + 1, newWords.getOrElse(i) { "" }),
                                style = PapicType.Mono,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(PapicRadius.Sm)
                                    .background(PapicColors.SurfaceInput)
                                    .border(1.dp, PapicColors.BorderDefault, PapicRadius.Sm)
                                    .padding(10.dp)
                            )
                        }
                    }
                }
                PapicSecondaryButton(
                    text = "Salin 12 Kata",
                    icon = Icons.Outlined.ContentCopy,
                    onClick = { sessionManager.copySensitiveToClipboard("Recovery Phrase Baru", newWords.joinToString(" ")) }
                )
                PapicPrimaryButton(
                    text = "Terapkan 12 Kata Baru",
                    loading = busy,
                    onClick = {
                        busy = true
                        scope.launch {
                            val res = sessionManager.rotateRecoveryPhrase(newWords)
                            busy = false
                            res.onSuccess {
                                sessionManager.logActivity("UPDATE", "Ganti 12 Kata Recovery", "Kunci pemulihan diperbarui setelah verifikasi PIN")
                                onRotated()
                            }
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RestoreBackupSheet(
    sessionManager: VaultSessionManager,
    onDismiss: () -> Unit,
    onRestored: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var uri by remember { mutableStateOf<Uri?>(null) }
    var words by remember { mutableStateOf(List(12) { "" }) }
    var preview by remember { mutableStateOf<DecryptedBackupPreview?>(null) }
    var replaceConfirmText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { picked ->
        if (picked != null) { uri = picked; error = null }
    }

    ModalBottomSheet(
        onDismissRequest = { if (!busy) onDismiss() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = PapicColors.SurfaceModal,
        shape = PapicRadius.Xl
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            Text("Pulihkan Cadangan (.pvault)", style = PapicType.HeadingMedium)
            if (preview == null) {
                PapicSecondaryButton(
                    text = if (uri != null) "Berkas .pvault Dipilih ✓" else "Pilih File Cadangan (.pvault)",
                    icon = Icons.Outlined.Restore,
                    onClick = {
                        sessionManager.suppressNextBackgroundLock = true
                        picker.launch(arrayOf("*/*"))
                    }
                )
                RecoveryPhraseInputGrid(
                    words = words,
                    onWordsChanged = { words = it; error = null },
                    isKnownWord = { sessionManager.bip39.isKnownWord(it) }
                )
                if (error != null) Text(error!!, style = PapicType.BodySmall.copy(color = PapicColors.ErrorOnContainer))
                PapicPrimaryButton(
                    text = "Verifikasi & Buka Cadangan",
                    loading = busy,
                    enabled = uri != null && words.all { it.isNotBlank() },
                    onClick = {
                        val u = uri ?: return@PapicPrimaryButton
                        busy = true
                        scope.launch {
                            val stream = context.contentResolver.openInputStream(u)
                            if (stream == null) {
                                busy = false
                                error = "Gagal membaca berkas."
                                return@launch
                            }
                            val res = sessionManager.decryptBackupPreview(stream, words)
                            busy = false
                            res.onSuccess { preview = it }.onFailure { error = it.message ?: "Gagal mendekripsi." }
                        }
                    }
                )
            } else {
                val p = preview!!.payload
                Text(
                    "Terverifikasi: ${p.profiles.size} profil, ${p.credentials.size} kredensial, ${p.notes.size} catatan, ${p.attachments.size} lampiran.",
                    style = PapicType.BodySmall.copy(color = PapicColors.SuccessOnContainer)
                )
                PapicPrimaryButton(
                    text = "Gabungkan (Merge — Aman)",
                    loading = busy,
                    onClick = {
                        busy = true
                        scope.launch {
                            val res = sessionManager.restoreIntoActiveVault(preview!!, replaceExisting = false)
                            busy = false
                            res.onSuccess {
                                sessionManager.logActivity("RESTORE", "Gabungkan Cadangan (.pvault)", "${p.credentials.size} kredensial, ${p.notes.size} catatan")
                                onRestored("Data cadangan berhasil digabungkan ke brankas.")
                            }.onFailure { error = it.message }
                        }
                    }
                )
                PapicTextField(
                    value = replaceConfirmText,
                    onValueChange = { replaceConfirmText = it },
                    label = "Opsional: Ketik GANTI untuk Replace Total",
                    placeholder = "GANTI"
                )
                if (replaceConfirmText.trim().uppercase() == "GANTI") {
                    PapicDangerButton(
                        text = "Ganti Seluruh Brankas (Replace)",
                        onClick = {
                            busy = true
                            scope.launch {
                                val res = sessionManager.restoreIntoActiveVault(preview!!, replaceExisting = true)
                                busy = false
                                res.onSuccess {
                                    sessionManager.logActivity("RESTORE", "Replace Brankas (.pvault)", "${p.credentials.size} kredensial, ${p.notes.size} catatan")
                                    onRestored("Brankas berhasil diganti penuh dari cadangan.")
                                }.onFailure { error = it.message }
                            }
                        }
                    )
                }
            }
        }
    }
}
