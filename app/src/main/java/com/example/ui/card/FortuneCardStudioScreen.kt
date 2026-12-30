package com.example.ui.card

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.AppLanguage
import com.example.domain.CardTheme
import com.example.domain.FortuneCardModel
import com.example.ui.ComboDiscoveryBanner
import com.example.ui.components.StarfieldBackdrop

@Composable
fun FortuneCardStudioScreen(
    card: FortuneCardModel?,
    rankLabel: String,
    newComboBanner: ComboDiscoveryBanner?,
    language: AppLanguage,
    isSharing: Boolean,
    onDismissComboBanner: () -> Unit,
    onToggleLanguage: () -> Unit,
    onSelectTheme: (CardTheme) -> Unit,
    onReweave: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDedicationChange: (String) -> Unit,
    onToggleShowCharms: () -> Unit,
    onToggleShowDate: () -> Unit,
    onShareCard: () -> Unit,
    onGoToTable: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        StarfieldBackdrop(
            goldColor = colors.primary,
            mistColor = colors.secondary,
            starCount = 24
        )

        if (card == null) {
            EmptyCardState(
                language = language,
                onGoToTable = onGoToTable
            )
            return@Box
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (language == AppLanguage.RU) "Открытка" else "Fortune Card",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.onBackground
                    )
                    Text(
                        text = rankLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.primary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colors.surfaceContainer,
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onToggleLanguage)
                            .testTag("card_language_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Translate,
                                contentDescription = if (language == AppLanguage.RU) "Перевести открытку" else "Translate card",
                                tint = colors.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = language.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurface
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleFavorite()
                        },
                        modifier = Modifier.testTag("card_favorite_button")
                    ) {
                        Icon(
                            imageVector = if (card.isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (card.isFavorite) {
                                if (language == AppLanguage.RU) "Убрать из избранного" else "Remove favorite"
                            } else {
                                if (language == AppLanguage.RU) "В избранное" else "Add to favorites"
                            },
                            tint = if (card.isFavorite) colors.primary else colors.onSurfaceVariant
                        )
                    }
                }
            }

            // New Secret Combo Discovered Banner!
            AnimatedVisibility(visible = newComboBanner != null) {
                newComboBanner?.let { banner ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.primaryContainer,
                        border = BorderStroke(1.5.dp, colors.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                            .testTag("new_combo_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (language == AppLanguage.RU) {
                                        "Новое комбо: ${banner.combo.titleRu}!"
                                    } else {
                                        "New combo: ${banner.combo.titleEn}!"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.primary
                                )
                                banner.rewardCharm?.let { reward ->
                                    Text(
                                        text = if (language == AppLanguage.RU) {
                                            "Открыт знак: ${reward.nameRu} (${reward.rarity.titleRu})"
                                        } else {
                                            "Unlocked: ${reward.nameEn} (${reward.rarity.titleEn})"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onPrimaryContainer
                                    )
                                }
                            }
                            IconButton(onClick = onDismissComboBanner) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = if (language == AppLanguage.RU) "Закрыть" else "Dismiss",
                                    tint = colors.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Hero Shareable Fortune Card
            FortuneCardView(
                card = card,
                language = language,
                rankLabel = rankLabel,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 360.dp)
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Theme Swatch Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CardTheme.entries.forEach { themeOption ->
                    val selected = card.cardTheme == themeOption
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) colors.primaryContainer else colors.surfaceContainer,
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 0.8.dp,
                            color = if (selected) colors.primary else colors.outlineVariant
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectTheme(themeOption)
                            }
                            .testTag("theme_${themeOption.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = themeOption.swatchColor,
                                shape = CircleShape,
                                border = BorderStroke(1.2.dp, themeOption.accentColor),
                                modifier = Modifier.size(16.dp)
                            ) {}
                            Text(
                                text = if (language == AppLanguage.RU) themeOption.nameRu else themeOption.nameEn,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) colors.primary else colors.onSurface
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Primary Share CTA
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onShareCard()
                },
                enabled = !isSharing,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary
                ),
                contentPadding = PaddingValues(vertical = 15.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("share_card_button")
            ) {
                if (isSharing) {
                    CircularProgressIndicator(
                        color = colors.onPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (language == AppLanguage.RU) "Поделиться открыткой" else "Share fortune card",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onReweave()
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, colors.outline),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("reweave_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (language == AppLanguage.RU) "Пересобрать" else "Re-weave",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurface
                    )
                }

                OutlinedButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val text = buildString {
                            append(card.localizedProphecy(language))
                            card.combo?.let {
                                append("\n✦ ${it.localizedTitle(language)}")
                            }
                            if (card.dedication.isNotBlank()) {
                                append("\n— ${card.dedication}")
                            }
                        }
                        clipboard.setPrimaryClip(ClipData.newPlainText("oracle_fortune", text))
                        Toast.makeText(
                            context,
                            if (language == AppLanguage.RU) "Текст скопирован" else "Fortune copied",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, colors.outline),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("copy_fortune_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (language == AppLanguage.RU) "Копировать" else "Copy text",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colors.surface.copy(alpha = 0.90f),
                border = BorderStroke(1.dp, colors.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (language == AppLanguage.RU) "Оформление открытки" else "Card details",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface
                    )

                    OutlinedTextField(
                        value = card.dedication,
                        onValueChange = onDedicationChange,
                        singleLine = true,
                        label = {
                            Text(
                                text = if (language == AppLanguage.RU) {
                                    "Для кого (необязательно)"
                                } else {
                                    "Dedication (optional)"
                                }
                            )
                        },
                        placeholder = {
                            Text(
                                text = if (language == AppLanguage.RU) "Например, для Ани" else "e.g. For Alex"
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.primary,
                            unfocusedBorderColor = colors.outlineVariant,
                            focusedLabelColor = colors.primary,
                            cursorColor = colors.primary
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dedication_input")
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FilterChip(
                            selected = card.showCharms,
                            onClick = onToggleShowCharms,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Style,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = if (language == AppLanguage.RU) "Предметы" else "Charms",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.primaryContainer,
                                selectedLabelColor = colors.primary,
                                selectedLeadingIconColor = colors.primary
                            ),
                            modifier = Modifier.testTag("toggle_charms_chip")
                        )

                        FilterChip(
                            selected = card.showDate,
                            onClick = onToggleShowDate,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarToday,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = if (language == AppLanguage.RU) "Дата" else "Date",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.primaryContainer,
                                selectedLabelColor = colors.primary,
                                selectedLeadingIconColor = colors.primary
                            ),
                            modifier = Modifier.testTag("toggle_date_chip")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun EmptyCardState(
    language: AppLanguage,
    onGoToTable: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = CircleShape,
            color = colors.primaryContainer.copy(alpha = 0.6f),
            border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.45f)),
            modifier = Modifier.size(76.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(34.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = if (language == AppLanguage.RU) "Открытка ещё не создана" else "No card cast yet",
            style = MaterialTheme.typography.headlineSmall,
            color = colors.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (language == AppLanguage.RU) {
                "Выберите несколько предметов на столе, чтобы превратить их в красивую открытку."
            } else {
                "Choose a few curiosities on the table to weave them into a shareable fortune card."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onGoToTable,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .height(50.dp)
                .testTag("empty_card_go_table")
        ) {
            Text(
                text = if (language == AppLanguage.RU) "Перейти к столу" else "Go to Oracle Table",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
