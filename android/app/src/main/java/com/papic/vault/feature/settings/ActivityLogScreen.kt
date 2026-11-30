package com.papic.vault.feature.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.papic.vault.core.designsystem.PapicCard
import com.papic.vault.core.designsystem.PapicColors
import com.papic.vault.core.designsystem.PapicGlassIconButton
import com.papic.vault.core.designsystem.PapicRadius
import com.papic.vault.core.designsystem.PapicSpacing
import com.papic.vault.core.designsystem.PapicType
import com.papic.vault.core.designsystem.tr
import com.papic.vault.core.session.VaultSessionManager
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ActivityLogScreen(
    sessionManager: VaultSessionManager,
    onClose: () -> Unit
) {
    val dao = remember(sessionManager) { sessionManager.requireDao() }
    val logs by dao.observeActivityLogs().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    val timeFormatter = remember { SimpleDateFormat("dd MMM yyyy · HH:mm:ss", Locale("id", "ID")) }

    BackHandler { onClose() }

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
                    Text(tr("Log Aktivitas", "Activity Log"), style = PapicType.HeadingSmall)
                    Text(tr("Riwayat akses brankas", "Vault access history"), style = PapicType.LabelSmall)
                }
            }
            if (logs.isNotEmpty()) {
                TextButton(
                    onClick = { scope.launch { dao.clearAllActivityLogs() } }
                ) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = PapicColors.ErrorMain, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(tr("Hapus Cache", "Clear Log"), color = PapicColors.ErrorMain, style = PapicType.LabelMedium)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        if (logs.isEmpty()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Icon(Icons.Rounded.History, contentDescription = null, tint = PapicColors.AccentSecondary, modifier = Modifier.size(56.dp))
                Spacer(Modifier.height(12.dp))
                Text("Belum Ada Catatan Aktivitas", style = PapicType.HeadingSmall)
                Spacer(Modifier.height(6.dp))
                Text("Aktivitas login, buka data, salin, dan backup tercatat di sini.", style = PapicType.BodySmall)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 32.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(logs, key = { it.id }) { log ->
                    val icon = when (log.actionType) {
                        "LOGIN_PIN", "LOGIN_BIO" -> Icons.Rounded.LockOpen
                        "VIEW_CREDENTIAL", "VIEW_NOTE" -> Icons.Rounded.Visibility
                        "COPY" -> Icons.Rounded.ContentCopy
                        "CREATE" -> Icons.Rounded.AddCircleOutline
                        "UPDATE" -> Icons.Rounded.Edit
                        "DELETE" -> Icons.Rounded.DeleteOutline
                        "BACKUP", "RESTORE" -> Icons.Rounded.Backup
                        "SCREENSHOT" -> Icons.Rounded.PhotoCamera
                        else -> Icons.Rounded.History
                    }
                    PapicCard(contentPadding = PaddingValues(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(PapicRadius.Sm)
                                    .background(PapicColors.SurfaceCardStrong)
                            ) {
                                Icon(icon, contentDescription = null, tint = PapicColors.InteractiveFocus, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(log.title, style = PapicType.Subheading)
                                if (log.detail.isNotBlank()) {
                                    Text(log.detail, style = PapicType.BodySmall)
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = timeFormatter.format(Date(log.timestampEpochMs)),
                                    style = PapicType.Mono.copy(color = PapicColors.TextTertiary)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
