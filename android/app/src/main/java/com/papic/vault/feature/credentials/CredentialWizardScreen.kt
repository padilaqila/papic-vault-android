package com.papic.vault.feature.credentials

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.papic.vault.core.crypto.VaultCryptoEngine
import com.papic.vault.core.database.CredentialEntity
import com.papic.vault.core.database.CredentialFieldEntity
import com.papic.vault.core.designsystem.BrandAvatarTile
import com.papic.vault.core.designsystem.PapicCard
import com.papic.vault.core.designsystem.PapicColors
import com.papic.vault.core.designsystem.PapicGlassIconButton
import com.papic.vault.core.designsystem.PapicPrimaryButton
import com.papic.vault.core.designsystem.PapicRadius
import com.papic.vault.core.designsystem.PapicSecondaryButton
import com.papic.vault.core.designsystem.PapicSpacing
import com.papic.vault.core.designsystem.PapicTextField
import com.papic.vault.core.designsystem.PapicType
import com.papic.vault.core.designsystem.VirtualCard3D
import com.papic.vault.core.designsystem.tr
import com.papic.vault.core.model.CredentialCategory
import com.papic.vault.core.model.CredentialTemplates
import com.papic.vault.core.model.FieldType
import com.papic.vault.core.model.SensitivityTier
import com.papic.vault.core.model.VaultInputValidator
import com.papic.vault.core.session.VaultSessionManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID

internal data class EditableFieldState(
    val id: String,
    val key: String,
    val label: String,
    val value: String,
    val fieldType: FieldType,
    val tier: SensitivityTier,
    val placeholder: String = "",
    val isAdvanced: Boolean = false,
    val prompt: String = "",
    val helper: String = "",
    val isRequired: Boolean = false,
    val quickPicks: List<String> = emptyList()
)

private sealed interface WizardPage {
    data object Title : WizardPage
    data object CustomCategory : WizardPage
    data class Field(val fieldId: String) : WizardPage
    data object Review : WizardPage
}

private val WizardFourDigitVisualTransformation = VisualTransformation { text ->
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun CredentialWizardScreen(
    category: CredentialCategory,
    existing: CredentialEntity?,
    profileId: String,
    sessionManager: VaultSessionManager,
    onClose: () -> Unit
) {
    val dao = remember(sessionManager) { sessionManager.requireDao() }
    val dek = remember(sessionManager) { sessionManager.requireDek() }
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val usesAutoTitle = remember(category) { CredentialTemplates.usesAutoTitle(category) }

    var customTitle by remember { mutableStateOf(existing?.title ?: "") }
    var userEditedTitle by remember { mutableStateOf(existing != null) }
    var customCatName by remember { mutableStateOf(existing?.customCategoryName ?: "") }
    var isFavorite by remember { mutableStateOf(existing?.isFavorite ?: false) }
    val fields = remember { mutableStateListOf<EditableFieldState>() }
    var loaded by remember { mutableStateOf(false) }

    // Navigation state: currentStepIndex walks through primary wizard pages;
    // editingSingleFieldId lets user tap any field from Review -> edit in full-screen -> return to Review!
    var currentStepIndex by remember { mutableIntStateOf(0) }
    var navigatingForward by remember { mutableStateOf(true) }
    var editingSingleFieldId by remember { mutableStateOf<String?>(null) }
    var showAddCustomFieldSheet by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var saveError by remember { mutableStateOf<String?>(null) }
    var duplicateConfirmed by remember { mutableStateOf(false) }

    val profileCredentials by dao.observeCredentialsForProfile(profileId).collectAsState(initial = emptyList())

    LaunchedEffect(existing?.id, category) {
        if (!loaded) {
            val templates = CredentialTemplates.fieldsFor(category)
            val templatesByKey = templates.associateBy { it.key }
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
                            isAdvanced = tpl?.isAdvanced == true && decrypted.isBlank(),
                            prompt = tpl?.prompt.orEmpty(),
                            helper = tpl?.helper.orEmpty(),
                            isRequired = tpl?.isRequired == true,
                            quickPicks = tpl?.quickPicks.orEmpty()
                        )
                    )
                }
                templates.filter { it.key !in existingKeys }.forEach { tpl ->
                    fields.add(
                        EditableFieldState(
                            id = UUID.randomUUID().toString(),
                            key = tpl.key,
                            label = tpl.label,
                            value = "",
                            fieldType = tpl.fieldType,
                            tier = tpl.tier,
                            placeholder = tpl.placeholder,
                            isAdvanced = tpl.isAdvanced,
                            prompt = tpl.prompt,
                            helper = tpl.helper,
                            isRequired = tpl.isRequired,
                            quickPicks = tpl.quickPicks
                        )
                    )
                }
            } else {
                templates.forEach { tpl ->
                    fields.add(
                        EditableFieldState(
                            id = UUID.randomUUID().toString(),
                            key = tpl.key,
                            label = tpl.label,
                            value = "",
                            fieldType = tpl.fieldType,
                            tier = tpl.tier,
                            placeholder = tpl.placeholder,
                            isAdvanced = tpl.isAdvanced,
                            prompt = tpl.prompt,
                            helper = tpl.helper,
                            isRequired = tpl.isRequired,
                            quickPicks = tpl.quickPicks
                        )
                    )
                }
            }
            loaded = true
            // When editing an existing credential, jump straight to Review so user can pick any field to edit immediately
            if (existing != null) {
                val primaryCount = buildPrimaryPages(category, usesAutoTitle, fields).size
                currentStepIndex = (primaryCount - 1).coerceAtLeast(0)
            }
        }
    }

    if (!loaded) {
        Box(modifier = Modifier.fillMaxSize())
        return
    }

    val primaryPages = remember(category, usesAutoTitle, fields.size, fields.map { it.id to it.isAdvanced }) {
        buildPrimaryPages(category, usesAutoTitle, fields)
    }

    val safeStepIndex = currentStepIndex.coerceIn(0, primaryPages.lastIndex)
    val activePage: WizardPage = if (editingSingleFieldId != null) {
        WizardPage.Field(editingSingleFieldId!!)
    } else {
        primaryPages[safeStepIndex]
    }

    fun fieldVal(key: String): String = fields.firstOrNull { it.key == key }?.value.orEmpty()
    val fieldMap = fields.associate { it.key to it.value }
    val derivedTitle = remember(category, fieldMap) {
        CredentialTemplates.deriveSmartTitle(category, fieldMap)
    }
    val effectiveTitle = when {
        !usesAutoTitle -> customTitle.trim()
        userEditedTitle && customTitle.isNotBlank() -> customTitle.trim()
        derivedTitle.isNotBlank() -> derivedTitle
        else -> customTitle.trim()
    }

    // Sync auto-title into customTitle until user edits it manually
    LaunchedEffect(derivedTitle, userEditedTitle) {
        if (usesAutoTitle && !userEditedTitle) {
            customTitle = derivedTitle
        }
    }

    fun goBack() {
        if (editingSingleFieldId != null) {
            navigatingForward = false
            editingSingleFieldId = null
            keyboardController?.hide()
        } else if (safeStepIndex > 0) {
            navigatingForward = false
            currentStepIndex = safeStepIndex - 1
        } else {
            onClose()
        }
    }

    fun goNext() {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (editingSingleFieldId != null) {
            navigatingForward = true
            editingSingleFieldId = null
            keyboardController?.hide()
        } else if (safeStepIndex < primaryPages.lastIndex) {
            navigatingForward = true
            currentStepIndex = safeStepIndex + 1
            if (primaryPages[currentStepIndex] is WizardPage.Review) {
                keyboardController?.hide()
            }
        }
    }

    BackHandler { goBack() }

    val progressFraction by animateFloatAsState(
        targetValue = if (editingSingleFieldId != null) 1f
        else (safeStepIndex + 1).toFloat() / primaryPages.size.coerceAtLeast(1).toFloat(),
        animationSpec = tween(260),
        label = "wizardProgress"
    )

    val nonBlankFieldsSnapshot = fields.filter { it.value.trim().isNotEmpty() }

    val candidateSubtitle = remember(category, nonBlankFieldsSnapshot) {
        when (category) {
            CredentialCategory.CARD -> {
                val num = nonBlankFieldsSnapshot.firstOrNull { it.key == "card_number" }?.value.orEmpty()
                if (num.isNotBlank()) CredentialTemplates.formatCardNumber(num, masked = true)
                else nonBlankFieldsSnapshot.firstOrNull { it.key == "bank_name" }?.value.orEmpty()
            }
            CredentialCategory.SOCIAL_MEDIA -> {
                val handle = nonBlankFieldsSnapshot.firstOrNull { it.key == "username" }?.value.orEmpty()
                val mail = nonBlankFieldsSnapshot.firstOrNull { it.key == "email" }?.value.orEmpty()
                val phone = nonBlankFieldsSnapshot.firstOrNull { it.key == "phone" }?.value.orEmpty()
                listOf(handle, mail, phone).firstOrNull { it.isNotBlank() }.orEmpty()
            }
            CredentialCategory.EMAIL -> nonBlankFieldsSnapshot.firstOrNull { it.key == "email" }?.value.orEmpty()
            CredentialCategory.BANK -> {
                val acc = nonBlankFieldsSnapshot.firstOrNull { it.key == "account_number" }
                val uid = nonBlankFieldsSnapshot.firstOrNull { it.key == "ibanking_id" }?.value.orEmpty()
                when {
                    acc != null -> CredentialTemplates.maskValue(acc.value, acc.tier, acc.key)
                    uid.isNotBlank() -> uid
                    else -> ""
                }
            }
            else -> nonBlankFieldsSnapshot.firstOrNull { it.tier == SensitivityTier.STANDARD }?.value
                ?: nonBlankFieldsSnapshot.firstOrNull { it.tier == SensitivityTier.MASKED }?.let {
                    CredentialTemplates.maskValue(it.value, it.tier, it.key)
                }.orEmpty()
        }
    }

    val duplicateMatch = remember(profileCredentials, effectiveTitle, candidateSubtitle, category, existing?.id) {
        if (effectiveTitle.isBlank() && candidateSubtitle.isBlank()) null
        else profileCredentials.firstOrNull { other ->
            other.id != existing?.id && VaultInputValidator.isDuplicateCredential(
                candidateTitle = effectiveTitle,
                candidateCategory = category.name,
                candidateSubtitle = candidateSubtitle,
                existingTitle = other.title,
                existingCategory = other.categoryType,
                existingSubtitle = other.subtitlePreview
            )
        }
    }

    // Reset explicit duplicate confirmation whenever user edits title or fields
    LaunchedEffect(effectiveTitle, candidateSubtitle) {
        duplicateConfirmed = false
        saveError = null
    }

    val validationErrorGlobal = remember(fields.toList(), effectiveTitle) {
        val fieldErr = fields.firstNotNullOfOrNull { f ->
            VaultInputValidator.validateField(f.key, f.fieldType, f.value, isRequired = f.isRequired)
        }
        when {
            fieldErr != null -> fieldErr
            effectiveTitle.isBlank() -> "Judul atau data utama belum diisi."
            fields.none { it.value.trim().isNotEmpty() } -> "Minimal isi 1 kolom data sebelum menyimpan."
            else -> null
        }
    }

    fun saveCredential() {
        if (saving || validationErrorGlobal != null) return
        if (duplicateMatch != null && !duplicateConfirmed) {
            duplicateConfirmed = true
            return
        }
        val finalTitle = VaultInputValidator.sanitizeSingleLine(effectiveTitle, VaultInputValidator.MAX_TITLE_LENGTH).trim()
        if (finalTitle.isEmpty()) {
            saveError = "Judul tidak boleh kosong."
            return
        }
        saving = true
        saveError = null
        scope.launch {
            runCatching {
                val now = System.currentTimeMillis()
                val credId = existing?.id ?: UUID.randomUUID().toString()
                val nonBlankFields = fields.mapNotNull { f ->
                    val cleaned = VaultInputValidator.sanitizeFieldValue(f.key, f.fieldType, f.tier, f.value).trim()
                    if (cleaned.isEmpty()) null else f.copy(value = cleaned)
                }
                require(nonBlankFields.isNotEmpty()) { "Minimal 1 kolom data wajib diisi." }

                val subtitle = candidateSubtitle.ifBlank { category.label }
                val cleanCustomCat = VaultInputValidator.sanitizeSingleLine(customCatName, 40).trim()

                val entity = CredentialEntity(
                    id = credId,
                    profileId = profileId,
                    categoryType = category.name,
                    customCategoryName = cleanCustomCat,
                    title = finalTitle,
                    subtitlePreview = VaultInputValidator.sanitizeSingleLine(subtitle, 60).trim(),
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
                        fieldLabel = VaultInputValidator.sanitizeSingleLine(f.label, VaultInputValidator.MAX_CUSTOM_LABEL_LENGTH).trim(),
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
                    "${if (existing == null) "Tambah" else "Edit"} ${category.shortLabel}: $finalTitle"
                )
            }.onSuccess {
                saving = false
                onClose()
            }.onFailure { err ->
                saving = false
                saveError = err.message ?: "Gagal menyimpan data terenkripsi."
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = PapicSpacing.S5, vertical = 12.dp)
    ) {
        // ─── Top Wizard Bar ──────────────────────────────────────────────────
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            PapicGlassIconButton(
                icon = if (safeStepIndex == 0 && editingSingleFieldId == null) Icons.Rounded.Close else Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = tr("Kembali", "Back"),
                onClick = { goBack() }
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = category.label,
                        style = PapicType.LabelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (editingSingleFieldId != null) tr("Edit Kolom", "Edit Field")
                        else if (activePage is WizardPage.Review) tr("Ringkasan", "Summary")
                        else "${safeStepIndex + 1} / ${primaryPages.size - 1}",
                        style = PapicType.LabelSmall.copy(color = PapicColors.TextTertiary)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(PapicRadius.Pill)
                        .background(PapicColors.BorderSubtle)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressFraction.coerceIn(0.05f, 1f))
                            .height(4.dp)
                            .clip(PapicRadius.Pill)
                            .background(PapicColors.InteractiveFocus)
                    )
                }
            }
            Spacer(Modifier.width(6.dp))
            IconButton(onClick = { isFavorite = !isFavorite }) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                    contentDescription = tr("Favorit", "Favorite"),
                    tint = if (isFavorite) PapicColors.WarningMain else PapicColors.TextSecondary
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // ─── Animated Full-Screen Step Content ───────────────────────────────
        AnimatedContent(
            targetState = activePage,
            transitionSpec = {
                if (navigatingForward) {
                    (slideInHorizontally(tween(240)) { it / 3 } + fadeIn(tween(200)))
                        .togetherWith(slideOutHorizontally(tween(200)) { -it / 4 } + fadeOut(tween(150)))
                } else {
                    (slideInHorizontally(tween(240)) { -it / 3 } + fadeIn(tween(200)))
                        .togetherWith(slideOutHorizontally(tween(200)) { it / 4 } + fadeOut(tween(150)))
                }
            },
            label = "wizardPageTransition",
            modifier = Modifier.weight(1f)
        ) { page ->
            when (page) {
                is WizardPage.Title -> {
                    val quickPicks = when (category) {
                        CredentialCategory.LOGIN -> listOf("GitHub", "Netflix", "Shopee", "Tokopedia", "Spotify", "Microsoft", "Discord")
                        else -> emptyList()
                    }
                    val promptText = when (category) {
                        CredentialCategory.LOGIN -> tr("Nama aplikasi atau website?", "App or website name?")
                        CredentialCategory.PERSONAL_INFO -> tr("Info pribadi milik siapa?", "Whose personal info is this?")
                        CredentialCategory.CUSTOM -> tr("Apa judul data kustom ini?", "Title for this custom record?")
                        else -> tr("Beri nama item ini", "Name this item")
                    }
                    val placeholderText = when (category) {
                        CredentialCategory.LOGIN -> "Contoh: GitHub, Netflix, Shopee..."
                        CredentialCategory.PERSONAL_INFO -> "Contoh: Kontak Ibu, Alamat Rumah..."
                        CredentialCategory.CUSTOM -> "Contoh: Sertifikat Rumah, BPKB..."
                        else -> "Masukkan nama..."
                    }
                    SingleStepInputPage(
                        stepKey = "title",
                        eyebrow = tr("WAJIB", "REQUIRED"),
                        isRequired = true,
                        prompt = promptText,
                        helper = tr("Tekan Enter di keyboard untuk langsung lanjut ke kolom berikutnya.", "Press Enter on your keyboard to move to the next field."),
                        value = customTitle,
                        placeholder = placeholderText,
                        previewTitle = customTitle,
                        previewSubtitle = "",
                        category = category,
                        fieldKey = "title",
                        fieldType = FieldType.TEXT,
                        tier = SensitivityTier.STANDARD,
                        quickPicks = quickPicks,
                        isEditingFromReview = false,
                        isLastBeforeReview = safeStepIndex == primaryPages.lastIndex - 1,
                        cardPreviewData = null,
                        onValueChange = {
                            customTitle = VaultInputValidator.sanitizeSingleLine(it, VaultInputValidator.MAX_TITLE_LENGTH)
                            userEditedTitle = true
                        },
                        onNext = { goNext() },
                        onSkip = null,
                        onJumpToReview = if (effectiveTitle.isNotBlank()) {
                            {
                                navigatingForward = true
                                currentStepIndex = primaryPages.lastIndex
                                keyboardController?.hide()
                            }
                        } else null
                    )
                }

                is WizardPage.CustomCategory -> {
                    SingleStepInputPage(
                        stepKey = "custom_category",
                        eyebrow = tr("OPSIONAL · BISA DILEWATI", "OPTIONAL · SKIPPABLE"),
                        isRequired = false,
                        prompt = tr("Termasuk kategori apa?", "Which category does this belong to?"),
                        helper = tr("Kelompokkan data kustom Anda agar mudah ditemukan.", "Group your custom record for quick search."),
                        value = customCatName,
                        placeholder = "Contoh: Properti, Kendaraan, Lisensi...",
                        previewTitle = effectiveTitle,
                        previewSubtitle = customCatName,
                        category = category,
                        fieldKey = "custom_cat",
                        fieldType = FieldType.TEXT,
                        tier = SensitivityTier.STANDARD,
                        quickPicks = listOf("Properti", "Kendaraan", "Lisensi", "Asuransi", "Pekerjaan"),
                        isEditingFromReview = false,
                        isLastBeforeReview = safeStepIndex == primaryPages.lastIndex - 1,
                        cardPreviewData = null,
                        onValueChange = { customCatName = VaultInputValidator.sanitizeSingleLine(it, 40) },
                        onNext = { goNext() },
                        onSkip = { goNext() },
                        onJumpToReview = null
                    )
                }

                is WizardPage.Field -> {
                    val idx = fields.indexOfFirst { it.id == page.fieldId }
                    if (idx < 0) {
                        Box(Modifier.fillMaxSize())
                    } else {
                        val field = fields[idx]
                        val cardPreview = if (category == CredentialCategory.CARD) {
                            CardPreviewSnapshot(
                                bankName = fieldVal("bank_name").ifBlank { effectiveTitle },
                                cardNumber = fieldVal("card_number"),
                                cardholder = fieldVal("cardholder"),
                                expiry = fieldVal("card_expiry"),
                                cvv = fieldVal("card_cvv"),
                                network = fieldVal("card_network"),
                                atmPin = fieldVal("atm_pin")
                            )
                        } else null

                        SingleStepInputPage(
                            stepKey = field.id,
                            eyebrow = if (field.isRequired) tr("WAJIB", "REQUIRED") else tr("OPSIONAL · BISA DILEWATI", "OPTIONAL · SKIPPABLE"),
                            isRequired = field.isRequired,
                            prompt = field.prompt.ifBlank { field.label },
                            helper = field.helper.ifBlank {
                                if (field.fieldType == FieldType.MULTILINE) tr("Tulis catatan Anda lalu tekan Lanjut.", "Write your note then tap Next.")
                                else tr("Tekan Enter untuk pindah ke halaman berikutnya.", "Press Enter to continue to the next field.")
                            },
                            value = field.value,
                            placeholder = field.placeholder,
                            previewTitle = effectiveTitle.ifBlank { field.value },
                            previewSubtitle = field.value,
                            category = category,
                            fieldKey = field.key,
                            fieldType = field.fieldType,
                            tier = field.tier,
                            quickPicks = field.quickPicks,
                            isEditingFromReview = editingSingleFieldId != null,
                            isLastBeforeReview = editingSingleFieldId == null && safeStepIndex == primaryPages.lastIndex - 1,
                            cardPreviewData = cardPreview,
                            onValueChange = { newVal -> fields[idx] = field.copy(value = newVal) },
                            onNext = { goNext() },
                            onSkip = if (!field.isRequired) { { goNext() } } else null,
                            onJumpToReview = if (editingSingleFieldId == null && effectiveTitle.isNotBlank() && safeStepIndex < primaryPages.lastIndex - 1) {
                                {
                                    navigatingForward = true
                                    currentStepIndex = primaryPages.lastIndex
                                    keyboardController?.hide()
                                }
                            } else null
                        )
                    }
                }

                is WizardPage.Review -> {
                    WizardReviewPage(
                        category = category,
                        usesAutoTitle = usesAutoTitle,
                        title = customTitle,
                        derivedTitle = derivedTitle,
                        onTitleChange = {
                            customTitle = VaultInputValidator.sanitizeSingleLine(it, VaultInputValidator.MAX_TITLE_LENGTH)
                            userEditedTitle = true
                        },
                        fields = fields,
                        validationError = validationErrorGlobal ?: saveError,
                        duplicateWarningTitle = duplicateMatch?.title,
                        duplicateConfirmed = duplicateConfirmed,
                        saving = saving,
                        onEditField = { fieldId ->
                            navigatingForward = true
                            editingSingleFieldId = fieldId
                        },
                        onAddCustomField = { showAddCustomFieldSheet = true },
                        onSave = { saveCredential() }
                    )
                }
            }
        }
    }

    if (showAddCustomFieldSheet) {
        var newLabel by remember { mutableStateOf("") }
        var newType by remember { mutableStateOf(FieldType.TEXT) }
        val cleanNewLabel = VaultInputValidator.sanitizeSingleLine(newLabel, VaultInputValidator.MAX_CUSTOM_LABEL_LENGTH).trim()
        val isDuplicateLabel = cleanNewLabel.isNotEmpty() && fields.any {
            VaultInputValidator.normalizeForComparison(it.label) == VaultInputValidator.normalizeForComparison(cleanNewLabel)
        }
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
                Text(tr("Tambah Field Kustom", "Add Custom Field"), style = PapicType.HeadingMedium)
                PapicTextField(
                    value = newLabel,
                    onValueChange = { newLabel = VaultInputValidator.sanitizeSingleLine(it, VaultInputValidator.MAX_CUSTOM_LABEL_LENGTH) },
                    label = tr("Nama Field", "Field Name"),
                    placeholder = "Contoh: Kode Brankas, Nomor Polis...",
                    isError = isDuplicateLabel,
                    helperText = if (isDuplicateLabel) tr("Nama field sudah digunakan di data ini.", "A field with this name already exists.") else null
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
                    text = tr("Tambahkan & Isi", "Add & Fill"),
                    enabled = cleanNewLabel.isNotEmpty() && !isDuplicateLabel,
                    onClick = {
                        val tier = if (newType == FieldType.SECRET || newType == FieldType.CRITICAL_SECRET) SensitivityTier.MASKED else SensitivityTier.STANDARD
                        val newId = UUID.randomUUID().toString()
                        fields.add(
                            EditableFieldState(
                                id = newId,
                                key = "custom_${System.currentTimeMillis()}",
                                label = cleanNewLabel,
                                value = "",
                                fieldType = newType,
                                tier = tier,
                                isAdvanced = false,
                                prompt = cleanNewLabel
                            )
                        )
                        showAddCustomFieldSheet = false
                        navigatingForward = true
                        editingSingleFieldId = newId
                    }
                )
            }
        }
    }
}

private fun buildPrimaryPages(
    category: CredentialCategory,
    usesAutoTitle: Boolean,
    fields: List<EditableFieldState>
): List<WizardPage> = buildList {
    if (!usesAutoTitle) {
        add(WizardPage.Title)
    }
    if (category == CredentialCategory.CUSTOM) {
        add(WizardPage.CustomCategory)
    }
    fields.filter { !it.isAdvanced }.forEach { f ->
        add(WizardPage.Field(f.id))
    }
    add(WizardPage.Review)
}

private data class CardPreviewSnapshot(
    val bankName: String,
    val cardNumber: String,
    val cardholder: String,
    val expiry: String,
    val cvv: String,
    val network: String,
    val atmPin: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SingleStepInputPage(
    stepKey: String,
    eyebrow: String,
    isRequired: Boolean,
    prompt: String,
    helper: String,
    value: String,
    placeholder: String,
    previewTitle: String,
    previewSubtitle: String,
    category: CredentialCategory,
    fieldKey: String,
    fieldType: FieldType,
    tier: SensitivityTier,
    quickPicks: List<String>,
    isEditingFromReview: Boolean,
    isLastBeforeReview: Boolean,
    cardPreviewData: CardPreviewSnapshot?,
    onValueChange: (String) -> Unit,
    onNext: () -> Unit,
    onSkip: (() -> Unit)?,
    onJumpToReview: (() -> Unit)?
) {
    val focusRequester = remember(stepKey) { FocusRequester() }
    val haptic = LocalHapticFeedback.current
    val is16DigitGrouped = fieldKey in setOf("card_number", "nik", "kk_number")
    val isMultiline = fieldType == FieldType.MULTILINE || fieldKey == "seed_phrase"
    var showSecret by remember(stepKey) { mutableStateOf(is16DigitGrouped || fieldKey == "seed_phrase") }

    // Auto-focus keyboard smoothly after step slide transition settles
    LaunchedEffect(stepKey) {
        delay(120)
        runCatching { focusRequester.requestFocus() }
    }

    val normalizedValue = if (is16DigitGrouped) value.filter { it.isDigit() }.take(16) else value
    val digitCount = normalizedValue.length
    val is16DigitError = is16DigitGrouped && digitCount in 1..15

    // Validate live (only show format errors once user has typed something; required error blocks advancing)
    val liveFormatError = remember(fieldKey, fieldType, normalizedValue, isRequired) {
        if (normalizedValue.isBlank()) null
        else VaultInputValidator.validateField(fieldKey, fieldType, normalizedValue, isRequired = isRequired)
    }

    val canAdvance = when {
        liveFormatError != null -> false
        isRequired -> normalizedValue.trim().isNotEmpty()
        else -> true
    }

    val keyboardType = remember(fieldKey, fieldType, tier) {
        when {
            fieldKey in setOf("card_number", "card_cvv", "atm_pin", "tx_pin", "nik", "kk_number", "account_number", "card_expiry") ||
                fieldType == FieldType.NUMBER -> KeyboardType.Number
            fieldKey.contains("phone") -> KeyboardType.Phone
            fieldKey == "email" || fieldKey == "recovery_email" -> KeyboardType.Email
            fieldType == FieldType.URL || fieldKey == "website" -> KeyboardType.Uri
            tier != SensitivityTier.STANDARD -> KeyboardType.Password
            else -> KeyboardType.Text
        }
    }

    val capitalization = remember(fieldKey, fieldType) {
        when (fieldKey) {
            "cardholder" -> KeyboardCapitalization.Characters
            "platform", "bank_name", "doc_type", "network", "full_name", "account_holder", "title", "custom_cat" -> KeyboardCapitalization.Words
            else -> KeyboardCapitalization.None
        }
    }

    val effectiveOnValueChange: (String) -> Unit = { raw ->
        onValueChange(VaultInputValidator.sanitizeFieldValue(fieldKey, fieldType, tier, raw))
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // Optional Live 3D Card preview for CARD category
            if (cardPreviewData != null) {
                VirtualCard3D(
                    bankName = cardPreviewData.bankName,
                    cardNumber = cardPreviewData.cardNumber,
                    cardholder = cardPreviewData.cardholder,
                    expiry = cardPreviewData.expiry,
                    cvv = cardPreviewData.cvv,
                    network = cardPreviewData.network,
                    atmPin = cardPreviewData.atmPin,
                    revealSecrets = true
                )
                Spacer(Modifier.height(16.dp))
            } else {
                Spacer(Modifier.height(12.dp))
            }

            // Live Brand Avatar + Eyebrow row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BrandAvatarTile(
                    title = previewTitle,
                    subtitle = previewSubtitle,
                    category = category,
                    size = 34.dp
                )
                Box(
                    modifier = Modifier
                        .clip(PapicRadius.Pill)
                        .background(if (isRequired) PapicColors.InfoContainer else PapicColors.SurfaceCardStrong)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = eyebrow,
                        style = PapicType.LabelSmall.copy(
                            color = if (isRequired) PapicColors.InfoOnContainer else PapicColors.TextTertiary,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.6.sp
                        )
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // Large Conversational Prompt
            Text(
                text = prompt,
                style = PapicType.DisplayMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 26.sp,
                    lineHeight = 32.sp
                )
            )

            if (helper.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = helper,
                    style = PapicType.BodyMedium
                )
            }

            Spacer(Modifier.height(24.dp))

            // ─── Modern Focused Large Input Box ──────────────────────────────
            val isSecret = tier != SensitivityTier.STANDARD
            val useMono = isSecret || fieldType == FieldType.NUMBER || is16DigitGrouped
            val inputBorderColor = when {
                is16DigitError || liveFormatError != null -> PapicColors.ErrorMain
                normalizedValue.isNotEmpty() -> PapicColors.InteractiveFocus
                else -> PapicColors.BorderStrong
            }

            Row(
                verticalAlignment = if (isMultiline) Alignment.Top else Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = if (isMultiline) 112.dp else 64.dp)
                    .clip(PapicRadius.Lg)
                    .background(PapicColors.SurfaceCardStrong)
                    .border(1.5.dp, inputBorderColor, PapicRadius.Lg)
                    .padding(horizontal = 18.dp, vertical = if (isMultiline) 16.dp else 14.dp)
            ) {
                BasicTextField(
                    value = normalizedValue,
                    onValueChange = effectiveOnValueChange,
                    singleLine = !isMultiline,
                    maxLines = if (isMultiline) 6 else 1,
                    textStyle = (if (useMono) PapicType.Mono.copy(fontSize = 19.sp, lineHeight = 26.sp) else PapicType.HeadingMedium.copy(fontWeight = FontWeight.Normal, fontSize = 20.sp, lineHeight = 27.sp))
                        .copy(color = PapicColors.TextPrimary),
                    cursorBrush = SolidColor(PapicColors.InteractiveFocus),
                    visualTransformation = when {
                        isSecret && !showSecret -> PasswordVisualTransformation()
                        is16DigitGrouped -> WizardFourDigitVisualTransformation
                        else -> VisualTransformation.None
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = keyboardType,
                        capitalization = capitalization,
                        imeAction = if (isMultiline) ImeAction.Default else if (isEditingFromReview || isLastBeforeReview) ImeAction.Done else ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { if (canAdvance) onNext() },
                        onDone = { if (canAdvance) onNext() }
                    ),
                    decorationBox = { inner ->
                        Box(modifier = Modifier.fillMaxWidth()) {
                            if (normalizedValue.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    style = (if (useMono) PapicType.Mono.copy(fontSize = 18.sp) else PapicType.HeadingMedium.copy(fontWeight = FontWeight.Normal, fontSize = 19.sp))
                                        .copy(color = PapicColors.TextDisabled)
                                )
                            }
                            inner()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester)
                )

                if (isSecret) {
                    IconButton(
                        onClick = { showSecret = !showSecret },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (showSecret) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = if (showSecret) "Sembunyikan" else "Tampilkan",
                            tint = PapicColors.TextSecondary
                        )
                    }
                }
            }

            // Live helper / format error feedback
            if (is16DigitGrouped) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = when {
                        digitCount == 0 -> tr("16 digit (spasi otomatis tiap 4 angka)", "16 digits (auto-spaced every 4 digits)")
                        digitCount == 16 -> tr("16/16 digit valid ✓", "16/16 digits valid ✓")
                        else -> tr("Wajib 16 digit ($digitCount/16)", "Must be 16 digits ($digitCount/16)")
                    },
                    style = PapicType.LabelMedium.copy(
                        color = when {
                            is16DigitError -> PapicColors.ErrorOnContainer
                            digitCount == 16 -> PapicColors.SuccessOnContainer
                            else -> PapicColors.TextTertiary
                        }
                    )
                )
            } else if (liveFormatError != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = liveFormatError,
                    style = PapicType.LabelMedium.copy(color = PapicColors.ErrorOnContainer)
                )
            }

            // 1-Tap Password Generator for password fields
            if (fieldKey == "password" || fieldKey == "ibanking_pass") {
                Spacer(Modifier.height(14.dp))
                Surface(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onValueChange(VaultCryptoEngine.generatePassword(16))
                        showSecret = true
                    },
                    shape = PapicRadius.Pill,
                    color = PapicColors.InfoContainer,
                    border = BorderStroke(1.dp, PapicColors.InteractiveFocus.copy(alpha = 0.35f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = PapicColors.InfoOnContainer, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = tr("Acak Sandi Kuat (16 Karakter)", "Generate Strong Password (16 chars)"),
                            style = PapicType.LabelMedium.copy(color = PapicColors.InfoOnContainer)
                        )
                    }
                }
            }

            // Quick-Pick Chips (1-tap fills & auto-advances for fast flow!)
            if (quickPicks.isNotEmpty()) {
                Spacer(Modifier.height(18.dp))
                Text(
                    text = tr("Pilihan Cepat", "Quick Picks"),
                    style = PapicType.LabelSmall.copy(color = PapicColors.TextTertiary)
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    quickPicks.forEach { pick ->
                        val selected = normalizedValue.equals(pick, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .clip(PapicRadius.Pill)
                                .background(if (selected) PapicColors.SurfaceInverse else PapicColors.SurfaceCard)
                                .border(
                                    1.dp,
                                    if (selected) PapicColors.SurfaceInverse else PapicColors.BorderDefault,
                                    PapicRadius.Pill
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onValueChange(pick)
                                    onNext()
                                }
                                .padding(horizontal = 14.dp, vertical = 9.dp)
                        ) {
                            Text(
                                text = pick,
                                style = PapicType.LabelMedium.copy(
                                    color = if (selected) PapicColors.TextOnInverse else PapicColors.TextPrimary
                                )
                            )
                        }
                    }
                }
            }

            // Email Domain Suffix Chips
            if (fieldKey == "email" || fieldKey == "recovery_email") {
                Spacer(Modifier.height(14.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    listOf("@gmail.com", "@yahoo.com", "@outlook.com", "@icloud.com").forEach { suffix ->
                        Box(
                            modifier = Modifier
                                .clip(PapicRadius.Pill)
                                .background(PapicColors.SurfaceCardStrong)
                                .border(1.dp, PapicColors.BorderSubtle, PapicRadius.Pill)
                                .clickable {
                                    val base = normalizedValue.substringBefore("@").trim()
                                    onValueChange(if (base.isNotEmpty()) "$base$suffix" else suffix)
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(suffix, style = PapicType.LabelMedium.copy(color = PapicColors.TextLink))
                        }
                    }
                }
            }

            // URL Suffix Chips
            if (fieldType == FieldType.URL || fieldKey == "website") {
                Spacer(Modifier.height(14.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    listOf("https://", ".com", ".id", ".co.id", ".org").forEach { suffix ->
                        Box(
                            modifier = Modifier
                                .clip(PapicRadius.Pill)
                                .background(PapicColors.SurfaceCardStrong)
                                .border(1.dp, PapicColors.BorderSubtle, PapicRadius.Pill)
                                .clickable {
                                    if (suffix == "https://") {
                                        if (!normalizedValue.startsWith("http")) onValueChange("https://${normalizedValue.trim()}")
                                    } else if (!normalizedValue.endsWith(suffix)) {
                                        onValueChange("${normalizedValue.trim()}$suffix")
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(suffix, style = PapicType.LabelMedium.copy(color = PapicColors.TextLink))
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
        }

        // ─── Bottom Action Bar (Always lifted cleanly above keyboard) ────────
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onSkip != null && !isEditingFromReview) {
                    TextButton(onClick = onSkip) {
                        Text(
                            text = tr("Lewati", "Skip"),
                            style = PapicType.LabelLarge.copy(color = PapicColors.TextSecondary)
                        )
                    }
                }
                if (onJumpToReview != null) {
                    TextButton(onClick = onJumpToReview) {
                        Text(
                            text = tr("Ringkasan", "Summary"),
                            style = PapicType.LabelMedium.copy(color = PapicColors.TextLink)
                        )
                    }
                }
            }

            Button(
                onClick = onNext,
                enabled = canAdvance,
                shape = PapicRadius.Pill,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PapicColors.SurfaceInverse,
                    contentColor = PapicColors.TextOnInverse,
                    disabledContainerColor = PapicColors.SurfaceCard,
                    disabledContentColor = PapicColors.TextDisabled
                ),
                contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp)
            ) {
                Text(
                    text = when {
                        isEditingFromReview -> tr("Selesai", "Done")
                        isLastBeforeReview -> tr("Tinjau", "Review")
                        else -> tr("Lanjut", "Next")
                    },
                    style = PapicType.LabelLarge.copy(
                        color = if (canAdvance) PapicColors.TextOnInverse else PapicColors.TextDisabled
                    )
                )
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = if (isEditingFromReview) Icons.Rounded.Check else Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WizardReviewPage(
    category: CredentialCategory,
    usesAutoTitle: Boolean,
    title: String,
    derivedTitle: String,
    onTitleChange: (String) -> Unit,
    fields: List<EditableFieldState>,
    validationError: String?,
    duplicateWarningTitle: String?,
    duplicateConfirmed: Boolean,
    saving: Boolean,
    onEditField: (String) -> Unit,
    onAddCustomField: () -> Unit,
    onSave: () -> Unit
) {
    val filledFields = fields.filter { it.value.trim().isNotEmpty() }
    val emptyFields = fields.filter { it.value.trim().isEmpty() }
    val resolvedRealTitle = title.trim().ifBlank { derivedTitle.trim() }
    val displayTitle = resolvedRealTitle.ifBlank { category.label }
    fun fVal(key: String) = fields.firstOrNull { it.key == key }?.value.orEmpty()

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // Header Preview with Live Brand Avatar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                BrandAvatarTile(
                    title = displayTitle,
                    subtitle = filledFields.firstOrNull()?.value.orEmpty(),
                    category = category,
                    size = 50.dp
                )
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = tr("Siap Disimpan", "Ready to Save"),
                        style = PapicType.LabelSmall.copy(color = PapicColors.SuccessOnContainer)
                    )
                    Text(
                        text = displayTitle,
                        style = PapicType.HeadingMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (category == CredentialCategory.CARD) {
                VirtualCard3D(
                    bankName = fVal("bank_name").ifBlank { displayTitle },
                    cardNumber = fVal("card_number"),
                    cardholder = fVal("cardholder"),
                    expiry = fVal("card_expiry"),
                    cvv = fVal("card_cvv"),
                    network = fVal("card_network"),
                    atmPin = fVal("atm_pin"),
                    revealSecrets = true
                )
            }

            // Editable Display Label / Alias (solves Title vs Bank Name double input cleanly!)
            PapicTextField(
                value = title,
                onValueChange = onTitleChange,
                label = if (usesAutoTitle) tr("Label Tampilan / Alias (Otomatis)", "Display Label / Alias (Auto)")
                else tr("Judul / Nama Item *", "Title / Item Name *"),
                placeholder = derivedTitle.ifBlank { category.label },
                helperText = if (usesAutoTitle) tr(
                    "Dibuat otomatis agar tidak perlu ketik dua kali. Ubah jika ingin menambah catatan seperti \"Gaji\" atau \"Bisnis\".",
                    "Auto-generated to avoid double typing. Edit if you want a nickname like \"Work\" or \"Personal\"."
                ) else null
            )

            // Filled Fields — tap any card to jump directly into full-screen focus editor for that field
            if (filledFields.isNotEmpty()) {
                Text(
                    text = tr("Data Terisi (ketuk untuk ubah)", "Entered Data (tap to edit)"),
                    style = PapicType.LabelMedium.copy(color = PapicColors.TextTertiary)
                )
                filledFields.forEach { field ->
                    val previewVal = when {
                        field.tier != SensitivityTier.STANDARD -> CredentialTemplates.maskValue(field.value, field.tier, field.key)
                        else -> field.value
                    }
                    PapicCard(
                        onClick = { onEditField(field.id) },
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.weight(1f)) {
                                Text(field.label, style = PapicType.LabelSmall.copy(color = PapicColors.TextTertiary))
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = previewVal,
                                    style = if (field.tier != SensitivityTier.STANDARD || field.fieldType == FieldType.NUMBER) PapicType.Mono else PapicType.BodyLarge,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = tr("Ubah", "Edit"),
                                tint = PapicColors.TextTertiary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Optional / Unfilled Fields Chips
            if (emptyFields.isNotEmpty()) {
                Text(
                    text = tr("Tambah Detail Opsional", "Add Optional Details"),
                    style = PapicType.LabelMedium.copy(color = PapicColors.TextTertiary)
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    emptyFields.forEach { field ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(PapicRadius.Pill)
                                .background(PapicColors.SurfaceCard)
                                .border(1.dp, PapicColors.BorderSubtle, PapicRadius.Pill)
                                .clickable { onEditField(field.id) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = PapicColors.TextLink, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(field.label, style = PapicType.LabelMedium.copy(color = PapicColors.TextSecondary))
                        }
                    }
                }
            }

            PapicSecondaryButton(
                text = tr("+ Tambah Field Kustom", "+ Add Custom Field"),
                onClick = onAddCustomField
            )

            Spacer(Modifier.height(8.dp))
        }

        if (duplicateWarningTitle != null && validationError == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
                    .clip(PapicRadius.Md)
                    .background(PapicColors.WarningContainer)
                    .border(1.dp, PapicColors.WarningMain.copy(alpha = 0.45f), PapicRadius.Md)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = if (duplicateConfirmed) {
                        tr(
                            "Peringatan duplikat: \"$duplicateWarningTitle\" sudah tersimpan. Ketuk tombol di bawah sekali lagi untuk tetap menyimpan.",
                            "Duplicate warning: \"$duplicateWarningTitle\" already exists. Tap below again to save anyway."
                        )
                    } else {
                        tr(
                            "Data serupa sudah ada (\"$duplicateWarningTitle\"). Ubah alias di atas jika ini akun berbeda, atau konfirmasi untuk tetap menyimpan.",
                            "Similar item already exists (\"$duplicateWarningTitle\"). Change the alias above if different, or confirm to save anyway."
                        )
                    },
                    style = PapicType.LabelMedium.copy(color = PapicColors.WarningOnContainer)
                )
            }
        }

        if (validationError != null) {
            Text(
                text = validationError,
                style = PapicType.LabelMedium.copy(color = PapicColors.ErrorOnContainer),
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        Spacer(Modifier.height(10.dp))

        PapicPrimaryButton(
            text = when {
                duplicateWarningTitle != null && duplicateConfirmed -> tr("Tetap Simpan (Duplikat)", "Save Anyway (Duplicate)")
                duplicateWarningTitle != null -> tr("Konfirmasi & Simpan", "Confirm & Save")
                else -> tr("Simpan Terenkripsi", "Save Encrypted")
            },
            icon = Icons.Rounded.Lock,
            loading = saving,
            enabled = resolvedRealTitle.isNotBlank() && filledFields.isNotEmpty() && validationError == null,
            onClick = onSave,
            modifier = Modifier.padding(bottom = 6.dp)
        )
    }
}
