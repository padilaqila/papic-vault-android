package com.papic.vault.core.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * Minimalist Portrait Card Silhouette.
 * Clean vertical silhouette design with direct 1-tap copy on Card Number and CVC/CVV.
 */
@Composable
fun VirtualCard3D(
    bankName: String,
    cardNumber: String,
    cardholder: String,
    expiry: String,
    cvv: String,
    network: String,
    atmPin: String = "",
    revealSecrets: Boolean = false,
    onToggleReveal: (() -> Unit)? = null,
    onCopyCardNumber: (() -> Unit)? = null,
    onCopyCvv: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var copiedTarget by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(copiedTarget) {
        if (copiedTarget != null) {
            delay(1600L)
            copiedTarget = null
        }
    }

    // Subtle monochrome-leaning silhouette palette with refined bank hint
    val silhouetteColors = remember(bankName) {
        val b = bankName.lowercase()
        when {
            "bca" in b -> listOf(Color(0xFF0E1D33), Color(0xFF091220))
            "mandiri" in b -> listOf(Color(0xFF101D2E), Color(0xFF080E18))
            "bri" in b -> listOf(Color(0xFF0F2138), Color(0xFF081220))
            "bni" in b -> listOf(Color(0xFF0D2329), Color(0xFF071317))
            "jago" in b -> listOf(Color(0xFF211C13), Color(0xFF100D08))
            "seabank" in b -> listOf(Color(0xFF261712), Color(0xFF120B08))
            else -> listOf(Color(0xFF161C26), Color(0xFF0A0D12))
        }
    }

    val detectedNetwork = remember(network, cardNumber) {
        if (network.isNotBlank()) network.uppercase()
        else {
            val d = cardNumber.filter { it.isDigit() }
            when {
                d.startsWith("4") -> "VISA"
                d.startsWith("5") || d.startsWith("2") -> "MASTERCARD"
                d.startsWith("35") -> "JCB"
                d.startsWith("6") -> "GPN"
                else -> "CARD"
            }
        }
    }

    val rawDigits = remember(cardNumber) { cardNumber.filter { it.isDigit() } }
    val displayLines = remember(rawDigits, revealSecrets) {
        if (rawDigits.isEmpty()) {
            listOf("••••  ••••", "••••  ••••")
        } else {
            val padded = rawDigits.padEnd(16, '•')
            val g1 = if (revealSecrets) padded.substring(0, 4) else "••••"
            val g2 = if (revealSecrets) padded.substring(4, 8) else "••••"
            val g3 = if (revealSecrets) padded.substring(8, 12) else "••••"
            val g4 = padded.substring(12, 16)
            listOf("$g1  $g2", "$g3  $g4")
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 312.dp)
                .fillMaxWidth(0.90f)
                .aspectRatio(0.68f)
                .clip(RoundedCornerShape(26.dp))
                .background(Brush.verticalGradient(silhouetteColors))
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(listOf(Color(0x40FFFFFF), Color(0x10FFFFFF))),
                    shape = RoundedCornerShape(26.dp)
                )
        ) {
            // Minimalist geometric card silhouette arcs
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = Color(0x0DFFFFFF),
                    radius = size.width * 0.72f,
                    center = Offset(size.width * 0.95f, size.height * 0.14f),
                    style = Stroke(width = 1.2.dp.toPx())
                )
                drawCircle(
                    color = Color(0x08FFFFFF),
                    radius = size.width * 0.55f,
                    center = Offset(size.width * 0.10f, size.height * 0.88f),
                    style = Stroke(width = 1.2.dp.toPx())
                )
            }

            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // ─── Top Bar: Bank Silhouette Title + Reveal Toggle ──────────
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = bankName.ifBlank { "PAPIC CARD" }.uppercase(),
                            color = Color(0xFFF1F5F9),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            letterSpacing = 1.1.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = detectedNetwork,
                            color = Color(0x73FFFFFF),
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.sp,
                            letterSpacing = 1.2.sp
                        )
                    }
                    if (onToggleReveal != null) {
                        IconButton(
                            onClick = onToggleReveal,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = if (revealSecrets) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (revealSecrets) "Sembunyikan" else "Tampilkan",
                                tint = Color(0xB3FFFFFF),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else {
                        Icon(
                            Icons.Rounded.Contactless,
                            contentDescription = null,
                            tint = Color(0x66FFFFFF),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // ─── Minimalist Chip Silhouette ──────────────────────────────
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Canvas(modifier = Modifier.size(width = 34.dp, height = 26.dp)) {
                        drawRoundRect(
                            color = Color(0x2EFFFFFF),
                            cornerRadius = CornerRadius(5.dp.toPx())
                        )
                        drawRoundRect(
                            color = Color(0x55FFFFFF),
                            cornerRadius = CornerRadius(5.dp.toPx()),
                            style = Stroke(width = 1.dp.toPx())
                        )
                        val line = Color(0x38FFFFFF)
                        drawLine(line, Offset(size.width * 0.36f, 0f), Offset(size.width * 0.36f, size.height), 1f)
                        drawLine(line, Offset(size.width * 0.64f, 0f), Offset(size.width * 0.64f, size.height), 1f)
                        drawLine(line, Offset(0f, size.height * 0.5f), Offset(size.width, size.height * 0.5f), 1f)
                    }
                    Icon(
                        Icons.Rounded.Contactless,
                        contentDescription = null,
                        tint = Color(0x55FFFFFF),
                        modifier = Modifier.size(16.dp)
                    )
                }

                // ─── Tap-to-Copy Card Number Block ───────────────────────────
                val numCopied = copiedTarget == "NUMBER"
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (numCopied) Color(0x2E34D399) else Color(0x14FFFFFF))
                        .border(
                            1.dp,
                            if (numCopied) Color(0x8034D399) else Color(0x1FFFFFFF),
                            RoundedCornerShape(14.dp)
                        )
                        .clickable(enabled = rawDigits.isNotEmpty() && onCopyCardNumber != null) {
                            onCopyCardNumber?.invoke()
                            copiedTarget = "NUMBER"
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (numCopied) "NOMOR TERSALIN" else "NOMOR KARTU",
                            color = if (numCopied) Color(0xFF6EE7B7) else Color(0x80FFFFFF),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.sp
                        )
                        Icon(
                            imageVector = if (numCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                            contentDescription = "Salin Nomor Kartu",
                            tint = if (numCopied) Color(0xFF6EE7B7) else Color(0x99FFFFFF),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = displayLines[0],
                        color = Color.White,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 19.sp,
                        letterSpacing = 1.6.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = displayLines[1],
                        color = Color.White,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 19.sp,
                        letterSpacing = 1.6.sp
                    )
                }

                // ─── Bottom Row: Expiry + Tap-to-Copy CVC ────────────────────
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Text("EXP", color = Color(0x73FFFFFF), fontSize = 9.sp, letterSpacing = 1.sp)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = expiry.ifBlank { "MM/YY" },
                                color = Color.White,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }

                        val cvvCopied = copiedTarget == "CVV"
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (cvvCopied) Color(0x2E34D399) else Color(0x1AFFFFFF))
                                .border(
                                    1.dp,
                                    if (cvvCopied) Color(0x8034D399) else Color(0x26FFFFFF),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable(enabled = cvv.isNotBlank() && onCopyCvv != null) {
                                    onCopyCvv?.invoke()
                                    copiedTarget = "CVV"
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Column {
                                Text(
                                    text = if (cvvCopied) "TERSALIN" else "CVC",
                                    color = if (cvvCopied) Color(0xFF6EE7B7) else Color(0x80FFFFFF),
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                )
                                Text(
                                    text = if (revealSecrets) cvv.ifBlank { "---" } else if (cvv.isBlank()) "---" else "•••",
                                    color = Color.White,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                            }
                            Icon(
                                imageVector = if (cvvCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                contentDescription = "Salin CVC",
                                tint = if (cvvCopied) Color(0xFF6EE7B7) else Color(0x99FFFFFF),
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }

                    if (cardholder.isNotBlank()) {
                        Text(
                            text = cardholder.uppercase(),
                            color = Color(0xB3FFFFFF),
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp,
                            letterSpacing = 0.8.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
