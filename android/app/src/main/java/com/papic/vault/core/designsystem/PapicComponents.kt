package com.papic.vault.core.designsystem

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.papic.vault.R

enum class HeroGlowVariant(val multiplier: Float) {
    STRONG(1.0f),
    MEDIUM(0.75f),
    SUBTLE(0.5f),
    NONE(0f)
}

/**
 * Atmospheric dark canvas implementing docs/design.md §5.3 gradient.background.hero.
 * Cached via drawWithCache for smooth 60fps performance.
 */
@Composable
fun PapicHeroBackground(
    modifier: Modifier = Modifier,
    variant: HeroGlowVariant = HeroGlowVariant.STRONG,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalPapicPalette.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.backgroundPrimary)
            .drawWithCache {
                val baseLinear = Brush.verticalGradient(
                    colors = listOf(palette.backgroundSecondary, palette.backgroundPrimary)
                )
                val m = variant.multiplier
                val headerGlow = if (m > 0f) {
                    Brush.radialGradient(
                        0.0f to palette.glowStop0.copy(alpha = palette.glowStop0.alpha * m),
                        0.32f to palette.glowStop1.copy(alpha = palette.glowStop1.alpha * m),
                        0.62f to palette.glowStop2.copy(alpha = palette.glowStop2.alpha * m),
                        1.0f to Color.Transparent,
                        center = Offset(size.width * 0.40f, -size.height * 0.08f),
                        radius = size.width * 1.15f
                    )
                } else null
                val ambientBottom = Brush.radialGradient(
                    0.0f to palette.ambientBottom,
                    1.0f to Color.Transparent,
                    center = Offset(size.width * 1.0f, size.height * 1.05f),
                    radius = size.width * 0.70f
                )
                onDrawBehind {
                    drawRect(baseLinear)
                    if (headerGlow != null) drawRect(headerGlow)
                    drawRect(ambientBottom)
                }
            },
        content = content
    )
}

@Composable
fun PapicPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    icon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        shape = PapicRadius.Md,
        colors = ButtonDefaults.buttonColors(
            containerColor = PapicColors.SurfaceInverse,
            contentColor = PapicColors.TextOnInverse,
            disabledContainerColor = Color(0x1FFFFFFF),
            disabledContentColor = PapicColors.TextDisabled
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = PapicColors.TextOnInverse
            )
        } else {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(text = text, style = PapicType.LabelLarge.copy(color = if (enabled) PapicColors.TextOnInverse else PapicColors.TextDisabled))
        }
    }
}

@Composable
fun PapicSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = PapicRadius.Md,
        border = BorderStroke(1.dp, if (enabled) PapicColors.BorderDefault else PapicColors.BorderSubtle),
        colors = ButtonDefaults.buttonColors(
            containerColor = PapicColors.SurfaceCardStrong,
            contentColor = PapicColors.TextPrimary,
            disabledContainerColor = PapicColors.SurfaceCard,
            disabledContentColor = PapicColors.TextDisabled
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, style = PapicType.LabelLarge.copy(color = if (enabled) PapicColors.TextPrimary else PapicColors.TextDisabled))
    }
}

@Composable
fun PapicDangerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = PapicRadius.Md,
        colors = ButtonDefaults.buttonColors(
            containerColor = PapicColors.ErrorMain,
            contentColor = Color.White,
            disabledContainerColor = PapicColors.ErrorContainer,
            disabledContentColor = PapicColors.TextDisabled
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
    ) {
        Text(text = text, style = PapicType.LabelLarge.copy(color = if (enabled) Color.White else PapicColors.TextDisabled))
    }
}

@Composable
fun PapicGlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = PapicColors.TextPrimary
) {
    Surface(
        onClick = onClick,
        shape = PapicRadius.Sm,
        color = PapicColors.SurfaceGlass,
        border = BorderStroke(1.dp, PapicColors.BorderSubtle),
        modifier = modifier.size(44.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(22.dp))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PapicCard(
    modifier: Modifier = Modifier,
    strong: Boolean = false,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val borderBrush = Brush.verticalGradient(
        listOf(PapicColors.BorderHighlight, PapicColors.BorderSubtle)
    )
    val baseModifier = modifier
        .clip(PapicRadius.Lg)
        .background(if (strong) PapicColors.SurfaceCardStrong else PapicColors.SurfaceCard)
        .border(BorderStroke(1.dp, borderBrush), PapicRadius.Lg)
        .let {
            when {
                onClick != null && onLongClick != null -> it.combinedClickable(onClick = onClick, onLongClick = onLongClick)
                onClick != null -> it.clickable(onClick = onClick)
                onLongClick != null -> it.combinedClickable(onClick = {}, onLongClick = onLongClick)
                else -> it
            }
        }
        .padding(contentPadding)

    Column(modifier = baseModifier, content = content)
}

@Composable
fun PapicStatusChip(
    label: String,
    dotColor: Color,
    containerColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(PapicRadius.Pill)
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(Modifier.width(6.dp))
        Text(text = label, style = PapicType.LabelMedium.copy(color = textColor), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun PapicTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    isSecret: Boolean = false,
    secretVisible: Boolean = false,
    onToggleSecret: (() -> Unit)? = null,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else 6,
    isError: Boolean = false,
    helperText: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation? = null,
    useMonospace: Boolean = false
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(text = label, style = PapicType.LabelMedium, color = PapicColors.TextSecondary)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = PapicColors.TextTertiary, style = PapicType.BodyMedium) },
            textStyle = if (useMonospace) PapicType.Mono else PapicType.BodyLarge,
            singleLine = singleLine,
            maxLines = maxLines,
            isError = isError,
            keyboardOptions = keyboardOptions,
            visualTransformation = when {
                isSecret && !secretVisible -> PasswordVisualTransformation()
                visualTransformation != null -> visualTransformation
                else -> VisualTransformation.None
            },
            trailingIcon = if (isSecret && onToggleSecret != null) {
                {
                    IconButton(onClick = onToggleSecret) {
                        Icon(
                            imageVector = if (secretVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = if (secretVisible) "Sembunyikan" else "Tampilkan",
                            tint = PapicColors.TextSecondary
                        )
                    }
                }
            } else null,
            shape = PapicRadius.Md,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = PapicColors.SurfaceCardStrong,
                unfocusedContainerColor = PapicColors.SurfaceInput,
                focusedBorderColor = PapicColors.InteractiveFocus,
                unfocusedBorderColor = PapicColors.BorderDefault,
                errorBorderColor = PapicColors.ErrorMain,
                cursorColor = PapicColors.InteractiveFocus,
                focusedTextColor = PapicColors.TextPrimary,
                unfocusedTextColor = PapicColors.TextPrimary
            ),
            modifier = Modifier.fillMaxWidth()
        )
        if (!helperText.isNullOrEmpty()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = helperText,
                style = PapicType.LabelMedium.copy(color = if (isError) PapicColors.ErrorOnContainer else PapicColors.TextTertiary)
            )
        }
    }
}

@Composable
fun PapicSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(placeholder, color = PapicColors.TextTertiary, style = PapicType.BodyMedium) },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = PapicColors.TextTertiary) },
        singleLine = true,
        shape = PapicRadius.Pill,
        textStyle = PapicType.BodyLarge,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = PapicColors.SurfaceCardStrong,
            unfocusedContainerColor = PapicColors.SurfaceInput,
            focusedBorderColor = PapicColors.InteractiveFocus,
            unfocusedBorderColor = PapicColors.BorderSubtle,
            cursorColor = PapicColors.InteractiveFocus,
            focusedTextColor = PapicColors.TextPrimary,
            unfocusedTextColor = PapicColors.TextPrimary
        ),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
    )
}

/**
 * §10.31 PIN Indicator Dots (6 digits).
 */
@Composable
fun PinIndicatorDots(
    enteredCount: Int,
    totalDigits: Int = 6,
    isError: Boolean = false,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        repeat(totalDigits) { index ->
            val filled = index < enteredCount
            val scale by animateFloatAsState(
                targetValue = if (filled) 1.15f else 1.0f,
                animationSpec = tween(100),
                label = "pinDot"
            )
            val fillColor = when {
                isError -> PapicColors.ErrorMain
                filled -> PapicColors.AccentPrimary
                else -> Color.Transparent
            }
            val borderColor = when {
                isError -> PapicColors.ErrorMain
                filled -> PapicColors.AccentPrimary
                else -> PapicColors.BorderStrong
            }
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .scale(scale)
                    .clip(CircleShape)
                    .background(fillColor)
                    .border(1.5.dp, borderColor, CircleShape)
            )
        }
    }
}

/**
 * §10.31 Tactile 3x4 Native PIN Keypad.
 */
@Composable
fun PinKeypad(
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showBiometric: Boolean = false,
    onBiometricClick: (() -> Unit)? = null
) {
    val haptic = LocalHapticFeedback.current
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("BIO", "0", "DEL")
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .widthIn(max = 360.dp)
            .fillMaxWidth()
    ) {
        for (row in rows) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                for (key in row) {
                    when (key) {
                        "BIO" -> {
                            if (showBiometric && onBiometricClick != null) {
                                Surface(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onBiometricClick()
                                    },
                                    enabled = enabled,
                                    shape = PapicRadius.Lg,
                                    color = PapicColors.SurfaceCard,
                                    border = BorderStroke(1.dp, PapicColors.BorderSubtle),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(60.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Rounded.Fingerprint,
                                            contentDescription = "Buka dengan Biometrik",
                                            tint = if (enabled) PapicColors.InteractiveFocus else PapicColors.TextDisabled,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                            } else {
                                Spacer(Modifier.weight(1f).height(60.dp))
                            }
                        }

                        "DEL" -> {
                            Surface(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onBackspace()
                                },
                                enabled = enabled,
                                shape = PapicRadius.Lg,
                                color = PapicColors.SurfaceCard,
                                border = BorderStroke(1.dp, PapicColors.BorderSubtle),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(60.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.Backspace,
                                        contentDescription = "Hapus digit",
                                        tint = if (enabled) PapicColors.TextPrimary else PapicColors.TextDisabled,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }

                        else -> {
                            Surface(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onDigit(key)
                                },
                                enabled = enabled,
                                shape = PapicRadius.Lg,
                                color = PapicColors.SurfaceCard,
                                border = BorderStroke(1.dp, PapicColors.BorderSubtle),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(60.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = key,
                                        style = PapicType.NumericLarge.copy(
                                            color = if (enabled) PapicColors.TextPrimary else PapicColors.TextDisabled
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Pure transparent PAPIC logo mark (white in Dark mode, obsidian in Light mode) — no outer box/circle!
 */
@Composable
fun PapicLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp
) {
    Image(
        painter = painterResource(id = R.drawable.ic_papic_logo_mark),
        contentDescription = "Logo PAPIC Vault",
        colorFilter = ColorFilter.tint(PapicColors.LogoTint),
        modifier = modifier.size(size)
    )
}

/**
 * Brand PAPIC Logo Emblem (transparent background, crisp white/obsidian vector mark).
 */
@Composable
fun PapicLogoBadge(
    modifier: Modifier = Modifier,
    boxSize: Dp = 64.dp,
    logoSize: Dp = 42.dp
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(boxSize)
    ) {
        PapicLogoMark(size = logoSize)
    }
}

/**
 * Reusable 12-word individual input grid (2 cols x 6 rows) with Paste 12 Kata & Clear buttons.
 * Auto-distributes words when pasting a full 12-word string into any slot or tapping Paste.
 */
@Composable
fun RecoveryPhraseInputGrid(
    words: List<String>,
    onWordsChanged: (List<String>) -> Unit,
    isKnownWord: (String) -> Boolean,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current

    fun applyPastedText(raw: String, startIndex: Int) {
        val tokens = raw.trim().split(Regex("[\\s,;]+")).filter { it.isNotEmpty() }
        if (tokens.isEmpty()) return
        val next = words.toMutableList()
        while (next.size < 12) next.add("")
        var t = 0
        for (i in startIndex until 12) {
            if (t >= tokens.size) break
            next[i] = tokens[t].lowercase()
            t++
        }
        onWordsChanged(next)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("12 Kata Recovery Phrase", style = PapicType.LabelMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(
                    onClick = {
                        val pasted = clipboard.getText()?.text
                        if (!pasted.isNullOrBlank()) applyPastedText(pasted, 0)
                    },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Rounded.ContentPaste, contentDescription = null, tint = PapicColors.TextLink, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Paste", color = PapicColors.TextLink, style = PapicType.LabelMedium)
                }
                if (words.any { it.isNotBlank() }) {
                    TextButton(
                        onClick = { onWordsChanged(List(12) { "" }) },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("Bersihkan", color = PapicColors.TextTertiary, style = PapicType.LabelMedium)
                    }
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (row in 0 until 6) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    for (col in 0 until 2) {
                        val idx = row * 2 + col
                        val value = words.getOrElse(idx) { "" }
                        val hasText = value.isNotBlank()
                        val validWord = !hasText || isKnownWord(value)
                        val borderColor = when {
                            !validWord -> PapicColors.ErrorMain
                            hasText -> PapicColors.SuccessMain.copy(alpha = 0.6f)
                            else -> PapicColors.BorderDefault
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 44.dp)
                                .clip(PapicRadius.Sm)
                                .background(PapicColors.SurfaceInput)
                                .border(1.dp, borderColor, PapicRadius.Sm)
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "%02d".format(idx + 1),
                                style = PapicType.LabelSmall.copy(color = PapicColors.TextTertiary)
                            )
                            Spacer(Modifier.width(8.dp))
                            BasicTextField(
                                value = value,
                                onValueChange = { typed ->
                                    if (typed.contains(" ") || typed.contains("\n") || typed.contains(",")) {
                                        applyPastedText(typed, idx)
                                    } else {
                                        val next = words.toMutableList()
                                        while (next.size < 12) next.add("")
                                        next[idx] = typed.trim().lowercase()
                                        onWordsChanged(next)
                                    }
                                },
                                singleLine = true,
                                textStyle = PapicType.Mono.copy(color = PapicColors.TextPrimary),
                                cursorBrush = SolidColor(PapicColors.InteractiveFocus),
                                decorationBox = { inner ->
                                    if (value.isEmpty()) {
                                        Text("kata ${idx + 1}", style = PapicType.BodySmall.copy(color = PapicColors.TextDisabled))
                                    }
                                    inner()
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * §10.35 Full-screen dark privacy veil displayed on ON_PAUSE to protect Recent Apps thumbnail.
 */
@Composable
fun RecentAppsPrivacyVeil() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(PapicColors.BackgroundPrimary)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            PapicLogoBadge(boxSize = 72.dp, logoSize = 42.dp)
            Spacer(Modifier.height(16.dp))
            Text("PAPIC Vault", style = PapicType.HeadingSmall)
            Spacer(Modifier.height(4.dp))
            Text("Brankas Terlindungi", style = PapicType.BodySmall, textAlign = TextAlign.Center)
        }
    }
}
