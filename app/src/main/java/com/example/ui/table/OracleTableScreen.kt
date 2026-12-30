package com.example.ui.table

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp as lerpDp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.AppLanguage
import com.example.domain.CharmCategory
import com.example.domain.CharmRarity
import com.example.domain.OracleCatalog
import com.example.domain.OracleCharm
import com.example.domain.OracleCombo
import com.example.ui.MAX_SELECTED_CHARMS
import com.example.ui.OracleUiState
import com.example.ui.components.DailyGiftDialog
import com.example.ui.components.EightPointStarGlyph
import com.example.ui.components.HOLD_RITUAL_DURATION_MS
import com.example.ui.components.OracleAsyncDrawable
import com.example.ui.components.StarfieldBackdrop
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ChampagneGlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.pow
import kotlin.math.roundToInt

@Composable
fun OracleTableScreen(
    state: OracleUiState,
    onToggleLanguage: () -> Unit,
    onOpenRitualModal: () -> Unit,
    onDismissRitualModal: () -> Unit,
    onCompleteRitual: () -> Unit,
    onHoldGlowChange: (Float) -> Unit = {},
    onClaimDailyGift: () -> Unit,
    onDismissGiftDialog: () -> Unit,
    onToggleCharm: (OracleCharm) -> Unit,
    onRemoveCharmAt: (Int) -> Unit,
    onClearSelection: () -> Unit,
    onShuffleTable: () -> Unit,
    onSurpriseMe: () -> Unit,
    onSelectCategory: (CharmCategory?) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val density = LocalDensity.current
    val lang = state.language
    val colors = MaterialTheme.colorScheme
    val totalCatalogSize = OracleCatalog.allCharms.size
    val unlockedCount = state.progress.unlockedCharmIds.size

    // Soft rhythmic haptic pulse during 1.5s roulette roll
    LaunchedEffect(state.rouletteTick) {
        if (state.isRolling && state.rouletteTick > 0) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    // Celebratory chest modal when daily gift is claimed
    state.pendingGiftCharm?.let { giftCharm ->
        DailyGiftDialog(
            charm = giftCharm,
            streakDays = state.progress.streakDays,
            language = lang,
            onDismiss = onDismissGiftDialog
        )
    }

    val isRitualExpanded = state.isRitualModalOpen &&
        state.selectedCharms.size == MAX_SELECTED_CHARMS &&
        !state.showFullScreenReveal
    val ritualT by animateFloatAsState(
        targetValue = if (isRitualExpanded) 1f else 0f,
        animationSpec = tween(
            durationMillis = 520,
            easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
        ),
        label = "ritual_card_glide"
    )

    var rootTopInWindow by remember { mutableFloatStateOf(0f) }
    var rootHeightPx by remember { mutableFloatStateOf(0f) }
    var slotTopInWindow by remember { mutableFloatStateOf(0f) }
    var cardHeightPx by remember { mutableFloatStateOf(0f) }
    var restingCardHeightPx by remember { mutableFloatStateOf(with(density) { 68.dp.toPx() }) }
    val restingCardHeightDp = with(density) { restingCardHeightPx.toDp() }
    val minRestingTopPx = with(density) { 10.dp.toPx() }

    if (isRitualExpanded) {
        BackHandler { onDismissRitualModal() }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .onGloballyPositioned { coords ->
                rootTopInWindow = coords.positionInWindow().y
                rootHeightPx = coords.size.height.toFloat()
            }
    ) {
        StarfieldBackdrop(
            goldColor = colors.primary,
            mistColor = colors.secondary,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .alpha(1f - ritualT * 0.55f)
        ) {
            OracleAsyncDrawable(
                resId = R.drawable.img_oracle_table,
                contentDescription = stringResource(R.string.cd_oracle_table_banner),
                alpha = 0.56f,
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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = (1f - ritualT * 1.15f).coerceIn(0f, 1f)
                    val s = 1f - 0.04f * ritualT
                    scaleX = s
                    scaleY = s
                }
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header with Streak, Language, Shuffle
                item(span = { GridItemSpan(3) }) {
                    OracleHeaderRow(
                        language = lang,
                        streakDays = state.progress.streakDays,
                        onToggleLanguage = onToggleLanguage,
                        onShuffleTable = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onShuffleTable()
                        }
                    )
                }

                // Collection Progress & Rank Strip
                item(span = { GridItemSpan(3) }) {
                    CollectionRankStrip(
                        unlockedCount = unlockedCount,
                        totalCount = totalCatalogSize,
                        rankTitle = state.progress.rank.localizedTitle(lang),
                        language = lang
                    )
                }

                // Daily Gift Chest Banner (once per day)
                if (state.isGiftAvailable) {
                    item(span = { GridItemSpan(3) }) {
                        DailyGiftBanner(
                            streakDays = state.progress.streakDays,
                            language = lang,
                            onClaim = onClaimDailyGift
                        )
                    }
                }

                // Resting slot placeholder for the single gliding ProphecyAssemblyCard
                item(span = { GridItemSpan(3) }) {
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(restingCardHeightDp)
                            .onGloballyPositioned { coords ->
                                if (!isRitualExpanded) {
                                    slotTopInWindow = coords.positionInWindow().y
                                }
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
                                val catUnlocked = state.visibleCharms.count { it.id in state.progress.unlockedCharmIds }
                                "$catName · $catUnlocked/${state.visibleCharms.size}"
                            }
                            lang == AppLanguage.RU ->
                                "Стол · $unlockedCount из $totalCatalogSize"
                            else ->
                                "Table · $unlockedCount of $totalCatalogSize"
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

                // Interactive Mystical Objects Grid (Unlocked + Locked Mystery Silhouettes)
                itemsIndexed(
                    items = state.visibleCharms,
                    key = { _, charm -> "${state.dealVersion}_${state.selectedCategory?.name ?: "mix"}_${charm.id}" }
                ) { index, charm ->
                    val isUnlocked = charm.id in state.progress.unlockedCharmIds
                    val selectionIndex = state.selectedCharms.indexOfFirst { it.id == charm.id }
                    val isSelected = selectionIndex >= 0
                    val isFull = !isSelected && state.selectedCharms.size >= MAX_SELECTED_CHARMS

                    CharmCurioTile(
                        charm = charm,
                        language = lang,
                        isUnlocked = isUnlocked,
                        selectionOrder = if (isSelected) selectionIndex + 1 else null,
                        enabled = !isFull && !state.isRolling,
                        revealDelayMs = (index % 12) * 18,
                        onClick = {
                            if (!isUnlocked) {
                                val msg = if (lang == AppLanguage.RU) {
                                    "Закрытый знак (${charm.rarity.titleRu}) — откройте через Дар дня или секретное комбо!"
                                } else {
                                    "Locked ${charm.rarity.titleEn} charm — unlock via Daily Gift or a secret combo!"
                                }
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            } else {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleCharm(charm)
                            }
                        }
                    )
                }

                item(span = { GridItemSpan(3) }) {
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }

            // Bottom Action Bar for Daily Limited Roll + Cast Fortune Card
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
                            if (!state.isRolling) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onSurpriseMe()
                            }
                        },
                        enabled = !state.isRolling,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = colors.surfaceContainerHigh,
                            contentColor = colors.primary
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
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
                            onOpenRitualModal()
                        },
                        enabled = state.canOpenRitual,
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
                            .testTag("predict_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        val label = when {
                            state.isRolling && lang == AppLanguage.RU -> "Выбор знаков…"
                            state.isRolling -> "Spinning…"
                            state.selectedCharms.size < MAX_SELECTED_CHARMS && lang == AppLanguage.RU ->
                                "Предсказать (${state.selectedCharms.size}/$MAX_SELECTED_CHARMS)"
                            state.selectedCharms.size < MAX_SELECTED_CHARMS ->
                                "Predict (${state.selectedCharms.size}/$MAX_SELECTED_CHARMS)"
                            lang == AppLanguage.RU -> "Предсказать"
                            else -> "Predict"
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

        // Intercept background touches when centered ritual card is active so user can tap outside to return
        if (isRitualExpanded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismissRitualModal
                    )
            )
        }

        // Single ProphecyAssemblyCard that glides smoothly in place from top slot to exact screen center
        val centeredOffsetY = ((rootHeightPx - cardHeightPx) / 2f).coerceAtLeast(0f)
        val cardOffsetY = when {
            isRitualExpanded && (ritualT >= 0.999f || slotTopInWindow <= 0f) && rootHeightPx > 0f ->
                centeredOffsetY
            slotTopInWindow > 0f && rootHeightPx > 0f -> {
                val restingOffsetY = (slotTopInWindow - rootTopInWindow).coerceAtLeast(minRestingTopPx)
                restingOffsetY + (centeredOffsetY - restingOffsetY) * ritualT
            }
            else -> 0f
        }
        val cardHorizontalPadding = lerpDp(16.dp, 22.dp, ritualT)

        ProphecyAssemblyCard(
            selectedCharms = state.selectedCharms,
            rouletteDisplayCharms = state.rouletteDisplayCharms,
            rouletteLockedCount = state.rouletteLockedCount,
            isRolling = state.isRolling,
            isRitualExpanded = isRitualExpanded,
            ritualProgress = ritualT,
            language = lang,
            onRemoveCharmAt = { idx ->
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onRemoveCharmAt(idx)
            },
            onClear = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClearSelection()
            },
            onRevealComplete = onCompleteRitual,
            onHoldGlowChange = onHoldGlowChange,
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(0, cardOffsetY.roundToInt()) }
                .padding(horizontal = cardHorizontalPadding)
                .alpha(if ((slotTopInWindow > 0f || isRitualExpanded) && rootHeightPx > 0f) 1f else 0f)
                .onSizeChanged { size ->
                    if (size.height > 0) {
                        cardHeightPx = size.height.toFloat()
                        if (!isRitualExpanded && ritualT < 0.01f) {
                            restingCardHeightPx = size.height.toFloat()
                        }
                    }
                }
        )
    }
}

@Composable
private fun OracleHeaderRow(
    language: AppLanguage,
    streakDays: Int,
    onToggleLanguage: () -> Unit,
    onShuffleTable: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = colors.primaryContainer.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.55f)),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    EightPointStarGlyph(
                        color = colors.primary,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (language == AppLanguage.RU) "Оракул" else "Oracle",
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.onBackground
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colors.primaryContainer.copy(alpha = 0.72f),
                        border = BorderStroke(0.8.dp, colors.primary.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Whatshot,
                                contentDescription = if (language == AppLanguage.RU) "Серия дней" else "Day streak",
                                tint = colors.primary,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "$streakDays",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.primary
                            )
                        }
                    }
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(0.dp)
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
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Translate,
                        contentDescription = if (language == AppLanguage.RU) "Сменить язык" else "Switch language",
                        tint = colors.primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = language.label,
                        style = MaterialTheme.typography.labelSmall,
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
                    tint = colors.primary,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}

@Composable
private fun CollectionRankStrip(
    unlockedCount: Int,
    totalCount: Int,
    rankTitle: String,
    language: AppLanguage
) {
    val colors = MaterialTheme.colorScheme
    val ratio = (unlockedCount.toFloat() / totalCount.coerceAtLeast(1)).coerceIn(0f, 1f)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.surface.copy(alpha = 0.78f),
        border = BorderStroke(0.8.dp, colors.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (language == AppLanguage.RU) "Ранг: $rankTitle" else "Rank: $rankTitle",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.primary
                )
                Text(
                    text = "$unlockedCount / $totalCount",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
            }
            LinearProgressIndicator(
                progress = { ratio },
                color = colors.primary,
                trackColor = colors.surfaceContainerHigh,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(50))
            )
        }
    }
}

@Composable
private fun DailyGiftBanner(
    streakDays: Int,
    language: AppLanguage,
    onClaim: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.primaryContainer.copy(alpha = 0.9f),
        border = BorderStroke(1.2.dp, colors.primary.copy(alpha = 0.85f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClaim)
            .testTag("daily_gift_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.primary.copy(alpha = 0.22f),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.CardGiftcard,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = if (language == AppLanguage.RU) "Дар дня готов!" else "Daily gift ready!",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onPrimaryContainer
                    )
                    Text(
                        text = if (streakDays % 7 == 0) {
                            if (language == AppLanguage.RU) {
                                "7-й день: гарантия редкого знака!"
                            } else {
                                "Day $streakDays: guaranteed Epic/Legendary!"
                            }
                        } else if (language == AppLanguage.RU) {
                            "Откройте новый знак в коллекцию"
                        } else {
                            "Unlock a mystery charm for your deck"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onPrimaryContainer.copy(alpha = 0.82f)
                    )
                }
            }
            Text(
                text = if (language == AppLanguage.RU) "Открыть" else "Open",
                style = MaterialTheme.typography.labelLarge,
                color = colors.primary
            )
        }
    }
}

@Composable
private fun ProphecyAssemblyCard(
    selectedCharms: List<OracleCharm>,
    rouletteDisplayCharms: List<OracleCharm>,
    rouletteLockedCount: Int,
    isRolling: Boolean,
    isRitualExpanded: Boolean,
    ritualProgress: Float,
    language: AppLanguage,
    onRemoveCharmAt: (Int) -> Unit,
    onClear: () -> Unit,
    onRevealComplete: () -> Unit,
    onHoldGlowChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val holdProgress = remember { Animatable(0f) }
    var isHolding by remember { mutableStateOf(false) }

    // Report smooth white brightening starting strictly at 1.5s, reaching ~0.9375 at 3.0s (and 1.0 at 3.1s)
    val glowAlpha = ((holdProgress.value * HOLD_RITUAL_DURATION_MS - 1500f) / 1600f).coerceIn(0f, 1f)
    LaunchedEffect(glowAlpha, isRitualExpanded) {
        onHoldGlowChange(if (isRitualExpanded) glowAlpha else 0f)
    }

    val vibrator = remember(context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    fun triggerPulse(durationMs: Long, amplitude: Int) {
        val vib = vibrator
        if (vib != null && vib.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val safeAmp = if (vib.hasAmplitudeControl()) {
                    amplitude.coerceIn(1, 255)
                } else {
                    VibrationEffect.DEFAULT_AMPLITUDE
                }
                vib.vibrate(VibrationEffect.createOneShot(durationMs, safeAmp))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(durationMs)
            }
        } else {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    LaunchedEffect(isRitualExpanded) {
        if (!isRitualExpanded) {
            isHolding = false
            vibrator?.cancel()
            holdProgress.snapTo(0f)
        }
    }

    val displayList = if (isRolling && rouletteDisplayCharms.isNotEmpty()) {
        rouletteDisplayCharms
    } else {
        selectedCharms
    }
    val hasHighRaritySelected = selectedCharms.any { it.rarity.sortOrder >= 2 }
    val allSelected = selectedCharms.size == MAX_SELECTED_CHARMS && !isRolling
    val cornerRadius = lerpDp(22.dp, 26.dp, ritualProgress)
    val verticalPad = lerpDp(14.dp, 22.dp, ritualProgress)
    val horizontalPad = lerpDp(12.dp, 20.dp, ritualProgress)
    val slotSize = lerpDp(40.dp, 50.dp, ritualProgress)
    val iconSize = lerpDp(20.dp, 25.dp, ritualProgress)

    val buttonScale by animateFloatAsState(
        targetValue = if (isHolding) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "hold_btn_scale"
    )
    val buttonLabelAlpha by animateFloatAsState(
        targetValue = if (isHolding || holdProgress.value > 0.04f) 0f else 1f,
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "hold_btn_label_alpha"
    )

    Surface(
        shape = RoundedCornerShape(cornerRadius),
        color = colors.surface.copy(alpha = 0.90f + 0.07f * ritualProgress),
        border = BorderStroke(
            width = if (isRitualExpanded || allSelected || hasHighRaritySelected) 1.6.dp else 1.dp,
            color = when {
                isRitualExpanded || allSelected -> colors.primary
                hasHighRaritySelected -> colors.secondary.copy(alpha = 0.85f)
                else -> colors.outlineVariant
            }
        ),
        tonalElevation = if (isRitualExpanded) 8.dp else 3.dp,
        shadowElevation = if (isRitualExpanded) 18.dp else 0.dp,
        modifier = modifier.testTag("prophecy_assembly_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPad, vertical = verticalPad),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = if (isRitualExpanded || ritualProgress > 0.3f) {
                        Arrangement.SpaceEvenly
                    } else {
                        Arrangement.spacedBy(6.dp)
                    },
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    repeat(MAX_SELECTED_CHARMS) { slotIndex ->
                        val charm = displayList.getOrNull(slotIndex)
                        val isLockedIn = isRolling && slotIndex < rouletteLockedCount
                        val slotScale by animateFloatAsState(
                            targetValue = if (isLockedIn) 1.09f else 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "slot_lock_scale_$slotIndex"
                        )
                        Surface(
                            shape = CircleShape,
                            color = when {
                                isLockedIn -> BurnishedGold.copy(alpha = 0.24f)
                                charm != null -> charm.category.accent.copy(alpha = 0.22f)
                                else -> colors.surfaceContainerHigh.copy(alpha = 0.6f)
                            },
                            border = BorderStroke(
                                width = if (isLockedIn || charm?.rarity == CharmRarity.LEGENDARY) 1.8.dp else 1.1.dp,
                                color = when {
                                    isLockedIn -> ChampagneGlow
                                    charm != null && charm.rarity.sortOrder >= 2 -> charm.rarity.accent
                                    charm != null -> charm.category.accent.copy(alpha = 0.8f)
                                    else -> colors.outlineVariant
                                }
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(slotSize)
                                .scale(slotScale)
                                .clip(CircleShape)
                                .clickable(enabled = charm != null && !isRolling && !isRitualExpanded) {
                                    onRemoveCharmAt(slotIndex)
                                }
                                .testTag("slot_${slotIndex + 1}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.clipToBounds()
                            ) {
                                AnimatedContent(
                                    targetState = charm?.id,
                                    transitionSpec = {
                                        val dur = if (isRolling) 125 else 210
                                        (slideInVertically(tween(dur, easing = FastOutSlowInEasing)) { -it } +
                                            fadeIn(tween(dur))) togetherWith
                                            (slideOutVertically(tween(dur, easing = FastOutSlowInEasing)) { it } +
                                                fadeOut(tween(dur)))
                                    },
                                    label = "slot_reel_$slotIndex"
                                ) { charmId ->
                                    val renderedCharm = displayList.getOrNull(slotIndex)?.takeIf { it.id == charmId }
                                        ?: charm?.takeIf { it.id == charmId }
                                    if (renderedCharm != null) {
                                        Icon(
                                            imageVector = renderedCharm.icon,
                                            contentDescription = renderedCharm.localizedName(language),
                                            tint = when {
                                                isLockedIn -> ChampagneGlow
                                                renderedCharm.rarity.sortOrder >= 2 -> renderedCharm.rarity.accent
                                                else -> renderedCharm.category.accent
                                            },
                                            modifier = Modifier.size(iconSize)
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
                }

                AnimatedVisibility(visible = selectedCharms.isNotEmpty() && !isRolling && !isRitualExpanded) {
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

            // Expand yellow-bordered "Узнать!" hold button smoothly inside the same card once centered
            AnimatedVisibility(
                visible = isRitualExpanded,
                enter = expandVertically(
                    animationSpec = tween(360, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f))
                ) + fadeIn(tween(320, delayMillis = 120)),
                exit = shrinkVertically(tween(240)) + fadeOut(tween(180))
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.height(22.dp))
                    val buttonShape = RoundedCornerShape(16.dp)
                    Surface(
                        shape = buttonShape,
                        color = Color.Transparent,
                        border = BorderStroke(1.6.dp, colors.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .scale(buttonScale)
                            .clip(buttonShape)
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onPress = {
                                        isHolding = true
                                        val fillJob = scope.launch {
                                            val remaining = (1f - holdProgress.value).coerceIn(0f, 1f)
                                            val duration = (remaining * HOLD_RITUAL_DURATION_MS)
                                                .toInt()
                                                .coerceAtLeast(80)
                                            holdProgress.animateTo(
                                                targetValue = 1f,
                                                animationSpec = tween(
                                                    durationMillis = duration,
                                                    easing = LinearEasing
                                                )
                                            )
                                            if (holdProgress.value >= 0.999f) {
                                                triggerPulse(110L, 255)
                                                isHolding = false
                                                onRevealComplete()
                                            }
                                        }
                                        // Accelerating haptic crescendo synced to hold progress (420ms -> 52ms interval)
                                        val hapticJob = scope.launch {
                                            while (isActive && holdProgress.value < 0.995f) {
                                                val p = holdProgress.value.coerceIn(0f, 1f)
                                                val ease = (1f - p).pow(1.45f)
                                                val pulseDurationMs = (16f + 18f * p).roundToInt().toLong()
                                                val amplitude = (55f + 200f * p).roundToInt().coerceIn(1, 255)
                                                val intervalMs = (52f + 368f * ease).roundToInt().toLong()
                                                triggerPulse(pulseDurationMs, amplitude)
                                                delay(intervalMs)
                                            }
                                        }
                                        try {
                                            awaitRelease()
                                        } finally {
                                            isHolding = false
                                            fillJob.cancel()
                                            hapticJob.cancel()
                                            if (holdProgress.value < 0.999f) {
                                                vibrator?.cancel()
                                                scope.launch {
                                                    holdProgress.animateTo(
                                                        targetValue = 0f,
                                                        animationSpec = tween(
                                                            durationMillis = 280,
                                                            easing = FastOutSlowInEasing
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                    }
                                )
                            }
                            .testTag("reveal_gold_button")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            // Solid yellow horizontal scale bar filling smoothly on hold
                            if (holdProgress.value > 0.002f) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(4.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(holdProgress.value.coerceIn(0f, 1f))
                                            .height(46.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(colors.primary)
                                    )
                                }
                            }

                            Text(
                                text = if (language == AppLanguage.RU) "Узнать!" else "Reveal!",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.primary,
                                maxLines = 1,
                                modifier = Modifier.alpha(buttonLabelAlpha)
                            )
                        }
                    }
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
    isUnlocked: Boolean,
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

    val rarityColor = charm.rarity.accent
    val borderColor = when {
        !isUnlocked -> colors.outlineVariant.copy(alpha = 0.42f)
        isSelected -> colors.primary
        charm.rarity.sortOrder >= 2 -> rarityColor.copy(alpha = 0.65f)
        else -> colors.outlineVariant.copy(alpha = 0.75f)
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = when {
            !isUnlocked -> colors.surface.copy(alpha = 0.46f)
            isSelected -> colors.surfaceContainerHigh
            else -> colors.surface.copy(alpha = if (enabled) 0.90f else 0.50f)
        },
        border = BorderStroke(
            width = if (isSelected) 1.6.dp else if (charm.rarity == CharmRarity.LEGENDARY && isUnlocked) 1.3.dp else 0.9.dp,
            color = borderColor
        ),
        tonalElevation = if (isSelected) 4.dp else 1.dp,
        modifier = Modifier
            .scale(tileScale)
            .alpha(if (isUnlocked) 1f else 0.72f)
            .fillMaxWidth()
            .height(106.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(enabled = !isUnlocked || enabled || isSelected, onClick = onClick)
            .testTag("charm_${charm.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Subtle radial halo
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                (if (isUnlocked) charm.category.accent else rarityColor)
                                    .copy(alpha = if (isSelected) 0.24f else if (isUnlocked) 0.11f else 0.05f),
                                Color.Transparent
                            )
                        )
                    )
            )

            // Rarity dot (top-left)
            if (charm.rarity != CharmRarity.COMMON) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(9.dp)
                        .size(7.dp)
                        .background(rarityColor.copy(alpha = if (isUnlocked) 0.95f else 0.55f), CircleShape)
                )
            }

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
                if (isUnlocked) {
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
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = if (language == AppLanguage.RU) "Закрытый знак" else "Locked charm",
                        tint = colors.onSurfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "???",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.onSurfaceVariant.copy(alpha = 0.65f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
