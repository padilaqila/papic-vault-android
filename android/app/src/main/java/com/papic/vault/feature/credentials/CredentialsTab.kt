package com.papic.vault.feature.credentials

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.papic.vault.core.crypto.VaultCryptoEngine
import com.papic.vault.core.database.AttachmentEntity
import com.papic.vault.core.database.CredentialEntity
import com.papic.vault.core.database.CredentialFieldEntity
import com.papic.vault.core.designsystem.BrandAvatarTile
import com.papic.vault.core.designsystem.PapicCard
import com.papic.vault.core.designsystem.PapicColors
import com.papic.vault.core.designsystem.PapicDangerButton
import com.papic.vault.core.designsystem.PapicGlassIconButton
import com.papic.vault.core.designsystem.PapicPrimaryButton
import com.papic.vault.core.designsystem.PapicRadius
import com.papic.vault.core.designsystem.PapicSearchField
import com.papic.vault.core.designsystem.PapicSecondaryButton
import com.papic.vault.core.designsystem.PapicSpacing
import com.papic.vault.core.designsystem.PapicStatusChip
import com.papic.vault.core.designsystem.PapicTextField
import com.papic.vault.core.designsystem.PapicType
import com.papic.vault.core.designsystem.SecureScreenEffect
import com.papic.vault.core.designsystem.VirtualCard3D
import com.papic.vault.core.designsystem.tr
import com.papic.vault.core.model.CredentialCategory
import com.papic.vault.core.model.CredentialTemplates
import com.papic.vault.core.model.DecryptedField
import com.papic.vault.core.model.FieldType
import com.papic.vault.core.model.SensitivityTier
import com.papic.vault.core.session.VaultSessionManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.util.UUID

private fun categoryIcon(cat: CredentialCategory): ImageVector = when (cat) {
    CredentialCategory.LOGIN -> Icons.Rounded.Key
    CredentialCategory.CARD -> Icons.Rounded.CreditCard
    CredentialCategory.BANK -> Icons.Rounded.AccountBalance
    CredentialCategory.IDENTITY -> Icons.Rounded.Badge
    CredentialCategory.CRYPTO -> Icons.Rounded.AccountBalanceWallet
    CredentialCategory.PERSONAL_INFO -> Icons.Rounded.Person
    CredentialCategory.CUSTOM -> Icons.Rounded.Tune
}

private fun categoryDescription(cat: CredentialCategory): String = when (cat) {
    CredentialCategory.LOGIN -> "Gmail, Instagram, media sosial & aplikasi"
    CredentialCategory.CARD -> "Kartu Debit & Kredit dengan tampilan 3D interaktif"
    CredentialCategory.BANK -> "Rekening bank populer & login M-Banking"
    CredentialCategory.IDENTITY -> "KTP, NIK, Kartu Keluarga, Paspor & SIM"
    CredentialCategory.CRYPTO -> "Wallet, alamat publik, seed phrase & private key"
    CredentialCategory.PERSONAL_INFO -> "Telepon, alamat, kontak darurat & medis"
    CredentialCategory.CUSTOM -> "Buat kategori & kolom data bebas sesuai kebutuhan"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CredentialsTab(
    sessionManager: VaultSessionManager,
    activeProfileId: String,
    activeProfileName: String,
    initialCreateCategory: CredentialCategory? = null,
    onCreateCategoryConsumed: () -> Unit = {},
    initialViewCredentialId: String? = null,
    onViewCredentialConsumed: () -> Unit = {},
    onFullScreenChanged: (Boolean) -> Unit = {}
) {
    val dao = remember(sessionManager) { sessionManager.requireDao() }
    val credentials by dao.observeCredentialsForProfile(activeProfileId).collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("ALL") }

    var viewingCredential by remember { mutableStateOf<CredentialEntity?>(null) }
    var editingCredential by remember { mutableStateOf<CredentialEntity?>(null) }
    var creatingCategory by remember { mutableStateOf<CredentialCategory?>(null) }
    var showCategorySheet by remember { mutableStateOf(false) }

    LaunchedEffect(initialCreateCategory) {
        if (initialCreateCategory != null) {
            creatingCategory = initialCreateCategory
            onCreateCategoryConsumed()
        }
    }

    LaunchedEffect(initialViewCredentialId, credentials) {
        if (initialViewCredentialId != null && credentials.isNotEmpty()) {
            val found = credentials.firstOrNull { it.id == initialViewCredentialId }
            if (found != null) {
                val cat = CredentialTemplates.resolveCategory(found.categoryType)
                sessionManager.logActivity("VIEW_CREDENTIAL", "Membuka ${found.title}", "${cat.label} · $activeProfileName")
                viewingCredential = found
                onViewCredentialConsumed()
            }
        }
    }

    val isInSubScreen = creatingCategory != null || editingCredential != null || viewingCredential != null
    LaunchedEffect(isInSubScreen) {
        onFullScreenChanged(isInSubScreen)
    }

    val filtered = remember(credentials, searchQuery, selectedFilter) {
        credentials
            .filter { c ->
                val resolved = CredentialTemplates.resolveCategory(c.categoryType)
                when (selectedFilter) {
                    "ALL" -> true
                    "FAV" -> c.isFavorite
                    else -> resolved.name == selectedFilter
                }
            }
            .filter { c ->
                if (searchQuery.isBlank()) true
                else {
                    val q = searchQuery.trim().lowercase()
                    c.title.lowercase().contains(q) ||
                        c.subtitlePreview.lowercase().contains(q) ||
                        c.customCategoryName.lowercase().contains(q) ||
                        c.tagsCsv.lowercase().contains(q)
                }
            }
    }

    if (creatingCategory != null || editingCredential != null) {
        val cat = editingCredential?.let { CredentialTemplates.resolveCategory(it.categoryType) }
            ?: creatingCategory!!
        CredentialEditorScreen(
            category = cat,
            existing = editingCredential,
            profileId = activeProfileId,
            sessionManager = sessionManager,
            onClose = {
                creatingCategory = null
                editingCredential = null
            }
        )
        return
    }

    if (viewingCredential != null) {
        CredentialDetailScreen(
            credential = viewingCredential!!,
            activeProfileName = activeProfileName,
            sessionManager = sessionManager,
            onClose = { viewingCredential = null },
            onEdit = {
                editingCredential = viewingCredential
                viewingCredential = null
            }
        )
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(
                start = PapicSpacing.S5,
                end = PapicSpacing.S5,
                top = 14.dp,
                bottom = 136.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Column {
                    Text(tr("Kredensial", "Vault"), style = PapicType.HeadingLarge)
                    Text(tr("$activeProfileName · ${credentials.size} data tersimpan", "$activeProfileName · ${credentials.size} saved items"), style = PapicType.LabelMedium)
                }
            }

            item {
                PapicSearchField(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = tr("Cari akun, kartu, bank, KTP, wallet...", "Search accounts, cards, banks, IDs...")
                )
            }

            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    val filterOptions = listOf("ALL" to "Semua", "FAV" to "Favorit") +
                        CredentialCategory.entries.map { it.name to it.shortLabel }
                    filterOptions.forEach { (code, label) ->
                        val active = selectedFilter == code
                        Box(
                            modifier = Modifier
                                .clip(PapicRadius.Pill)
                                .background(if (active) PapicColors.SurfaceInverse else PapicColors.SurfaceCard)
                                .border(1.dp, if (active) PapicColors.SurfaceInverse else PapicColors.BorderSubtle, PapicRadius.Pill)
                                .clickable { selectedFilter = code }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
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

            if (filtered.isEmpty()) {
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 52.dp)
                    ) {
                        Icon(Icons.Rounded.Key, contentDescription = null, tint = PapicColors.AccentSecondary, modifier = Modifier.size(56.dp))
                        Spacer(Modifier.height(14.dp))
                        Text(tr("Belum Ada Kredensial", "No Items Yet"), style = PapicType.HeadingSmall)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            tr("Ketuk tombol + di kanan bawah untuk menyimpan data baru.", "Tap + below to save your first item."),
                            style = PapicType.BodySmall
                        )
                    }
                }
            } else {
                items(filtered, key = { it.id }) { item ->
                    val cat = CredentialTemplates.resolveCategory(item.categoryType)
                    PapicCard(
                        onClick = {
                            sessionManager.logActivity("VIEW_CREDENTIAL", "Membuka ${item.title}", "${cat.label} · $activeProfileName")
                            viewingCredential = item
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BrandAvatarTile(
                                title = item.title,
                                subtitle = item.subtitlePreview,
                                category = cat,
                                size = 44.dp
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(item.title, style = PapicType.Subheading, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                val sub = item.subtitlePreview.ifBlank {
                                    if (cat == CredentialCategory.CUSTOM && item.customCategoryName.isNotBlank()) item.customCategoryName else cat.label
                                }
                                Text(sub, style = PapicType.BodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            if (item.isFavorite) {
                                Icon(Icons.Rounded.Star, contentDescription = "Favorit", tint = PapicColors.WarningMain, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        // Comfortably lifted FAB above bottom nav
        FloatingActionButton(
            onClick = { showCategorySheet = true },
            containerColor = PapicColors.SurfaceInverse,
            contentColor = PapicColors.TextOnInverse,
            shape = PapicRadius.Lg,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 20.dp, bottom = 104.dp)
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Tambah Kredensial")
        }
    }

    // ─── Aesthetic ModalBottomSheet for + Tambah Data ────────────────────────
    if (showCategorySheet) {
        ModalBottomSheet(
            onDismissRequest = { showCategorySheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = PapicColors.SurfaceModal,
            shape = PapicRadius.Xl
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp)
            ) {
                Text("Tambah Data Baru", style = PapicType.HeadingMedium)
                Text("Pilih kategori yang paling sesuai untuk $activeProfileName", style = PapicType.BodySmall)
                Spacer(Modifier.height(4.dp))

                CredentialCategory.entries.forEach { cat ->
                    PapicCard(
                        strong = true,
                        onClick = {
                            showCategorySheet = false
                            creatingCategory = cat
                        },
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(PapicRadius.Sm)
                                    .background(PapicColors.InteractiveSelected)
                            ) {
                                Icon(categoryIcon(cat), contentDescription = null, tint = PapicColors.InteractiveFocus, modifier = Modifier.size(22.dp))
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(cat.label, style = PapicType.Subheading)
                                Text(categoryDescription(cat), style = PapicType.LabelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class EditableFieldState(
    val id: String,
    val key: String,
    var label: String,
    var value: String,
    var fieldType: FieldType,
    var tier: SensitivityTier,
    val placeholder: String = "",
    val isAdvanced: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CredentialEditorScreen(
    category: CredentialCategory,
    existing: CredentialEntity?,
    profileId: String,
    sessionManager: VaultSessionManager,
    onClose: () -> Unit
) {
    val dao = remember(sessionManager) { sessionManager.requireDao() }
    val dek = remember(sessionManager) { sessionManager.requireDek() }
    val scope = rememberCoroutineScope()

    BackHandler { onClose() }

    var title by remember { mutableStateOf(existing?.title ?: "") }
    var customCatName by remember { mutableStateOf(existing?.customCategoryName ?: "") }
    var isFavorite by remember { mutableStateOf(existing?.isFavorite ?: false) }
    val fields = remember { mutableStateListOf<EditableFieldState>() }
    var showAdvancedFields by remember { mutableStateOf(false) }
    var loaded by remember { mutableStateOf(false) }
    var showAddCustomFieldSheet by remember { mutableStateOf(false) }

    LaunchedEffect(existing?.id, category) {
        if (!loaded) {
            val templatesByKey = CredentialTemplates.fieldsFor(category).associateBy { it.key }
            if (existing != null) {
                val dbFields = dao.getFieldsForCredential(existing.id)
                val existingKeys = dbFields.map { it.fieldKey }.toSet()
                dbFields.forEach { f ->
                    val decrypted = if (f.encValue != null) {
                        runCatching {
                            VaultCryptoEngine.decryptStringField(f.encValue, dek, "FIELD|${existing.profileId}|${existing.id}|${f.fieldKey}")
                        }.getOrDefault("")
                    } else f.plainValue.orEmpty()
                    val tpl = templatesByKey[f.fieldKey]
                    fields.add(
                        EditableFieldState(
                            id = f.id,
                            key = f.fieldKey,
                            label = f.fieldLabel,
                            value = decrypted,
                            fieldType = runCatching { FieldType.valueOf(f.fieldType) }.getOrDefault(FieldType.TEXT),
                            tier = runCatching { SensitivityTier.valueOf(f.sensitivityTier) }.getOrDefault(SensitivityTier.STANDARD),
                            placeholder = tpl?.placeholder.orEmpty(),
                            isAdvanced = tpl?.isAdvanced == true && decrypted.isBlank()
                        )
                    )
                }
                // Also include unfilled template fields as advanced so user can add them while editing
                CredentialTemplates.fieldsFor(category).filter { it.key !in existingKeys }.forEach { tpl ->
                    fields.add(
                        EditableFieldState(
                            id = UUID.randomUUID().toString(),
                            key = tpl.key,
                            label = tpl.label,
                            value = "",
                            fieldType = tpl.fieldType,
                            tier = tpl.tier,
                            placeholder = tpl.placeholder,
                            isAdvanced = tpl.isAdvanced
                        )
                    )
                }
            } else {
                CredentialTemplates.fieldsFor(category).forEach { tpl ->
                    fields.add(
                        EditableFieldState(
                            id = UUID.randomUUID().toString(),
                            key = tpl.key,
                            label = tpl.label,
                            value = "",
                            fieldType = tpl.fieldType,
                            tier = tpl.tier,
                            placeholder = tpl.placeholder,
                            isAdvanced = tpl.isAdvanced
                        )
                    )
                }
            }
            loaded = true
        }
    }

    val basicFields = fields.mapIndexedNotNull { idx, f -> if (!f.isAdvanced) idx to f else null }
    val advancedFields = fields.mapIndexedNotNull { idx, f -> if (f.isAdvanced) idx to f else null }

    fun fieldVal(key: String): String = fields.firstOrNull { it.key == key }?.value.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(horizontal = PapicSpacing.S5, vertical = 14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PapicGlassIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Kembali",
                    onClick = onClose
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(if (existing == null) "Tambah ${category.shortLabel}" else "Edit ${category.shortLabel}", style = PapicType.HeadingSmall)
                    Text(category.label, style = PapicType.LabelSmall)
                }
            }
            IconButton(onClick = { isFavorite = !isFavorite }) {
                Icon(
                    if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                    contentDescription = "Favorit",
                    tint = if (isFavorite) PapicColors.WarningMain else PapicColors.TextSecondary
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // Live Interactive 3D Card preview while typing Card details!
            if (category == CredentialCategory.CARD) {
                VirtualCard3D(
                    bankName = fieldVal("bank_name").ifBlank { title },
                    cardNumber = fieldVal("card_number"),
                    cardholder = fieldVal("cardholder"),
                    expiry = fieldVal("card_expiry"),
                    cvv = fieldVal("card_cvv"),
                    network = fieldVal("card_network"),
                    atmPin = fieldVal("atm_pin"),
                    revealSecrets = true
                )
            }

            PapicTextField(
                value = title,
                onValueChange = { if (it.length <= 100) title = it },
                label = "Judul / Nama Item *",
                placeholder = when (category) {
                    CredentialCategory.LOGIN -> "Contoh: Gmail, Instagram, GitHub..."
                    CredentialCategory.CARD -> "Contoh: BCA Debit Gold, Visa Mandiri..."
                    CredentialCategory.BANK -> "Contoh: BCA Mobile, Livin Mandiri, BRImo..."
                    CredentialCategory.IDENTITY -> "Contoh: KTP Ayah, Paspor Saya..."
                    CredentialCategory.CRYPTO -> "Contoh: Phantom Solana, Bitcoin Ledger..."
                    CredentialCategory.PERSONAL_INFO -> "Contoh: Alamat & Kontak Ibu..."
                    CredentialCategory.CUSTOM -> "Contoh: Sertifikat Rumah, BPKB..."
                }
            )

            if (category == CredentialCategory.CUSTOM) {
                PapicTextField(
                    value = customCatName,
                    onValueChange = { if (it.length <= 40) customCatName = it },
                    label = "Nama Kategori Kustom",
                    placeholder = "Contoh: Properti, Kendaraan, Lisensi..."
                )
            }

            // Essential Fields
            basicFields.forEach { (idx, field) ->
                EditableFieldInputBlock(
                    field = field,
                    onValueChange = { newVal -> fields[idx] = field.copy(value = newVal) }
                )
            }

            // Collapsible Advanced Fields Toggle (keeps form super simple & clean!)
            if (advancedFields.isNotEmpty()) {
                PapicCard(
                    onClick = { showAdvancedFields = !showAdvancedFields },
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = if (showAdvancedFields) "Sembunyikan Opsi Lanjutan" else "Tampilkan Opsi Lanjutan (${advancedFields.size})",
                                style = PapicType.LabelLarge.copy(color = PapicColors.TextLink)
                            )
                            Text(
                                text = when (category) {
                                    CredentialCategory.LOGIN -> "Website, Kunci 2FA, Kode Pemulihan, Catatan"
                                    CredentialCategory.CARD -> "Jaringan Kartu, PIN ATM, Catatan"
                                    CredentialCategory.BANK -> "Pemilik Rekening, PIN Transaksi, Catatan"
                                    else -> "Detail opsional & catatan tambahan"
                                },
                                style = PapicType.LabelSmall
                            )
                        }
                        Icon(
                            if (showAdvancedFields) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = PapicColors.TextLink
                        )
                    }
                }

                AnimatedVisibility(visible = showAdvancedFields) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        advancedFields.forEach { (idx, field) ->
                            EditableFieldInputBlock(
                                field = field,
                                onValueChange = { newVal -> fields[idx] = field.copy(value = newVal) }
                            )
                        }
                    }
                }
            }

            PapicSecondaryButton(
                text = "+ Tambah Field Kustom",
                onClick = { showAddCustomFieldSheet = true }
            )

            Spacer(Modifier.height(12.dp))
        }

        val validationError = remember(fields.toList()) {
            val cardDigits = fields.firstOrNull { it.key == "card_number" }?.value?.filter { it.isDigit() }.orEmpty()
            val nikDigits = fields.firstOrNull { it.key == "nik" }?.value?.filter { it.isDigit() }.orEmpty()
            val kkDigits = fields.firstOrNull { it.key == "kk_number" }?.value?.filter { it.isDigit() }.orEmpty()
            when {
                cardDigits.isNotEmpty() && cardDigits.length != 16 -> "Nomor kartu wajib 16 digit (${cardDigits.length}/16)."
                nikDigits.isNotEmpty() && nikDigits.length != 16 -> "NIK wajib 16 digit (${nikDigits.length}/16)."
                kkDigits.isNotEmpty() && kkDigits.length != 16 -> "Nomor KK wajib 16 digit (${kkDigits.length}/16)."
                else -> null
            }
        }

        if (validationError != null) {
            Text(
                text = validationError,
                style = PapicType.LabelMedium.copy(color = PapicColors.ErrorOnContainer),
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        Spacer(Modifier.height(12.dp))
        PapicPrimaryButton(
            text = tr("Simpan Terenkripsi", "Save Encrypted"),
            enabled = title.trim().isNotEmpty() && validationError == null,
            onClick = {
                scope.launch {
                    val now = System.currentTimeMillis()
                    val credId = existing?.id ?: UUID.randomUUID().toString()
                    val nonBlankFields = fields.filter { it.value.isNotBlank() }

                    val subtitle = when (category) {
                        CredentialCategory.CARD -> {
                            val num = nonBlankFields.firstOrNull { it.key == "card_number" }?.value.orEmpty()
                            if (num.isNotBlank()) CredentialTemplates.formatCardNumber(num, masked = true)
                            else nonBlankFields.firstOrNull { it.key == "bank_name" }?.value ?: category.label
                        }
                        else -> nonBlankFields.firstOrNull { it.tier == SensitivityTier.STANDARD }?.value
                            ?: nonBlankFields.firstOrNull { it.tier == SensitivityTier.MASKED }?.let {
                                CredentialTemplates.maskValue(it.value, it.tier, it.key)
                            } ?: category.label
                    }

                    val entity = CredentialEntity(
                        id = credId,
                        profileId = profileId,
                        categoryType = category.name,
                        customCategoryName = customCatName.trim(),
                        title = title.trim(),
                        subtitlePreview = subtitle.take(60),
                        tagsCsv = existing?.tagsCsv ?: "",
                        isFavorite = isFavorite,
                        isPinned = existing?.isPinned ?: false,
                        createdAt = existing?.createdAt ?: now,
                        updatedAt = now
                    )

                    val fieldEntities = nonBlankFields.mapIndexed { order, f ->
                        val isSensitive = f.tier != SensitivityTier.STANDARD
                        val encBytes = if (isSensitive) {
                            VaultCryptoEngine.encryptStringField(f.value, dek, "FIELD|$profileId|$credId|${f.key}")
                        } else null
                        CredentialFieldEntity(
                            id = f.id,
                            credentialId = credId,
                            fieldKey = f.key,
                            fieldLabel = f.label,
                            fieldType = f.fieldType.name,
                            sensitivityTier = f.tier.name,
                            plainValue = if (isSensitive) null else f.value,
                            encValue = encBytes,
                            maskedHint = CredentialTemplates.maskValue(f.value, f.tier, f.key),
                            sortOrder = order
                        )
                    }

                    dao.saveCredentialWithFields(entity, fieldEntities)
                    sessionManager.markDataModified(
                        if (existing == null) "CREATE" else "UPDATE",
                        "${if (existing == null) "Tambah" else "Edit"} ${category.shortLabel}: ${title.trim()}"
                    )
                    onClose()
                }
            },
            modifier = Modifier.padding(bottom = 12.dp)
        )
    }

    if (showAddCustomFieldSheet) {
        var newLabel by remember { mutableStateOf("") }
        var newType by remember { mutableStateOf(FieldType.TEXT) }
        ModalBottomSheet(
            onDismissRequest = { showAddCustomFieldSheet = false },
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
                Text("Tambah Field Kustom", style = PapicType.HeadingMedium)
                PapicTextField(
                    value = newLabel,
                    onValueChange = { if (it.length <= 40) newLabel = it },
                    label = "Nama Field",
                    placeholder = "Contoh: Kode Brankas, Nomor Polis..."
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    listOf(FieldType.TEXT, FieldType.SECRET, FieldType.NUMBER, FieldType.MULTILINE, FieldType.URL).forEach { ft ->
                        val active = newType == ft
                        Box(
                            modifier = Modifier
                                .clip(PapicRadius.Pill)
                                .background(if (active) PapicColors.SurfaceInverse else PapicColors.SurfaceCard)
                                .border(1.dp, if (active) PapicColors.SurfaceInverse else PapicColors.BorderSubtle, PapicRadius.Pill)
                                .clickable { newType = ft }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(ft.label, style = PapicType.LabelMedium.copy(color = if (active) PapicColors.TextOnInverse else PapicColors.TextSecondary))
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                PapicPrimaryButton(
                    text = "Tambahkan Field",
                    enabled = newLabel.trim().isNotEmpty(),
                    onClick = {
                        val tier = if (newType == FieldType.SECRET || newType == FieldType.CRITICAL_SECRET) SensitivityTier.MASKED else SensitivityTier.STANDARD
                        fields.add(
                            EditableFieldState(
                                id = UUID.randomUUID().toString(),
                                key = "custom_${System.currentTimeMillis()}",
                                label = newLabel.trim(),
                                value = "",
                                fieldType = newType,
                                tier = tier,
                                isAdvanced = false
                            )
                        )
                        showAddCustomFieldSheet = false
                    }
                )
            }
        }
    }
}

private val FourDigitGroupVisualTransformation = VisualTransformation { text ->
    val digits = text.text
    val formatted = buildString {
        digits.forEachIndexed { idx, c ->
            if (idx > 0 && idx % 4 == 0) append(' ')
            append(c)
        }
    }
    val offsetMapping = object : OffsetMapping {
        override fun originalToTransformed(offset: Int): Int {
            val clamped = offset.coerceIn(0, digits.length)
            val spaces = if (clamped == 0) 0 else (clamped - 1) / 4
            return (clamped + spaces).coerceAtMost(formatted.length)
        }

        override fun transformedToOriginal(offset: Int): Int {
            val clamped = offset.coerceIn(0, formatted.length)
            var orig = 0
            for (i in 0 until clamped) {
                if (formatted[i] != ' ') orig++
            }
            return orig.coerceAtMost(digits.length)
        }
    }
    TransformedText(AnnotatedString(formatted), offsetMapping)
}

@Composable
private fun EditableFieldInputBlock(
    field: EditableFieldState,
    onValueChange: (String) -> Unit
) {
    val is16DigitGrouped = field.key in setOf("card_number", "nik", "kk_number")
    var showSecret by remember(field.id) { mutableStateOf(is16DigitGrouped) }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (field.key == "password" || field.key == "ibanking_pass") {
            Row(
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.fillMaxWidth()
            ) {
                TextButton(
                    onClick = {
                        onValueChange(VaultCryptoEngine.generatePassword(16))
                        showSecret = true
                    },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = PapicColors.TextLink, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Acak Sandi 16 Karakter", color = PapicColors.TextLink, style = PapicType.LabelMedium)
                }
            }
        }

        val keyboardType = remember(field.key, field.fieldType, field.tier) {
            when {
                field.key in setOf(
                    "card_number", "card_cvv", "atm_pin", "tx_pin",
                    "nik", "kk_number", "account_number", "card_expiry"
                ) || field.fieldType == FieldType.NUMBER -> KeyboardType.Number
                field.key.contains("phone") -> KeyboardType.Phone
                field.key == "email" -> KeyboardType.Email
                field.fieldType == FieldType.URL || field.key == "website" -> KeyboardType.Uri
                field.tier != SensitivityTier.STANDARD -> KeyboardType.Password
                else -> KeyboardType.Text
            }
        }

        val effectiveOnValueChange: (String) -> Unit = { raw ->
            when (field.key) {
                "card_number", "nik", "kk_number" -> onValueChange(raw.filter { it.isDigit() }.take(16))
                "card_cvv" -> onValueChange(raw.filter { it.isDigit() }.take(4))
                "atm_pin", "tx_pin" -> onValueChange(raw.filter { it.isDigit() }.take(8))
                "account_number" -> onValueChange(raw.filter { it.isDigit() || it == '-' || it == ' ' }.take(24))
                "card_expiry" -> {
                    val digits = raw.filter { it.isDigit() }.take(4)
                    val formatted = if (digits.length > 2) "${digits.substring(0, 2)}/${digits.substring(2)}" else digits
                    onValueChange(formatted)
                }
                else -> onValueChange(raw)
            }
        }

        val normalizedValue = if (is16DigitGrouped) field.value.filter { it.isDigit() }.take(16) else field.value
        val digitCount = normalizedValue.length
        val is16DigitError = is16DigitGrouped && digitCount in 1..15
        val helperText = if (is16DigitGrouped) {
            when {
                digitCount == 0 -> "16 digit (otomatis spasi setiap 4 angka)"
                digitCount == 16 -> "16/16 digit valid ✓"
                else -> "Wajib 16 digit ($digitCount/16)"
            }
        } else null

        PapicTextField(
            value = normalizedValue,
            onValueChange = effectiveOnValueChange,
            label = field.label,
            placeholder = field.placeholder,
            isSecret = field.tier != SensitivityTier.STANDARD,
            secretVisible = showSecret,
            onToggleSecret = { showSecret = !showSecret },
            singleLine = field.fieldType != FieldType.MULTILINE && field.key != "seed_phrase",
            maxLines = if (field.fieldType == FieldType.MULTILINE || field.key == "seed_phrase") 4 else 1,
            isError = is16DigitError,
            helperText = helperText,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            visualTransformation = if (is16DigitGrouped) FourDigitGroupVisualTransformation else null,
            useMonospace = field.tier != SensitivityTier.STANDARD || field.fieldType == FieldType.NUMBER
        )

        // Quick-suffix chips for Email fields (@gmail.com, @yahoo.com, @outlook.com, @icloud.com)
        if (field.key == "email") {
            QuickSuffixRow(
                suffixes = listOf("@gmail.com", "@yahoo.com", "@outlook.com", "@icloud.com"),
                currentValue = field.value,
                onAppend = { suffix ->
                    val base = field.value.substringBefore("@").trim()
                    onValueChange(if (base.isNotEmpty()) "$base$suffix" else suffix)
                }
            )
        }

        // Quick-suffix chips for Website / URL fields (.com, .id, .co.id, .org)
        if (field.fieldType == FieldType.URL || field.key == "website") {
            QuickSuffixRow(
                suffixes = listOf(".com", ".id", ".co.id", ".org", "https://"),
                currentValue = field.value,
                onAppend = { suffix ->
                    if (suffix == "https://") {
                        if (!field.value.startsWith("http")) onValueChange("https://${field.value.trim()}")
                    } else if (!field.value.endsWith(suffix)) {
                        onValueChange("${field.value.trim()}$suffix")
                    }
                }
            )
        }
    }
}

@Composable
private fun QuickSuffixRow(
    suffixes: List<String>,
    currentValue: String,
    onAppend: (String) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
    ) {
        suffixes.forEach { suffix ->
            Box(
                modifier = Modifier
                    .clip(PapicRadius.Pill)
                    .background(PapicColors.SurfaceCardStrong)
                    .border(1.dp, PapicColors.BorderSubtle, PapicRadius.Pill)
                    .clickable { onAppend(suffix) }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(suffix, style = PapicType.LabelMedium.copy(color = PapicColors.TextLink))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CredentialDetailScreen(
    credential: CredentialEntity,
    activeProfileName: String,
    sessionManager: VaultSessionManager,
    onClose: () -> Unit,
    onEdit: () -> Unit
) {
    val context = LocalContext.current
    val dao = remember(sessionManager) { sessionManager.requireDao() }
    val dek = remember(sessionManager) { sessionManager.requireDek() }
    val scope = rememberCoroutineScope()

    // Selectively block screenshots ONLY while viewing sensitive credential details
    SecureScreenEffect(enabled = true)
    BackHandler { onClose() }

    val attachments by dao.observeAttachmentsForOwner(credential.id).collectAsState(initial = emptyList())
    var decryptedFields by remember { mutableStateOf<List<DecryptedField>>(emptyList()) }
    var revealedFieldIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var revealCardSecrets by remember { mutableStateOf(false) }
    var isFav by remember(credential.id, credential.isFavorite) { mutableStateOf(credential.isFavorite) }
    var showDeleteSheet by remember { mutableStateOf(false) }
    var attachmentError by remember { mutableStateOf<String?>(null) }
    var previewImageBytes by remember { mutableStateOf<ByteArray?>(null) }

    val cat = remember(credential.categoryType) { CredentialTemplates.resolveCategory(credential.categoryType) }

    val attachmentPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                var displayName = "lampiran"
                var byteSize = 0L
                context.contentResolver.query(uri, null, null, null, null)?.use { c ->
                    val nameIdx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = c.getColumnIndex(OpenableColumns.SIZE)
                    if (c.moveToFirst()) {
                        if (nameIdx >= 0) displayName = c.getString(nameIdx) ?: displayName
                        if (sizeIdx >= 0) byteSize = c.getLong(sizeIdx)
                    }
                }
                if (byteSize > 15L * 1024L * 1024L) throw IllegalArgumentException("Ukuran berkas melebihi batas 15 MB.")
                val mime = context.contentResolver.getType(uri) ?: "application/octet-stream"
                val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: throw IllegalStateException("Gagal membaca berkas.")
                if (rawBytes.size > 15 * 1024 * 1024) throw IllegalArgumentException("Ukuran berkas melebihi batas 15 MB.")
                val bytes = if (mime.startsWith("image/") && rawBytes.size > 1_500_000) {
                    val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size)
                    if (decoded != null) {
                        val scale = minOf(1f, 1920f / maxOf(decoded.width, decoded.height))
                        val scaled = if (scale < 1f) Bitmap.createScaledBitmap(decoded, (decoded.width * scale).toInt().coerceAtLeast(1), (decoded.height * scale).toInt().coerceAtLeast(1), true) else decoded
                        val baos = ByteArrayOutputStream()
                        scaled.compress(Bitmap.CompressFormat.JPEG, 82, baos)
                        if (scaled !== decoded) scaled.recycle()
                        decoded.recycle()
                        baos.toByteArray()
                    } else rawBytes
                } else rawBytes

                val blobId = UUID.randomUUID().toString()
                val sha = sessionManager.blobStore.writeEncryptedBlob(blobId, bytes, dek)
                dao.upsertAttachment(
                    AttachmentEntity(
                        id = blobId, profileId = credential.profileId, ownerType = "CREDENTIAL",
                        ownerId = credential.id, displayName = displayName, mimeType = mime,
                        byteSize = bytes.size.toLong(), sha256Plaintext = sha, createdAt = System.currentTimeMillis()
                    )
                )
                sessionManager.markDataModified("UPDATE", "Tambah Lampiran: $displayName", credential.title)
                attachmentError = null
            }.onFailure { err -> attachmentError = err.message ?: "Gagal mengenkripsi lampiran." }
        }
    }

    LaunchedEffect(credential.id) {
        val dbFields = dao.getFieldsForCredential(credential.id)
        decryptedFields = dbFields.map { f ->
            val value = if (f.encValue != null) {
                runCatching {
                    VaultCryptoEngine.decryptStringField(f.encValue, dek, "FIELD|${credential.profileId}|${credential.id}|${f.fieldKey}")
                }.getOrDefault("[Gagal dekripsi]")
            } else f.plainValue.orEmpty()
            DecryptedField(
                id = f.id, fieldKey = f.fieldKey, fieldLabel = f.fieldLabel,
                fieldType = runCatching { FieldType.valueOf(f.fieldType) }.getOrDefault(FieldType.TEXT),
                tier = runCatching { SensitivityTier.valueOf(f.sensitivityTier) }.getOrDefault(SensitivityTier.STANDARD),
                value = value,
                maskedHint = f.maskedHint.ifEmpty { CredentialTemplates.maskValue(value, SensitivityTier.MASKED, f.fieldKey) },
                sortOrder = f.sortOrder
            )
        }
    }

    // Auto-hide revealed secrets after 30 seconds
    LaunchedEffect(revealedFieldIds, revealCardSecrets) {
        if (revealedFieldIds.isNotEmpty() || revealCardSecrets) {
            delay(30_000L)
            revealedFieldIds = emptySet()
            revealCardSecrets = false
        }
    }

    fun fieldVal(key: String): String = decryptedFields.firstOrNull { it.fieldKey == key }?.value.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(horizontal = PapicSpacing.S5, vertical = 14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            PapicGlassIconButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Kembali",
                onClick = onClose
            )
            Row {
                IconButton(
                    onClick = {
                        val next = !isFav
                        isFav = next
                        scope.launch {
                            dao.setCredentialFavorite(credential.id, next, System.currentTimeMillis())
                        }
                    }
                ) {
                    Icon(
                        imageVector = if (isFav) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                        contentDescription = if (isFav) "Hapus dari Favorit" else "Tambah ke Favorit",
                        tint = if (isFav) PapicColors.WarningMain else PapicColors.TextPrimary
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = PapicColors.TextPrimary)
                }
                IconButton(onClick = { showDeleteSheet = true }) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus", tint = PapicColors.ErrorMain)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 48.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BrandAvatarTile(title = credential.title, subtitle = credential.subtitlePreview, category = cat, size = 50.dp)
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(credential.title, style = PapicType.HeadingLarge)
                        Spacer(Modifier.height(4.dp))
                        PapicStatusChip(
                            label = if (cat == CredentialCategory.CUSTOM && credential.customCategoryName.isNotBlank()) credential.customCategoryName else cat.label,
                            dotColor = PapicColors.InteractiveFocus,
                            containerColor = PapicColors.InfoContainer,
                            textColor = PapicColors.InfoOnContainer
                        )
                    }
                }
            }

            // Minimalist Portrait Card Silhouette with 1-tap Copy on Number & CVC
            if (cat == CredentialCategory.CARD) {
                item {
                    val cardNumRaw = fieldVal("card_number").filter { it.isDigit() }
                    val cvvRaw = fieldVal("card_cvv")
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        VirtualCard3D(
                            bankName = fieldVal("bank_name").ifBlank { credential.title },
                            cardNumber = cardNumRaw,
                            cardholder = fieldVal("cardholder"),
                            expiry = fieldVal("card_expiry"),
                            cvv = cvvRaw,
                            network = fieldVal("card_network"),
                            atmPin = fieldVal("atm_pin"),
                            revealSecrets = revealCardSecrets,
                            onToggleReveal = { revealCardSecrets = !revealCardSecrets },
                            onCopyCardNumber = {
                                if (cardNumRaw.isNotEmpty()) {
                                    sessionManager.copySensitiveToClipboard("${credential.title} · Nomor Kartu", cardNumRaw)
                                }
                            },
                            onCopyCvv = {
                                if (cvvRaw.isNotEmpty()) {
                                    sessionManager.copySensitiveToClipboard("${credential.title} · CVC", cvvRaw)
                                }
                            }
                        )
                        Text(
                            text = "Ketuk nomor kartu atau CVC pada kartu untuk langsung menyalin",
                            style = PapicType.LabelSmall
                        )
                    }
                }
            }

            items(decryptedFields, key = { it.id }) { field ->
                val isRevealed = field.tier == SensitivityTier.STANDARD || field.id in revealedFieldIds
                val formattedRevealed = if (field.fieldKey in setOf("card_number", "nik", "kk_number")) {
                    field.value.filter { it.isDigit() }.chunked(4).joinToString(" ").ifEmpty { field.value }
                } else field.value
                val displayText = if (isRevealed) formattedRevealed else field.maskedHint

                PapicCard(modifier = Modifier.fillMaxWidth()) {
                    Text(field.fieldLabel, style = PapicType.LabelMedium.copy(color = PapicColors.TextTertiary))
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = displayText,
                            style = if (field.tier != SensitivityTier.STANDARD || field.fieldType == FieldType.NUMBER) PapicType.Mono else PapicType.BodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        if (field.tier != SensitivityTier.STANDARD) {
                            IconButton(
                                onClick = {
                                    revealedFieldIds = if (isRevealed) revealedFieldIds - field.id else revealedFieldIds + field.id
                                }
                            ) {
                                Icon(
                                    if (isRevealed) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (isRevealed) "Sembunyikan" else "Tampilkan",
                                    tint = PapicColors.TextSecondary
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                sessionManager.copySensitiveToClipboard("${credential.title} · ${field.fieldLabel}", field.value)
                            }
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Salin", tint = PapicColors.InteractiveFocus)
                        }
                    }
                }
            }

            // Encrypted Attachments Section
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Lampiran Terenkripsi (${attachments.size}/5)", style = PapicType.HeadingSmall)
                    if (attachments.size < 5) {
                        TextButton(
                            onClick = {
                                sessionManager.suppressNextBackgroundLock = true
                                attachmentPicker.launch(arrayOf("image/jpeg", "image/png", "image/webp", "application/pdf"))
                            }
                        ) {
                            Icon(Icons.Rounded.AttachFile, contentDescription = null, tint = PapicColors.TextLink, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Tambah File", color = PapicColors.TextLink)
                        }
                    }
                }
                if (attachmentError != null) {
                    Text(attachmentError!!, style = PapicType.BodySmall.copy(color = PapicColors.ErrorOnContainer))
                }
            }

            items(attachments, key = { it.id }) { att ->
                PapicCard(
                    onClick = {
                        if (att.mimeType.startsWith("image/")) {
                            scope.launch { previewImageBytes = sessionManager.blobStore.readDecryptedBlob(att.id, dek) }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = PapicColors.AccentSecondary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(att.displayName, style = PapicType.LabelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${att.byteSize / 1024} KB · Terenkripsi Lokal", style = PapicType.LabelSmall)
                        }
                        IconButton(
                            onClick = {
                                scope.launch {
                                    sessionManager.blobStore.deleteBlob(att.id)
                                    dao.deleteAttachment(att.id)
                                    sessionManager.markDataModified("DELETE", "Hapus Lampiran: ${att.displayName}", credential.title)
                                }
                            }
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus Lampiran", tint = PapicColors.ErrorMain)
                        }
                    }
                }
            }
        }
    }

    if (previewImageBytes != null) {
        val bmp = remember(previewImageBytes) { BitmapFactory.decodeByteArray(previewImageBytes, 0, previewImageBytes!!.size) }
        ModalBottomSheet(
            onDismissRequest = { previewImageBytes = null },
            containerColor = PapicColors.SurfaceModal,
            shape = PapicRadius.Xl
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp)
            ) {
                Text("Pratinjau Dokumen Terenkripsi", style = PapicType.HeadingSmall)
                Spacer(Modifier.height(14.dp))
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Pratinjau lampiran",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(360.dp)
                            .clip(PapicRadius.Md)
                    )
                }
            }
        }
    }

    if (showDeleteSheet) {
        ModalBottomSheet(
            onDismissRequest = { showDeleteSheet = false },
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
                Text("Hapus Kredensial?", style = PapicType.HeadingMedium)
                Text("Data \"${credential.title}\" beserta seluruh lampirannya akan dihapus permanen.", style = PapicType.BodySmall)
                PapicDangerButton(
                    text = "Hapus Permanen",
                    onClick = {
                        scope.launch {
                            attachments.forEach { sessionManager.blobStore.deleteBlob(it.id) }
                            dao.deleteCredential(credential.id)
                            sessionManager.markDataModified("DELETE", "Hapus ${cat.shortLabel}: ${credential.title}", activeProfileName)
                            showDeleteSheet = false
                            onClose()
                        }
                    }
                )
            }
        }
    }
}
