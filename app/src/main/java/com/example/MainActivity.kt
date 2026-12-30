package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.domain.AppLanguage
import com.example.domain.OracleCatalog
import com.example.ui.MAX_SELECTED_CHARMS
import com.example.ui.OracleViewModel
import com.example.ui.archive.ArchiveScreen
import com.example.ui.card.FortuneCardStudioScreen
import com.example.ui.components.FullScreenProphecyOverlay
import com.example.ui.table.OracleTableScreen
import com.example.ui.theme.OracleTheme

const val ROUTE_TABLE = "oracle_table"
const val ROUTE_CARD = "fortune_card"
const val ROUTE_ARCHIVE = "fortune_archive"

private data class NavDestinationItem(
    val route: String,
    val labelRu: String,
    val labelEn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val oracleDestinations = listOf(
    NavDestinationItem(
        route = ROUTE_TABLE,
        labelRu = "Стол",
        labelEn = "Table",
        selectedIcon = Icons.Rounded.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_table"
    ),
    NavDestinationItem(
        route = ROUTE_ARCHIVE,
        labelRu = "Архив",
        labelEn = "Archive",
        selectedIcon = Icons.Rounded.Bookmarks,
        unselectedIcon = Icons.Outlined.Bookmarks,
        testTag = "nav_archive"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            OracleTheme {
                OracleAppRoot()
            }
        }
    }
}

@Composable
fun OracleAppRoot(
    viewModel: OracleViewModel = viewModel()
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_TABLE

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val archive by viewModel.archive.collectAsStateWithLifecycle()
    val archiveStats by viewModel.archiveStats.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val colors = MaterialTheme.colorScheme

    // Refresh daily roll limit & streak cleanly when app returns to foreground on a new day
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshDayIfNeeded()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val rankLabel = "${state.progress.rank.localizedTitle(state.language)} · ${state.progress.unlockedCharmIds.size}/${OracleCatalog.allCharms.size}"

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    var holdGlowAlpha by remember { mutableFloatStateOf(0f) }

    val isRitualActive = currentRoute == ROUTE_TABLE &&
        state.isRitualModalOpen &&
        state.selectedCharms.size == MAX_SELECTED_CHARMS &&
        !state.showFullScreenReveal

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = colors.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                AnimatedVisibility(
                    visible = !isRitualActive,
                    enter = slideInVertically(tween(340)) { it } + fadeIn(tween(260)),
                    exit = slideOutVertically(tween(260)) { it } + fadeOut(tween(220))
                ) {
                    NavigationBar(
                        containerColor = colors.surfaceContainerLow,
                        tonalElevation = 6.dp
                    ) {
                oracleDestinations.forEach { dest ->
                    val selected = currentRoute == dest.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = { navigateToTab(dest.route) },
                        icon = {
                            val iconVector = if (selected) dest.selectedIcon else dest.unselectedIcon
                            if (dest.route == ROUTE_ARCHIVE && archive.isNotEmpty()) {
                                BadgedBox(
                                    badge = {
                                        Badge(
                                            containerColor = colors.primary,
                                            contentColor = colors.onPrimary
                                        ) {
                                            Text(text = if (archive.size > 99) "99+" else "${archive.size}")
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = iconVector,
                                        contentDescription = if (state.language == AppLanguage.RU) dest.labelRu else dest.labelEn
                                    )
                                }
                            } else if (dest.route == ROUTE_TABLE && state.isGiftAvailable) {
                                BadgedBox(
                                    badge = {
                                        Badge(containerColor = colors.primary)
                                    }
                                ) {
                                    Icon(
                                        imageVector = iconVector,
                                        contentDescription = if (state.language == AppLanguage.RU) dest.labelRu else dest.labelEn
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = iconVector,
                                    contentDescription = if (state.language == AppLanguage.RU) dest.labelRu else dest.labelEn
                                )
                            }
                        },
                        label = {
                            Text(
                                text = if (state.language == AppLanguage.RU) dest.labelRu else dest.labelEn,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = colors.primary,
                            selectedTextColor = colors.primary,
                            indicatorColor = colors.primaryContainer,
                            unselectedIconColor = colors.onSurfaceVariant,
                            unselectedTextColor = colors.onSurfaceVariant
                        ),
                        modifier = Modifier.testTag(dest.testTag)
                    )
                }
                    }
                }
            }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ROUTE_TABLE,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (isRitualActive) 0.dp else innerPadding.calculateBottomPadding())
        ) {
            composable(ROUTE_TABLE) {
                OracleTableScreen(
                    state = state,
                    onToggleLanguage = viewModel::toggleLanguage,
                    onOpenRitualModal = viewModel::openRitualModal,
                    onDismissRitualModal = viewModel::dismissRitualModal,
                    onCompleteRitual = viewModel::completeRitual,
                    onHoldGlowChange = { alpha -> holdGlowAlpha = alpha },
                    onClaimDailyGift = viewModel::claimDailyGift,
                    onDismissGiftDialog = viewModel::dismissGiftDialog,
                    onToggleCharm = viewModel::toggleCharm,
                    onRemoveCharmAt = viewModel::removeCharmAt,
                    onClearSelection = viewModel::clearSelection,
                    onShuffleTable = viewModel::shuffleTable,
                    onSurpriseMe = { viewModel.surpriseMe() },
                    onSelectCategory = viewModel::selectCategory,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
                )
            }

            composable(ROUTE_CARD) {
                FortuneCardStudioScreen(
                    card = state.activeCard,
                    rankLabel = rankLabel,
                    newComboBanner = state.newComboBanner,
                    language = state.language,
                    isSharing = state.isSharingCard,
                    onDismissComboBanner = viewModel::dismissComboBanner,
                    onToggleLanguage = viewModel::toggleLanguage,
                    onSelectTheme = viewModel::setCardTheme,
                    onReweave = viewModel::reweaveActiveCard,
                    onToggleFavorite = viewModel::toggleActiveFavorite,
                    onDedicationChange = viewModel::setDedication,
                    onToggleShowCharms = viewModel::toggleShowCharms,
                    onToggleShowDate = viewModel::toggleShowDate,
                    onShareCard = { viewModel.shareActiveCard(context) },
                    onGoToTable = { navigateToTab(ROUTE_TABLE) },
                    modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
                )
            }

            composable(ROUTE_ARCHIVE) {
                ArchiveScreen(
                    cards = archive,
                    stats = archiveStats,
                    progress = state.progress,
                    showFavoritesOnly = state.showFavoritesOnly,
                    language = state.language,
                    onToggleFavoritesFilter = viewModel::toggleFavoritesFilter,
                    onOpenCard = { card ->
                        viewModel.openArchivedCard(card) {
                            navigateToTab(ROUTE_CARD)
                        }
                    },
                    onToggleFavorite = viewModel::toggleArchiveFavorite,
                    onSetFeedback = viewModel::setCardFeedback,
                    onDeleteCard = viewModel::deleteArchivedCard,
                    onGoToTable = { navigateToTab(ROUTE_TABLE) },
                    modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
                )
            }
        }
        }

        // Edge-to-edge white brightening from 1.5s to 3.0s (~0.94 alpha), continuing smoothly to 1.0 at 3.1s
        if (holdGlowAlpha > 0.002f && !state.showFullScreenReveal) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ComposeColor.White.copy(alpha = holdGlowAlpha))
            )
        }

        val revealCard = state.activeCard
        if (state.showFullScreenReveal && revealCard != null) {
            BackHandler { viewModel.dismissFullScreenReveal() }
            FullScreenProphecyOverlay(
                card = revealCard,
                rankLabel = rankLabel,
                newComboBanner = state.newComboBanner,
                language = state.language,
                isSharing = state.isSharingCard,
                initialFlashAlpha = holdGlowAlpha.coerceAtLeast(0.9375f),
                onShare = { viewModel.shareActiveCard(context) },
                onOpenStudio = {
                    viewModel.dismissFullScreenReveal()
                    navigateToTab(ROUTE_CARD)
                },
                onDismiss = viewModel::dismissFullScreenReveal
            )
        }
    }
}
