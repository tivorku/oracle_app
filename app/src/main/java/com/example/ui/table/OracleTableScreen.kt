package com.example.ui.table

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.AppLanguage
import com.example.domain.CharmCategory
import com.example.domain.OracleCharm
import com.example.ui.MAX_SELECTED_CHARMS
import com.example.ui.MIN_SELECTED_CHARMS
import com.example.ui.OracleUiState
import com.example.ui.components.EightPointStarGlyph
import com.example.ui.components.OracleAsyncDrawable
import com.example.ui.components.StarfieldBackdrop
import com.example.ui.theme.PlayfairDisplayFamily
import kotlinx.coroutines.delay

@Composable
fun OracleTableScreen(
    state: OracleUiState,
    onToggleLanguage: () -> Unit,
    onToggleCharm: (OracleCharm) -> Unit,
    onRemoveCharmAt: (Int) -> Unit,
    onClearSelection: () -> Unit,
    onShuffleTable: () -> Unit,
    onSurpriseMe: () -> Unit,
    onSelectCategory: (CharmCategory?) -> Unit,
    onCastFortune: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val lang = state.language
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        // Subtle animated celestial starfield
        StarfieldBackdrop(
            goldColor = colors.primary,
            mistColor = colors.secondary,
            modifier = Modifier.fillMaxSize()
        )

        // Hero Velvet Table Image softly blended at top
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
        ) {
            OracleAsyncDrawable(
                resId = R.drawable.img_oracle_table,
                contentDescription = stringResource(R.string.cd_oracle_table_banner),
                alpha = 0.58f,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                colors.background.copy(alpha = 0.35f),
                                colors.background.copy(alpha = 0.78f),
                                colors.background
                            )
                        )
                    )
            )
        }

        Column(modifier = Modifier.fillMaxSize()) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header
                item(span = { GridItemSpan(3) }) {
                    OracleHeaderRow(
                        language = lang,
                        onToggleLanguage = onToggleLanguage,
                        onShuffleTable = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onShuffleTable()
                        }
                    )
                }

                // Live Assembled Prophecy Strip
                item(span = { GridItemSpan(3) }) {
                    ProphecyAssemblyCard(
                        selectedCharms = state.selectedCharms,
                        livePreview = state.livePreview,
                        language = lang,
                        onRemoveCharmAt = { idx ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onRemoveCharmAt(idx)
                        },
                        onClear = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onClearSelection()
                        }
                    )
                }

                // Category filter row
                item(span = { GridItemSpan(3) }) {
                    CategoryFilterRow(
                        selectedCategory = state.selectedCategory,
                        language = lang,
                        onSelectCategory = onSelectCategory
                    )
                }

                // Section label
                item(span = { GridItemSpan(3) }) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val sectionTitle = when {
                            state.selectedCategory != null -> {
                                val catName = if (lang == AppLanguage.RU) {
                                    state.selectedCategory.titleRu
                                } else {
                                    state.selectedCategory.titleEn
                                }
                                "$catName · ${state.visibleCharms.size}"
                            }
                            lang == AppLanguage.RU ->
                                "Стол · ${state.visibleCharms.size} из ${com.example.domain.OracleCatalog.allCharms.size}"
                            else ->
                                "Table · ${state.visibleCharms.size} of ${com.example.domain.OracleCatalog.allCharms.size}"
                        }
                        Text(
                            text = sectionTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.onSurfaceVariant
                        )
                        Text(
                            text = "${state.selectedCharms.size} / $MAX_SELECTED_CHARMS",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primary
                        )
                    }
                }

                // Interactive Mystical Objects Grid
                itemsIndexed(
                    items = state.visibleCharms,
                    key = { _, charm -> "${state.dealVersion}_${state.selectedCategory?.name ?: "mix"}_${charm.id}" }
                ) { index, charm ->
                    val selectionIndex = state.selectedCharms.indexOfFirst { it.id == charm.id }
                    val isSelected = selectionIndex >= 0
                    val isDisabled = !isSelected && state.selectedCharms.size >= MAX_SELECTED_CHARMS

                    CharmCurioTile(
                        charm = charm,
                        language = lang,
                        selectionOrder = if (isSelected) selectionIndex + 1 else null,
                        enabled = !isDisabled,
                        revealDelayMs = (index % 12) * 18,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleCharm(charm)
                        }
                    )
                }

                item(span = { GridItemSpan(3) }) {
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }

            // Bottom Action Bar for Surprise + Cast Fortune Card
            Surface(
                color = colors.surface.copy(alpha = 0.94f),
                tonalElevation = 4.dp,
                shadowElevation = 10.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSurpriseMe()
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = colors.surfaceContainerHigh,
                            contentColor = colors.primary
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("surprise_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Casino,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (lang == AppLanguage.RU) "Бросок" else "Roll",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onCastFortune()
                        },
                        enabled = state.canCastFortune,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primary,
                            contentColor = colors.onPrimary,
                            disabledContainerColor = colors.surfaceContainerHigh,
                            disabledContentColor = colors.onSurfaceVariant.copy(alpha = 0.55f)
                        ),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("create_card_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        val label = when {
                            !state.canCastFortune && lang == AppLanguage.RU ->
                                "Ещё ${MIN_SELECTED_CHARMS - state.selectedCharms.size} предмет"
                            !state.canCastFortune ->
                                "Pick ${MIN_SELECTED_CHARMS - state.selectedCharms.size} more"
                            lang == AppLanguage.RU -> "Создать открытку"
                            else -> "Create card"
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OracleHeaderRow(
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onShuffleTable: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = colors.primaryContainer.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.55f)),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    EightPointStarGlyph(
                        color = colors.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column {
                Text(
                    text = if (language == AppLanguage.RU) "Оракул" else "Oracle",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.onBackground
                )
                Text(
                    text = if (language == AppLanguage.RU) {
                        "Соберите предсказание из знаков"
                    } else {
                        "Weave a fortune from curiosities"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = colors.surfaceContainer.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, colors.outlineVariant),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onToggleLanguage)
                    .testTag("language_toggle_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Translate,
                        contentDescription = if (language == AppLanguage.RU) "Сменить язык" else "Switch language",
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
                onClick = onShuffleTable,
                modifier = Modifier.testTag("shuffle_table_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = if (language == AppLanguage.RU) "Перетасовать стол" else "Shuffle table",
                    tint = colors.primary
                )
            }
        }
    }
}

@Composable
private fun ProphecyAssemblyCard(
    selectedCharms: List<OracleCharm>,
    livePreview: String,
    language: AppLanguage,
    onRemoveCharmAt: (Int) -> Unit,
    onClear: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = colors.surface.copy(alpha = 0.90f),
        border = BorderStroke(
            width = if (selectedCharms.size >= MIN_SELECTED_CHARMS) 1.2.dp else 1.dp,
            color = if (selectedCharms.size >= MIN_SELECTED_CHARMS) {
                colors.primary.copy(alpha = 0.65f)
            } else {
                colors.outlineVariant
            }
        ),
        tonalElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 5 Slot Pills
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(MAX_SELECTED_CHARMS) { slotIndex ->
                        val charm = selectedCharms.getOrNull(slotIndex)
                        Surface(
                            shape = CircleShape,
                            color = if (charm != null) {
                                charm.category.accent.copy(alpha = 0.22f)
                            } else {
                                colors.surfaceContainerHigh.copy(alpha = 0.6f)
                            },
                            border = BorderStroke(
                                width = 1.dp,
                                color = charm?.category?.accent?.copy(alpha = 0.8f)
                                    ?: colors.outlineVariant
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(36.dp)
                                .clip(CircleShape)
                                .clickable(enabled = charm != null) {
                                    onRemoveCharmAt(slotIndex)
                                }
                                .testTag("slot_${slotIndex + 1}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (charm != null) {
                                    Icon(
                                        imageVector = charm.icon,
                                        contentDescription = charm.localizedName(language),
                                        tint = charm.category.accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Text(
                                        text = "${slotIndex + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant.copy(alpha = 0.55f)
                                    )
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = selectedCharms.isNotEmpty()) {
                    IconButton(
                        onClick = onClear,
                        modifier = Modifier.testTag("clear_selection_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = if (language == AppLanguage.RU) "Очистить выбор" else "Clear selection",
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Live Prophecy Text Preview
            AnimatedContent(
                targetState = livePreview,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "live_preview"
            ) { preview ->
                if (preview.isBlank()) {
                    Text(
                        text = if (language == AppLanguage.RU) {
                            "Нажимайте на 2–5 предметов ниже, чтобы судьба сложила фразу..."
                        } else {
                            "Tap 2–5 curiosities below to let fate weave your prophecy..."
                        },
                        fontFamily = PlayfairDisplayFamily,
                        fontStyle = FontStyle.Italic,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        color = colors.onSurfaceVariant.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    )
                } else {
                    Text(
                        text = "$preview",
                        fontFamily = PlayfairDisplayFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp,
                        lineHeight = 23.sp,
                        color = colors.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryFilterRow(
    selectedCategory: CharmCategory?,
    language: AppLanguage,
    onSelectCategory: (CharmCategory?) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilterChip(
            selected = selectedCategory == null,
            onClick = { onSelectCategory(null) },
            label = {
                Text(
                    text = if (language == AppLanguage.RU) "Стол" else "Table",
                    style = MaterialTheme.typography.labelMedium
                )
            },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = colors.primaryContainer,
                selectedLabelColor = colors.primary
            ),
            modifier = Modifier.testTag("filter_all")
        )
        CharmCategory.entries.forEach { category ->
            FilterChip(
                selected = selectedCategory == category,
                onClick = { onSelectCategory(category) },
                label = {
                    Text(
                        text = if (language == AppLanguage.RU) category.titleRu else category.titleEn,
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = category.accent.copy(alpha = 0.2f),
                    selectedLabelColor = category.accent
                ),
                modifier = Modifier.testTag("filter_${category.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun CharmCurioTile(
    charm: OracleCharm,
    language: AppLanguage,
    selectionOrder: Int?,
    enabled: Boolean,
    revealDelayMs: Int,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val isSelected = selectionOrder != null
    var appeared by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(revealDelayMs.toLong())
        appeared = true
    }

    val tileScale by animateFloatAsState(
        targetValue = when {
            !appeared -> 0.88f
            isSelected -> 0.97f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "tile_scale"
    )

    val borderColor = if (isSelected) {
        colors.primary
    } else {
        colors.outlineVariant.copy(alpha = 0.75f)
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) {
            colors.surfaceContainerHigh
        } else {
            colors.surface.copy(alpha = if (enabled) 0.90f else 0.50f)
        },
        border = BorderStroke(
            width = if (isSelected) 1.6.dp else 0.9.dp,
            color = borderColor
        ),
        tonalElevation = if (isSelected) 4.dp else 1.dp,
        modifier = Modifier
            .scale(tileScale)
            .fillMaxWidth()
            .height(106.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(enabled = enabled || isSelected, onClick = onClick)
            .testTag("charm_${charm.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Subtle radial halo behind icon
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                charm.category.accent.copy(alpha = if (isSelected) 0.24f else 0.11f),
                                Color.Transparent
                            )
                        )
                    )
            )

            // Order badge when selected
            AnimatedVisibility(
                visible = isSelected,
                enter = scaleIn() + fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(7.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(22.dp)
                        .background(colors.primary, CircleShape)
                ) {
                    Text(
                        text = "${selectionOrder ?: ""}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onPrimary
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = charm.icon,
                    contentDescription = charm.localizedName(language),
                    tint = if (isSelected) {
                        colors.primary
                    } else {
                        charm.category.accent.copy(alpha = if (enabled) 0.92f else 0.45f)
                    },
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = charm.localizedName(language),
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isSelected) {
                        colors.onSurface
                    } else {
                        colors.onSurface.copy(alpha = if (enabled) 0.90f else 0.45f)
                    },
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
