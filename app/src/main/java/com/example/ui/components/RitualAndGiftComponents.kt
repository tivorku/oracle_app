package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.domain.AppLanguage
import com.example.domain.CharmRarity
import com.example.domain.FortuneCardModel
import com.example.domain.OracleCharm
import com.example.ui.ComboDiscoveryBanner
import com.example.ui.card.FortuneCardView
import com.example.ui.theme.AntiqueAmber
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ChampagneGlow
import com.example.ui.theme.MidnightVelvet
import com.example.ui.theme.VelvetDarkInk
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

const val HOLD_RITUAL_DURATION_MS = 3500

/**
 * Full-screen prophecy reveal overlay triggered right after the 3.5s golden scale completes.
 * Plays a longer, silky golden-white flash bloom that dissolves smoothly into the prophecy card.
 */
@Composable
fun FullScreenProphecyOverlay(
    card: FortuneCardModel,
    rankLabel: String,
    newComboBanner: ComboDiscoveryBanner?,
    language: AppLanguage,
    isSharing: Boolean,
    onShare: () -> Unit,
    onOpenStudio: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    val flashAlpha = remember { Animatable(0f) }
    val cardScale = remember { Animatable(0.90f) }
    val cardAlpha = remember { Animatable(0f) }
    val smoothOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

    LaunchedEffect(card.createdAt) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        // 1. Extended luminous golden flash rising gently to full brightness
        flashAlpha.animateTo(
            targetValue = 1.0f,
            animationSpec = tween(durationMillis = 480, easing = smoothOut)
        )
        // 2. Soft radiant bloom hold
        delay(280L)
        // 3. Smoothly unveil the prophecy card as the flash dissolves
        launch {
            cardAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1050, easing = smoothOut)
            )
        }
        launch {
            cardScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1200, easing = smoothOut)
            )
        }
        flashAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 1500, easing = smoothOut)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightVelvet.copy(alpha = 0.97f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .testTag("fullscreen_prophecy_overlay")
    ) {
        StarfieldBackdrop(
            goldColor = BurnishedGold,
            mistColor = colors.secondary,
            starCount = 38
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .alpha(cardAlpha.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar with close
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = BurnishedGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (language == AppLanguage.RU) "Знак проявлен" else "Prophecy revealed",
                        style = MaterialTheme.typography.titleMedium,
                        color = ChampagneGlow
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("fullscreen_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = if (language == AppLanguage.RU) "Закрыть" else "Close",
                        tint = colors.onSurface
                    )
                }
            }

            // Center hero card (+ new combo reward pill)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .scale(cardScale.value)
                    .padding(vertical = 8.dp),
            ) {
                if (newComboBanner != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colors.primaryContainer,
                        border = BorderStroke(1.2.dp, BurnishedGold)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = BurnishedGold,
                                modifier = Modifier.size(15.dp)
                            )
                            val rewardHint = newComboBanner.rewardCharm?.let {
                                if (language == AppLanguage.RU) " · +${it.nameRu}" else " · +${it.nameEn}"
                            } ?: ""
                            Text(
                                text = (if (language == AppLanguage.RU) "Новое комбо: " else "New combo: ") +
                                    newComboBanner.combo.localizedTitle(language) + rewardHint,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = ChampagneGlow
                            )
                        }
                    }
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    FortuneCardView(
                        card = card,
                        language = language,
                        rankLabel = rankLabel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 370.dp)
                    )
                }
            }

            // Bottom Actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenStudio,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, colors.outline),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("fullscreen_customize_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Style,
                        contentDescription = null,
                        tint = BurnishedGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (language == AppLanguage.RU) "Оформить" else "Customize",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurface
                    )
                }

                Button(
                    onClick = onShare,
                    enabled = !isSharing,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BurnishedGold,
                        contentColor = MidnightVelvet
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("fullscreen_share_button")
                ) {
                    if (isSharing) {
                        CircularProgressIndicator(
                            color = MidnightVelvet,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (language == AppLanguage.RU) "Поделиться" else "Share",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Smooth warm golden-white flash layer
        if (flashAlpha.value > 0.005f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = flashAlpha.value),
                                ChampagneGlow.copy(alpha = flashAlpha.value * 0.96f),
                                BurnishedGold.copy(alpha = flashAlpha.value * 0.85f)
                            )
                        )
                    )
            )
        }
    }
}

/**
 * Celebratory modal revealed when claiming the daily gift chest.
 */
@Composable
fun DailyGiftDialog(
    charm: OracleCharm,
    streakDays: Int,
    language: AppLanguage,
    onDismiss: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    var appeared by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(60)
        appeared = true
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    val burstScale by animateFloatAsState(
        targetValue = if (appeared) 1f else 0.72f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "gift_burst_scale"
    )

    val rarityColor = charm.rarity.accent
    val isHighRarity = charm.rarity == CharmRarity.EPIC || charm.rarity == CharmRarity.LEGENDARY

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = colors.surface,
            border = BorderStroke(if (isHighRarity) 2.dp else 1.2.dp, rarityColor.copy(alpha = 0.85f)),
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .scale(burstScale)
                .testTag("daily_gift_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                rarityColor.copy(alpha = 0.16f),
                                Color.Transparent
                            )
                        )
                    )
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (language == AppLanguage.RU) "✦ ДАР ДНЯ ОТКРЫТ ✦" else "✦ DAILY GIFT UNLOCKED ✦",
                    style = MaterialTheme.typography.labelMedium,
                    letterSpacing = 1.6.sp,
                    color = colors.primary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(116.dp)) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    rarityColor.copy(alpha = 0.36f),
                                    Color.Transparent
                                )
                            )
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = colors.surfaceContainerHigh,
                        border = BorderStroke(2.dp, rarityColor),
                        modifier = Modifier.size(86.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = charm.icon,
                                contentDescription = charm.localizedName(language),
                                tint = rarityColor,
                                modifier = Modifier.size(44.dp)
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = rarityColor.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, rarityColor.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = charm.rarity.localizedTitle(language).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = rarityColor,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = charm.localizedName(language),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.onSurface,
                    textAlign = TextAlign.Center
                )

                val catName = if (language == AppLanguage.RU) charm.category.titleRu else charm.category.titleEn
                val omenName = if (language == AppLanguage.RU) charm.omenRu else charm.omenEn
                Text(
                    text = "$catName · $omenName",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                if (streakDays >= 3) {
                    Text(
                        text = if (language == AppLanguage.RU) {
                            "🔥 Серия $streakDays дн. повысила шанс редкости!"
                        } else {
                            "🔥 $streakDays-day streak boosted rarity odds!"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primary,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("daily_gift_close_button")
                ) {
                    Text(
                        text = if (language == AppLanguage.RU) "Добавить в коллекцию" else "Add to collection",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
