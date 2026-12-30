package com.example.ui.archive

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.AppLanguage
import com.example.domain.ArchiveStats
import com.example.domain.FortuneCardModel
import com.example.domain.OracleCatalog
import com.example.domain.OracleCombos
import com.example.domain.PlayerProgress
import com.example.ui.card.FortuneCardView
import com.example.ui.components.StarfieldBackdrop

@Composable
fun ArchiveScreen(
    cards: List<FortuneCardModel>,
    stats: ArchiveStats,
    progress: PlayerProgress,
    showFavoritesOnly: Boolean,
    language: AppLanguage,
    onToggleFavoritesFilter: () -> Unit,
    onOpenCard: (FortuneCardModel) -> Unit,
    onToggleFavorite: (FortuneCardModel) -> Unit,
    onSetFeedback: (FortuneCardModel, Int) -> Unit,
    onDeleteCard: (FortuneCardModel) -> Unit,
    onGoToTable: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Cards, 1 = Combos
    val filtered = if (showFavoritesOnly) cards.filter { it.isFavorite } else cards
    val totalCombos = OracleCombos.allCombos.size
    val discoveredCount = progress.discoveredComboIds.size

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        StarfieldBackdrop(
            goldColor = colors.primary,
            mistColor = colors.secondary,
            starCount = 22
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (language == AppLanguage.RU) "Архив" else "Archive",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.onBackground
                    )
                    Text(
                        text = "${progress.rank.localizedTitle(language)} · ${progress.unlockedCharmIds.size}/${OracleCatalog.allCharms.size}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.primary
                    )
                }

                if (selectedTab == 0) {
                    FilterChip(
                        selected = showFavoritesOnly,
                        onClick = onToggleFavoritesFilter,
                        leadingIcon = {
                            Icon(
                                imageVector = if (showFavoritesOnly) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = if (language == AppLanguage.RU) "Избранное" else "Favorites",
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.primaryContainer,
                            selectedLabelColor = colors.primary,
                            selectedLeadingIconColor = colors.primary
                        ),
                        modifier = Modifier.testTag("archive_favorites_filter")
                    )
                }
            }

            // Segmented Tab Switcher: Cards / Secret Combos
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                SegmentedButton(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = colors.primaryContainer,
                        activeContentColor = colors.primary
                    ),
                    modifier = Modifier.testTag("archive_tab_cards")
                ) {
                    Text(
                        text = if (language == AppLanguage.RU) "Открытки (${cards.size})" else "Cards (${cards.size})",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                SegmentedButton(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = colors.primaryContainer,
                        activeContentColor = colors.primary
                    ),
                    modifier = Modifier.testTag("archive_tab_combos")
                ) {
                    Text(
                        text = if (language == AppLanguage.RU) {
                            "Комбо $discoveredCount/$totalCombos"
                        } else {
                            "Combos $discoveredCount/$totalCombos"
                        },
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (selectedTab == 1) {
                CombosTabContent(
                    discoveredIds = progress.discoveredComboIds,
                    language = language
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Personal Statistics Panel
                    item(span = { GridItemSpan(2) }) {
                        ArchiveStatsPanel(
                            stats = stats,
                            streakDays = progress.streakDays,
                            unlockedCount = progress.unlockedCharmIds.size,
                            totalCount = OracleCatalog.allCharms.size,
                            language = language
                        )
                    }

                    if (filtered.isEmpty()) {
                        item(span = { GridItemSpan(2) }) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 36.dp, horizontal = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = colors.surfaceContainer,
                                    border = BorderStroke(1.dp, colors.outlineVariant),
                                    modifier = Modifier.size(68.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoStories,
                                            contentDescription = null,
                                            tint = colors.primary,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = when {
                                        showFavoritesOnly && language == AppLanguage.RU -> "Пока нет избранных открыток"
                                        showFavoritesOnly -> "No favorite cards yet"
                                        language == AppLanguage.RU -> "Архив пока пуст"
                                        else -> "Your archive is empty"
                                    },
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = colors.onBackground,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (language == AppLanguage.RU) {
                                        "Создайте предсказание и отмечайте, какие сбылись."
                                    } else {
                                        "Cast a fortune and rate which predictions came true."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                if (!showFavoritesOnly) {
                                    Spacer(modifier = Modifier.height(18.dp))
                                    Button(
                                        onClick = onGoToTable,
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("archive_empty_go_table")
                                    ) {
                                        Text(
                                            text = if (language == AppLanguage.RU) "Собрать предсказание" else "Cast a fortune",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        items(filtered, key = { it.id }) { card ->
                            Column(modifier = Modifier.fillMaxWidth()) {
                                FortuneCardView(
                                    card = card,
                                    language = language,
                                    compact = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable { onOpenCard(card) }
                                        .testTag("archive_card_${card.id}")
                                )

                                // Title + Favorite + Delete
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = card.localizedTitle(language),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(start = 2.dp)
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { onToggleFavorite(card) },
                                            modifier = Modifier.testTag("archive_fav_${card.id}")
                                        ) {
                                            Icon(
                                                imageVector = if (card.isFavorite) {
                                                    Icons.Rounded.Favorite
                                                } else {
                                                    Icons.Outlined.FavoriteBorder
                                                },
                                                contentDescription = if (language == AppLanguage.RU) "Избранное" else "Favorite",
                                                tint = if (card.isFavorite) colors.primary else colors.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { onDeleteCard(card) },
                                            modifier = Modifier.testTag("archive_del_${card.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.DeleteOutline,
                                                contentDescription = if (language == AppLanguage.RU) "Удалить" else "Delete",
                                                tint = colors.onSurfaceVariant.copy(alpha = 0.78f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }

                                // Feedback Buttons: Сбылось ✨ / Мимо
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val isHit = card.feedback == 1
                                    val isMiss = card.feedback == -1

                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isHit) colors.primaryContainer else colors.surfaceContainer,
                                        border = BorderStroke(
                                            width = if (isHit) 1.dp else 0.7.dp,
                                            color = if (isHit) colors.primary else colors.outlineVariant
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onSetFeedback(card, 1)
                                            }
                                            .testTag("feedback_hit_${card.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = if (isHit) colors.primary else colors.onSurfaceVariant,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                text = if (language == AppLanguage.RU) "Сбылось" else "True",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontSize = 10.sp,
                                                color = if (isHit) colors.primary else colors.onSurfaceVariant,
                                                maxLines = 1
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isMiss) colors.errorContainer else colors.surfaceContainer,
                                        border = BorderStroke(
                                            width = if (isMiss) 1.dp else 0.7.dp,
                                            color = if (isMiss) colors.error else colors.outlineVariant
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onSetFeedback(card, -1)
                                            }
                                            .testTag("feedback_miss_${card.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = null,
                                                tint = if (isMiss) colors.error else colors.onSurfaceVariant,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                text = if (language == AppLanguage.RU) "Мимо" else "Miss",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontSize = 10.sp,
                                                color = if (isMiss) colors.error else colors.onSurfaceVariant,
                                                maxLines = 1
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
    }
}

@Composable
private fun ArchiveStatsPanel(
    stats: ArchiveStats,
    streakDays: Int,
    unlockedCount: Int,
    totalCount: Int,
    language: AppLanguage
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.surface.copy(alpha = 0.90f),
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatTile(
                    label = if (language == AppLanguage.RU) "Совпадения" else "Accuracy",
                    value = stats.matchPercent?.let { "$it%" } ?: "—",
                    sublabel = if (stats.ratedCount > 0) "${stats.cameTrueCount}/${stats.ratedCount}" else null,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = if (language == AppLanguage.RU) "Серия" else "Streak",
                    value = "$streakDays",
                    showFlame = true,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = if (language == AppLanguage.RU) "Коллекция" else "Collection",
                    value = "$unlockedCount/$totalCount",
                    modifier = Modifier.weight(1f)
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.surfaceContainerHigh.copy(alpha = 0.72f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val lucky = stats.luckyCharm
                    if (lucky != null) {
                        Icon(
                            imageVector = lucky.icon,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (language == AppLanguage.RU) {
                                    "Ваш счастливый знак"
                                } else {
                                    "Your lucky charm"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant
                            )
                            Text(
                                text = lucky.localizedName(language),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.primary
                            )
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (language == AppLanguage.RU) {
                                "Отметьте «Сбылось», чтобы узнать счастливый знак"
                            } else {
                                "Rate fortunes True to discover your lucky charm"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    sublabel: String? = null,
    showFlame: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (showFlame) {
                Icon(
                    imageVector = Icons.Rounded.Whatshot,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(17.dp)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface
            )
        }
        if (sublabel != null) {
            Text(
                text = sublabel,
                style = MaterialTheme.typography.labelSmall,
                color = colors.primary,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
private fun CombosTabContent(
    discoveredIds: Set<String>,
    language: AppLanguage
) {
    val colors = MaterialTheme.colorScheme
    val sorted = OracleCombos.allCombos.sortedByDescending { it.id in discoveredIds }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(sorted, key = { it.id }) { combo ->
            val unlocked = combo.id in discoveredIds
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (unlocked) colors.surfaceContainerHigh else colors.surface.copy(alpha = 0.65f),
                border = BorderStroke(
                    width = if (unlocked) 1.2.dp else 0.8.dp,
                    color = if (unlocked) colors.primary.copy(alpha = 0.72f) else colors.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("combo_item_${combo.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (unlocked) colors.primaryContainer else colors.surfaceContainer,
                        border = BorderStroke(
                            1.dp,
                            if (unlocked) colors.primary else colors.outlineVariant
                        ),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (unlocked) Icons.Rounded.AutoAwesome else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = if (unlocked) colors.primary else colors.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (unlocked) combo.localizedTitle(language) else "???",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (unlocked) colors.primary else colors.onSurfaceVariant
                        )
                        Text(
                            text = if (unlocked) combo.localizedBonus(language) else combo.hintText(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (unlocked) colors.onSurface else colors.onSurfaceVariant.copy(alpha = 0.78f)
                        )
                        if (unlocked && combo.requiredCharmIds.isNotEmpty()) {
                            val names = OracleCatalog.charmsByIds(combo.requiredCharmIds.toList())
                                .joinToString(" + ") { it.localizedName(language) }
                            Text(
                                text = names,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
