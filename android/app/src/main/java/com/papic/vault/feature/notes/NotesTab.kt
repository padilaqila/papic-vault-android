package com.papic.vault.feature.notes

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.papic.vault.core.crypto.VaultCryptoEngine
import com.papic.vault.core.database.NoteEntity
import com.papic.vault.core.designsystem.PapicColors
import com.papic.vault.core.designsystem.PapicDangerButton
import com.papic.vault.core.designsystem.PapicGlassIconButton
import com.papic.vault.core.designsystem.PapicRadius
import com.papic.vault.core.designsystem.PapicSearchField
import com.papic.vault.core.designsystem.PapicSpacing
import com.papic.vault.core.designsystem.PapicType
import com.papic.vault.core.designsystem.tr
import com.papic.vault.core.session.VaultSessionManager
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@Composable
fun NotesTab(
    sessionManager: VaultSessionManager,
    activeProfileId: String,
    activeProfileName: String,
    startInCreateMode: Boolean = false,
    onCreateModeConsumed: () -> Unit = {},
    onFullScreenChanged: (Boolean) -> Unit = {}
) {
    val dao = remember(sessionManager) { sessionManager.requireDao() }
    val notes by dao.observeNotesForProfile(activeProfileId).collectAsState(initial = emptyList())

    var searchQuery by remember { mutableStateOf("") }
    var editingNote by remember { mutableStateOf<NoteEntity?>(null) }
    var isCreatingNote by remember { mutableStateOf(false) }

    LaunchedEffect(startInCreateMode) {
        if (startInCreateMode) {
            isCreatingNote = true
            onCreateModeConsumed()
        }
    }

    val isInSubScreen = isCreatingNote || editingNote != null
    LaunchedEffect(isInSubScreen) {
        onFullScreenChanged(isInSubScreen)
    }

    val filteredNotes = remember(notes, searchQuery) {
        notes
            .filter { n ->
                if (searchQuery.isBlank()) true
                else {
                    val q = searchQuery.trim().lowercase()
                    n.title.lowercase().contains(q) ||
                        (n.bodyPlain?.lowercase()?.contains(q) == true)
                }
            }
            .sortedWith(compareByDescending<NoteEntity> { it.isPinned }.thenByDescending { it.updatedAt })
    }

    if (isInSubScreen) {
        KeepStyleNoteEditorScreen(
            existingNote = editingNote,
            profileId = activeProfileId,
            sessionManager = sessionManager,
            onClose = {
                isCreatingNote = false
                editingNote = null
            }
        )
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val columns = when {
            maxWidth < 340.dp -> 1
            maxWidth >= 600.dp -> 3
            else -> 2
        }
        val chunkedNotes = remember(filteredNotes, columns) { filteredNotes.chunked(columns) }

        LazyColumn(
            contentPadding = PaddingValues(
                start = PapicSpacing.S5,
                end = PapicSpacing.S5,
                top = 14.dp,
                bottom = 136.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Column {
                    Text(tr("Catatan", "Notes"), style = PapicType.HeadingLarge)
                    Text(tr("$activeProfileName · ${notes.size} catatan", "$activeProfileName · ${notes.size} notes"), style = PapicType.LabelMedium)
                }
            }

            item {
                PapicSearchField(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = tr("Cari catatan...", "Search notes...")
                )
            }

            if (filteredNotes.isEmpty()) {
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 56.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Description,
                            contentDescription = null,
                            tint = PapicColors.AccentSecondary,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(tr("Belum Ada Catatan", "No Notes Yet"), style = PapicType.HeadingSmall)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            tr("Ketuk tombol + untuk menulis catatan cepat.", "Tap + to write a quick note."),
                            style = PapicType.BodySmall
                        )
                    }
                }
            } else {
                items(chunkedNotes) { rowNotes ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        for (note in rowNotes) {
                            KeepNoteCard(
                                note = note,
                                onClick = {
                                    sessionManager.logActivity("VIEW_NOTE", "Membuka Catatan: ${note.title}", "Profil: $activeProfileName")
                                    editingNote = note
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(columns - rowNotes.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { isCreatingNote = true },
            containerColor = PapicColors.SurfaceInverse,
            contentColor = PapicColors.TextOnInverse,
            shape = PapicRadius.Lg,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 20.dp, bottom = 104.dp)
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Buat Catatan Baru")
        }
    }
}

@Composable
private fun KeepNoteCard(
    note: NoteEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateStr = remember(note.updatedAt) {
        SimpleDateFormat("dd MMM", Locale("id", "ID")).format(Date(note.updatedAt))
    }
    val borderColor = if (note.isPinned) PapicColors.InteractiveFocus.copy(alpha = 0.55f) else PapicColors.BorderSubtle

    Column(
        modifier = modifier
            .heightIn(min = 104.dp)
            .clip(PapicRadius.Lg)
            .background(if (note.isPinned) PapicColors.SurfaceCardStrong else PapicColors.SurfaceCard)
            .border(BorderStroke(1.dp, borderColor), PapicRadius.Lg)
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = note.title,
                style = PapicType.Subheading,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (note.isPinned || note.isFavorite) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.padding(start = 6.dp, top = 2.dp)
                ) {
                    if (note.isPinned) {
                        Icon(
                            Icons.Rounded.PushPin,
                            contentDescription = "Disematkan",
                            tint = PapicColors.InteractiveFocus,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    if (note.isFavorite) {
                        Icon(
                            Icons.Rounded.Star,
                            contentDescription = "Favorit",
                            tint = PapicColors.WarningMain,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        val bodyText = note.bodyPlain.orEmpty().trim()
        if (bodyText.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = bodyText,
                style = PapicType.BodySmall,
                maxLines = 6,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = dateStr,
            style = PapicType.LabelSmall.copy(color = PapicColors.TextTertiary)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KeepStyleNoteEditorScreen(
    existingNote: NoteEntity?,
    profileId: String,
    sessionManager: VaultSessionManager,
    onClose: () -> Unit
) {
    val dao = remember(sessionManager) { sessionManager.requireDao() }
    val dek = remember(sessionManager) { sessionManager.requireDek() }
    val scope = rememberCoroutineScope()

    val initialBody = remember(existingNote) {
        if (existingNote == null) ""
        else if (existingNote.encBody != null) {
            runCatching {
                VaultCryptoEngine.decryptStringField(existingNote.encBody, dek, "NOTE|${existingNote.profileId}|${existingNote.id}")
            }.getOrDefault(existingNote.bodyPlain.orEmpty())
        } else {
            existingNote.bodyPlain.orEmpty()
        }
    }

    var title by remember { mutableStateOf(existingNote?.title ?: "") }
    var body by remember { mutableStateOf(initialBody) }
    var isFavorite by remember { mutableStateOf(existingNote?.isFavorite ?: false) }
    var isPinned by remember { mutableStateOf(existingNote?.isPinned ?: false) }
    var showDeleteSheet by remember { mutableStateOf(false) }

    fun saveAndClose() {
        val cleanTitle = title.trim()
        val cleanBody = body.trim()
        if (cleanTitle.isEmpty() && cleanBody.isEmpty()) {
            onClose()
            return
        }
        val unchanged = existingNote != null &&
            cleanTitle == existingNote.title &&
            body == initialBody &&
            isFavorite == existingNote.isFavorite &&
            isPinned == existingNote.isPinned
        if (unchanged) {
            onClose()
            return
        }

        scope.launch {
            val now = System.currentTimeMillis()
            val noteId = existingNote?.id ?: UUID.randomUUID().toString()
            val finalTitle = cleanTitle.ifEmpty {
                cleanBody.lineSequence().firstOrNull()?.take(48) ?: "Catatan"
            }
            dao.upsertNote(
                NoteEntity(
                    id = noteId,
                    profileId = profileId,
                    title = finalTitle,
                    category = existingNote?.category ?: "Umum",
                    tagsCsv = "",
                    bodyPlain = body,
                    encBody = null,
                    isConfidential = false,
                    isFavorite = isFavorite,
                    isPinned = isPinned,
                    createdAt = existingNote?.createdAt ?: now,
                    updatedAt = now
                )
            )
            sessionManager.markDataModified(
                if (existingNote == null) "CREATE" else "UPDATE",
                "${if (existingNote == null) "Tambah" else "Edit"} Catatan: $finalTitle"
            )
            onClose()
        }
    }

    BackHandler { saveAndClose() }

    val editedTimeStr = remember(existingNote) {
        val ts = existingNote?.updatedAt ?: System.currentTimeMillis()
        SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date(ts))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = PapicSpacing.S5, vertical = 14.dp)
    ) {
        // Minimal Google Keep-style Top Toolbar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            PapicGlassIconButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Simpan & Kembali",
                onClick = { saveAndClose() }
            )

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                IconButton(onClick = { isPinned = !isPinned }) {
                    Icon(
                        imageVector = if (isPinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                        contentDescription = "Sematkan",
                        tint = if (isPinned) PapicColors.InteractiveFocus else PapicColors.TextSecondary
                    )
                }
                IconButton(onClick = { isFavorite = !isFavorite }) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                        contentDescription = "Favorit",
                        tint = if (isFavorite) PapicColors.WarningMain else PapicColors.TextSecondary
                    )
                }
                if (existingNote != null) {
                    IconButton(onClick = { showDeleteSheet = true }) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Hapus Catatan",
                            tint = PapicColors.ErrorMain
                        )
                    }
                }
                Spacer(Modifier.width(4.dp))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(PapicRadius.Pill)
                        .background(PapicColors.SurfaceInverse)
                        .clickable { saveAndClose() }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = null,
                            tint = PapicColors.TextOnInverse,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            tr("Simpan", "Save"),
                            style = PapicType.LabelMedium.copy(color = PapicColors.TextOnInverse)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // Borderless Keep-style writing canvas
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            BasicTextField(
                value = title,
                onValueChange = { if (it.length <= 120) title = it },
                textStyle = PapicType.HeadingLarge.copy(color = PapicColors.TextPrimary),
                cursorBrush = SolidColor(PapicColors.InteractiveFocus),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { innerTextField ->
                    if (title.isEmpty()) {
                        Text(
                            tr("Judul", "Title"),
                            style = PapicType.HeadingLarge.copy(color = PapicColors.TextTertiary)
                        )
                    }
                    innerTextField()
                }
            )

            Spacer(Modifier.height(14.dp))

            BasicTextField(
                value = body,
                onValueChange = { body = it },
                textStyle = PapicType.BodyLarge.copy(color = PapicColors.TextPrimary),
                cursorBrush = SolidColor(PapicColors.InteractiveFocus),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 320.dp),
                decorationBox = { innerTextField ->
                    if (body.isEmpty()) {
                        Text(
                            tr("Tulis catatan...", "Write a note..."),
                            style = PapicType.BodyLarge.copy(color = PapicColors.TextTertiary)
                        )
                    }
                    innerTextField()
                }
            )
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = if (existingNote == null) "Catatan lokal terenkripsi" else "Diedit $editedTimeStr",
            style = PapicType.LabelSmall.copy(color = PapicColors.TextTertiary),
            modifier = Modifier.padding(bottom = 8.dp)
        )
    }

    if (showDeleteSheet && existingNote != null) {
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
                Text("Hapus Catatan?", style = PapicType.HeadingMedium)
                Text("Catatan \"${existingNote.title}\" akan dihapus permanen dari brankas lokal.", style = PapicType.BodySmall)
                PapicDangerButton(
                    text = "Hapus Catatan",
                    onClick = {
                        scope.launch {
                            dao.deleteNote(existingNote.id)
                            sessionManager.markDataModified("DELETE", "Hapus Catatan: ${existingNote.title}")
                            showDeleteSheet = false
                            onClose()
                        }
                    }
                )
            }
        }
    }
}
