package com.example.ui.card

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.AppLanguage
import com.example.domain.CharmRarity
import com.example.domain.FortuneCardModel
import com.example.domain.OracleCatalog
import com.example.ui.components.EightPointStarGlyph
import com.example.ui.components.OracleAsyncDrawable
import com.example.ui.components.OrnamentalDivider
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ManropeFamily
import com.example.ui.theme.PlayfairDisplayFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FortuneCardView(
    card: FortuneCardModel,
    language: AppLanguage,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    rankLabel: String? = null
) {
    val theme = card.cardTheme
    val cornerRadius = if (compact) 18.dp else 26.dp
    val shape = RoundedCornerShape(cornerRadius)
    val charms = remember(card.charmIds) { OracleCatalog.charmsByIds(card.charmIds) }
    val hasRareHighlight = card.maxRarity == CharmRarity.EPIC || card.maxRarity == CharmRarity.LEGENDARY
    val highlightColor = if (card.maxRarity == CharmRarity.LEGENDARY) BurnishedGold else card.maxRarity.accent

    val formattedDate = remember(card.createdAt, language) {
        val locale = if (language == AppLanguage.RU) Locale("ru") else Locale.ENGLISH
        SimpleDateFormat("d MMMM yyyy", locale).format(Date(card.createdAt)).uppercase(locale)
    }

    val prophecy = card.localizedProphecy(language)
    val omenTitle = card.localizedTitle(language).uppercase(Locale.getDefault())
    val matchedCombo = card.combo

    Box(
        modifier = modifier
            .aspectRatio(3f / 4f)
            .shadow(
                elevation = if (compact) 6.dp else if (hasRareHighlight) 24.dp else 18.dp,
                shape = shape,
                ambientColor = (if (hasRareHighlight) highlightColor else theme.accentColor).copy(alpha = 0.35f),
                spotColor = (if (hasRareHighlight) highlightColor else theme.accentColor).copy(alpha = 0.45f)
            )
            .clip(shape)
            .then(
                if (hasRareHighlight) {
                    Modifier.border(
                        width = if (compact) 1.5.dp else 2.2.dp,
                        color = highlightColor.copy(alpha = 0.85f),
                        shape = shape
                    )
                } else {
                    Modifier
                }
            )
            .background(theme.backgroundColor)
    ) {
        // Background Artwork or Procedural Lunar Amethyst Star Chart
        val drawableRes = theme.backgroundDrawableRes
        if (drawableRes != null) {
            OracleAsyncDrawable(
                resId = drawableRes,
                contentDescription = stringResource(R.string.cd_card_background),
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                theme.backgroundColor.copy(alpha = if (theme.isDark) 0.56f else 0.44f),
                                theme.backgroundColor.copy(alpha = if (theme.isDark) 0.18f else 0.08f)
                            )
                        )
                    )
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(theme.secondaryBgColor, theme.backgroundColor)
                        )
                    )
            )
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            theme.accentColor.copy(alpha = 0.24f),
                            Color.Transparent
                        ),
                        center = Offset(size.width / 2f, size.height * 0.42f),
                        radius = size.width * 0.72f
                    ),
                    center = Offset(size.width / 2f, size.height * 0.42f),
                    radius = size.width * 0.72f
                )
                drawCircle(
                    color = theme.accentColor.copy(alpha = 0.22f),
                    radius = size.width * 0.36f,
                    style = Stroke(width = 1.dp.toPx())
                )
                drawCircle(
                    color = theme.accentColor.copy(alpha = 0.14f),
                    radius = size.width * 0.42f,
                    style = Stroke(width = 0.8.dp.toPx())
                )
                val starPoints = listOf(
                    0.15f to 0.14f, 0.84f to 0.13f, 0.22f to 0.26f, 0.78f to 0.23f,
                    0.12f to 0.52f, 0.88f to 0.49f, 0.17f to 0.77f, 0.82f to 0.74f,
                    0.28f to 0.88f, 0.73f to 0.86f
                )
                starPoints.forEachIndexed { idx, (fx, fy) ->
                    drawCircle(
                        color = theme.accentColor.copy(alpha = 0.55f),
                        radius = if (idx % 3 == 0) 2.2.dp.toPx() else 1.3.dp.toPx(),
                        center = Offset(size.width * fx, size.height * fy)
                    )
                }
            }
        }

        // Double hairline frame
        val frameAccent = if (hasRareHighlight) highlightColor else theme.accentColor
        val outerPad = if (compact) 8.dp else 14.dp
        val innerPad = if (compact) 11.dp else 19.dp
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(outerPad)
                .border(
                    width = if (compact) 0.9.dp else 1.2.dp,
                    color = frameAccent.copy(alpha = if (hasRareHighlight) 0.85f else theme.frameAlpha),
                    shape = RoundedCornerShape(cornerRadius - 6.dp)
                )
        )
        if (!compact) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPad)
                    .border(
                        width = 0.6.dp,
                        color = frameAccent.copy(alpha = theme.frameAlpha * 0.55f),
                        shape = RoundedCornerShape(cornerRadius - 10.dp)
                    )
            )
        }

        // Card Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = if (compact) 14.dp else 28.dp,
                    vertical = if (compact) 13.dp else 26.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Emblem & Omen Header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EightPointStarGlyph(
                        color = frameAccent,
                        modifier = Modifier.size(if (compact) 13.dp else 20.dp)
                    )
                    if (!compact && hasRareHighlight) {
                        Surface(
                            color = highlightColor.copy(alpha = if (theme.isDark) 0.22f else 0.16f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(0.7.dp, highlightColor.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = card.maxRarity.localizedTitle(language).uppercase(Locale.getDefault()),
                                fontFamily = ManropeFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 8.5.sp,
                                letterSpacing = 1.sp,
                                color = if (theme.isDark) highlightColor else theme.textColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(if (compact) 4.dp else 7.dp))
                Text(
                    text = if (language == AppLanguage.RU) "ОРАКУЛ" else "ORACLE",
                    fontFamily = ManropeFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (compact) 8.sp else 10.sp,
                    letterSpacing = if (compact) 2.sp else 3.sp,
                    color = frameAccent
                )
                if (!compact) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = omenTitle,
                        fontFamily = ManropeFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 10.5.sp,
                        letterSpacing = 1.5.sp,
                        color = theme.mutedTextColor,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (matchedCombo != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            color = theme.accentColor.copy(alpha = if (theme.isDark) 0.18f else 0.13f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(0.7.dp, theme.accentColor.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = frameAccent,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = matchedCombo.localizedTitle(language),
                                    fontFamily = ManropeFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 9.5.sp,
                                    color = theme.textColor.copy(alpha = 0.92f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OrnamentalDivider(
                        color = frameAccent,
                        modifier = Modifier
                            .width(120.dp)
                            .height(10.dp)
                    )
                }
            }

            // Center Prophecy Text
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                AnimatedContent(
                    targetState = prophecy,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "card_prophecy"
                ) { text ->
                    val fontSize = when {
                        compact -> 11.sp
                        text.length > 220 -> 15.5.sp
                        text.length > 150 -> 17.5.sp
                        text.length > 100 -> 19.sp
                        else -> 21.sp
                    }
                    val lineHeight = when {
                        compact -> 15.sp
                        text.length > 220 -> 22.sp
                        text.length > 150 -> 25.sp
                        else -> 28.sp
                    }
                    Text(
                        text = text,
                        fontFamily = PlayfairDisplayFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = fontSize,
                        lineHeight = lineHeight,
                        color = theme.textColor,
                        textAlign = TextAlign.Center,
                        maxLines = if (compact) 5 else 10,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (!compact && card.dedication.isNotBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (language == AppLanguage.RU) {
                            "Для: ${card.dedication}"
                        } else {
                            "For: ${card.dedication}"
                        },
                        fontFamily = ManropeFamily,
                        fontSize = 13.sp,
                        color = frameAccent,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Footer: Charms, Rank & Date
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (!compact) {
                    OrnamentalDivider(
                        color = frameAccent,
                        modifier = Modifier
                            .width(96.dp)
                            .height(10.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                if (card.showCharms && charms.isNotEmpty()) {
                    if (compact) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            charms.take(4).forEach { charm ->
                                Icon(
                                    imageVector = charm.icon,
                                    contentDescription = charm.localizedName(language),
                                    tint = frameAccent.copy(alpha = 0.85f),
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            if (charms.size > 4) {
                                Text(
                                    text = "+${charms.size - 4}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = theme.mutedTextColor,
                                    fontSize = 9.sp
                                )
                            }
                        }
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            charms.forEach { charm ->
                                Surface(
                                    color = theme.accentColor.copy(alpha = if (theme.isDark) 0.14f else 0.12f),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(
                                        0.6.dp,
                                        charm.rarity.accent.copy(alpha = 0.45f)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = charm.icon,
                                            contentDescription = null,
                                            tint = if (charm.rarity == CharmRarity.COMMON) frameAccent else charm.rarity.accent,
                                            modifier = Modifier.size(10.5.dp)
                                        )
                                        Text(
                                            text = charm.localizedName(language),
                                            fontFamily = ManropeFamily,
                                            fontSize = 9.5.sp,
                                            color = theme.textColor.copy(alpha = 0.88f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (!compact && (card.showDate || !rankLabel.isNullOrBlank())) {
                    Spacer(modifier = Modifier.height(8.dp))
                    val footerLine = buildList {
                        if (!rankLabel.isNullOrBlank()) add(rankLabel.uppercase(Locale.getDefault()))
                        if (card.showDate) add(formattedDate)
                    }.joinToString("  ·  ")
                    Text(
                        text = footerLine,
                        fontFamily = ManropeFamily,
                        fontSize = 8.5.sp,
                        letterSpacing = 1.4.sp,
                        color = theme.mutedTextColor.copy(alpha = 0.82f),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
