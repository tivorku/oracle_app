package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FortuneRepository
import com.example.data.OracleDatabase
import com.example.domain.AppLanguage
import com.example.domain.ArchiveStats
import com.example.domain.CardTheme
import com.example.domain.CharmCategory
import com.example.domain.CharmRarity
import com.example.domain.FortuneCardModel
import com.example.domain.OracleCatalog
import com.example.domain.OracleCharm
import com.example.domain.OracleCombo
import com.example.domain.OracleCombos
import com.example.domain.PlayerProgress
import com.example.ui.card.FortuneCardRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.random.Random

const val MAX_SELECTED_CHARMS = 5
const val MIN_SELECTED_CHARMS = 2
const val DAILY_ROLL_LIMIT = 3

data class ComboDiscoveryBanner(
    val combo: OracleCombo,
    val rewardCharm: OracleCharm?
)

data class OracleUiState(
    val language: AppLanguage = AppLanguage.RU,
    val progress: PlayerProgress = PlayerProgress(),
    val todayDate: String = currentLocalDateString(),
    val tableCharms: List<OracleCharm> = OracleCatalog.dealTable(count = 12),
    val selectedCharms: List<OracleCharm> = emptyList(),
    val selectedCategory: CharmCategory? = null,
    val activeCard: FortuneCardModel? = null,
    val variantShift: Int = 0,
    val showFavoritesOnly: Boolean = false,
    val isSharingCard: Boolean = false,
    val dealVersion: Int = 0,
    val isRolling: Boolean = false,
    val rouletteTick: Int = 0,
    val rouletteDisplayCharms: List<OracleCharm> = emptyList(),
    val rouletteLockedCount: Int = 0,
    val ritualCompleted: Boolean = false,
    val isRitualModalOpen: Boolean = false,
    val showFullScreenReveal: Boolean = false,
    val pendingGiftCharm: OracleCharm? = null,
    val newComboBanner: ComboDiscoveryBanner? = null
) {
    val visibleCharms: List<OracleCharm>
        get() = if (selectedCategory == null) {
            tableCharms
        } else {
            OracleCatalog.allCharms
                .filter { it.category == selectedCategory }
                .sortedWith(
                    compareByDescending<OracleCharm> { it.id in progress.unlockedCharmIds }
                        .thenBy { it.rarity.sortOrder }
                )
        }

    val remainingRolls: Int
        get() = progress.remainingRolls(todayDate, DAILY_ROLL_LIMIT)

    val isGiftAvailable: Boolean
        get() = progress.isGiftAvailable(todayDate)

    val canOpenRitual: Boolean
        get() = selectedCharms.size == MAX_SELECTED_CHARMS && !isRolling

    val needsHoldRitual: Boolean
        get() = isRitualModalOpen &&
            selectedCharms.size == MAX_SELECTED_CHARMS &&
            !ritualCompleted &&
            !isRolling

    val livePreview: String
        get() = if (ritualCompleted && !isRolling && selectedCharms.size >= MIN_SELECTED_CHARMS) {
            OracleCatalog.buildLivePreview(selectedCharms, language)
        } else {
            ""
        }

    val canCastFortune: Boolean
        get() = selectedCharms.size == MAX_SELECTED_CHARMS && !isRolling

    val activeComboPreview: OracleCombo?
        get() = if (ritualCompleted && !isRolling && selectedCharms.size >= MIN_SELECTED_CHARMS) {
            OracleCombos.findMatchingCombo(selectedCharms)
        } else {
            null
        }
}

fun currentLocalDateString(daysOffset: Int = 0): String {
    val cal = Calendar.getInstance()
    if (daysOffset != 0) cal.add(Calendar.DAY_OF_YEAR, daysOffset)
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
}

class OracleViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FortuneRepository by lazy {
        val db = OracleDatabase.getInstance(application)
        FortuneRepository(db.fortuneDao(), db.playerProgressDao())
    }

    private val _uiState = MutableStateFlow(OracleUiState())
    val uiState: StateFlow<OracleUiState> = _uiState.asStateFlow()

    val archive: StateFlow<List<FortuneCardModel>> = repository.archive
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val archiveStats: StateFlow<ArchiveStats> = archive
        .map { cards -> computeArchiveStats(cards) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ArchiveStats()
        )

    private var rouletteJob: Job? = null

    init {
        viewModelScope.launch {
            val loaded = repository.getOrInitProgress()
            val today = currentLocalDateString()
            val yesterday = currentLocalDateString(-1)

            val updatedStreak = when (loaded.lastVisitDate) {
                today -> loaded.streakDays.coerceAtLeast(1)
                yesterday -> (loaded.streakDays + 1).coerceAtLeast(1)
                else -> 1
            }
            val resetRollsUsed = if (loaded.lastRollDate == today) loaded.rollsUsedToday else 0
            val synced = loaded.copy(
                lastVisitDate = today,
                streakDays = updatedStreak,
                rollsUsedToday = resetRollsUsed,
                lastRollDate = today
            )
            repository.saveProgress(synced)

            _uiState.update { state ->
                state.copy(
                    todayDate = today,
                    progress = synced,
                    tableCharms = OracleCatalog.dealTable(
                        count = 12,
                        seedOffset = state.dealVersion * 37,
                        unlockedIds = synced.unlockedCharmIds
                    )
                )
            }

            repository.progress.collect { latest ->
                _uiState.update { it.copy(progress = latest) }
            }
        }
    }

    fun refreshDayIfNeeded() {
        val today = currentLocalDateString()
        val current = _uiState.value
        if (current.todayDate == today) return

        val yesterday = currentLocalDateString(-1)
        val nextStreak = when (current.progress.lastVisitDate) {
            yesterday -> current.progress.streakDays + 1
            today -> current.progress.streakDays
            else -> 1
        }
        val updated = current.progress.copy(
            lastVisitDate = today,
            streakDays = nextStreak,
            rollsUsedToday = 0,
            lastRollDate = today
        )
        _uiState.update { it.copy(todayDate = today, progress = updated) }
        viewModelScope.launch { repository.saveProgress(updated) }
    }

    fun toggleLanguage() {
        _uiState.update { state ->
            val next = if (state.language == AppLanguage.RU) AppLanguage.EN else AppLanguage.RU
            state.copy(language = next)
        }
    }

    fun openRitualModal() {
        val state = _uiState.value
        if (state.selectedCharms.size != MAX_SELECTED_CHARMS || state.isRolling) return
        _uiState.update { it.copy(isRitualModalOpen = true, ritualCompleted = false) }
    }

    fun dismissRitualModal() {
        _uiState.update { it.copy(isRitualModalOpen = false) }
    }

    fun completeRitual() {
        _uiState.update { it.copy(isRitualModalOpen = false, ritualCompleted = true) }
        castFortune {
            _uiState.update { it.copy(showFullScreenReveal = true) }
        }
    }

    fun dismissFullScreenReveal() {
        _uiState.update { it.copy(showFullScreenReveal = false) }
    }

    fun selectCategory(category: CharmCategory?) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun toggleCharm(charm: OracleCharm) {
        val state = _uiState.value
        if (state.isRolling) return
        if (charm.id !in state.progress.unlockedCharmIds) return

        _uiState.update { s ->
            val current = s.selectedCharms
            if (current.any { it.id == charm.id }) {
                s.copy(
                    selectedCharms = current.filterNot { it.id == charm.id },
                    variantShift = 0,
                    ritualCompleted = false
                )
            } else if (current.size < MAX_SELECTED_CHARMS) {
                val nextList = current + charm
                s.copy(
                    selectedCharms = nextList,
                    variantShift = 0,
                    ritualCompleted = false
                )
            } else {
                s
            }
        }
    }

    fun removeCharmAt(index: Int) {
        if (_uiState.value.isRolling) return
        _uiState.update { state ->
            if (index !in state.selectedCharms.indices) return@update state
            val updated = state.selectedCharms.toMutableList().apply { removeAt(index) }
            state.copy(
                selectedCharms = updated,
                variantShift = 0,
                isRitualModalOpen = false,
                ritualCompleted = false
            )
        }
    }

    fun clearSelection() {
        if (_uiState.value.isRolling) return
        _uiState.update {
            it.copy(
                selectedCharms = emptyList(),
                variantShift = 0,
                isRitualModalOpen = false,
                ritualCompleted = false
            )
        }
    }

    fun shuffleTable() {
        _uiState.update { state ->
            val nextDeal = state.dealVersion + 1
            val fresh = OracleCatalog.dealTable(
                count = 12,
                seedOffset = nextDeal * 37,
                unlockedIds = state.progress.unlockedCharmIds
            )
            state.copy(
                tableCharms = fresh,
                selectedCategory = null,
                dealVersion = nextDeal
            )
        }
    }

    /**
     * Automatic daily roll limited to 3 times per day, selecting ONLY unlocked charms,
     * with a 1.5-second decelerating roulette slot animation.
     */
    fun surpriseMe(ignoreDailyLimit: Boolean = false) {
        refreshDayIfNeeded()
        val snapshot = _uiState.value
        if (snapshot.isRolling) return

        val today = snapshot.todayDate
        if (!ignoreDailyLimit && snapshot.progress.remainingRolls(today, DAILY_ROLL_LIMIT) <= 0) {
            return
        }

        val unlockedPool = OracleCatalog.allCharms.filter { it.id in snapshot.progress.unlockedCharmIds }
        if (unlockedPool.isEmpty()) return

        if (!ignoreDailyLimit) {
            val usedToday = if (snapshot.progress.lastRollDate == today) {
                snapshot.progress.rollsUsedToday + 1
            } else {
                1
            }
            val updatedProgress = snapshot.progress.copy(
                rollsUsedToday = usedToday,
                lastRollDate = today
            )
            _uiState.update { it.copy(progress = updatedProgress) }
            viewModelScope.launch { repository.saveProgress(updatedProgress) }
        }

        val finalPicks = unlockedPool.shuffled().take(minOf(5, unlockedPool.size))
        // Smooth progressive deceleration where slots lock in one by one near the end
        val frameDelaysMs = listOf(75L, 82L, 92L, 104L, 120L, 138L, 160L, 185L, 215L, 250L, 280L, 310L)

        rouletteJob?.cancel()
        rouletteJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isRolling = true,
                    ritualCompleted = false,
                    rouletteLockedCount = 0,
                    rouletteDisplayCharms = unlockedPool.shuffled().take(5)
                )
            }

            frameDelaysMs.forEachIndexed { idx, delayMs ->
                delay(delayMs)
                val lockedCount = when {
                    idx >= 11 -> 5
                    idx >= 9 -> 4
                    idx >= 8 -> 3
                    idx >= 7 -> 2
                    idx >= 6 -> 1
                    else -> 0
                }.coerceAtMost(finalPicks.size)

                val currentDisplay = MutableList(finalPicks.size) { slot ->
                    if (slot < lockedCount) {
                        finalPicks[slot]
                    } else {
                        unlockedPool.random()
                    }
                }

                _uiState.update { state ->
                    state.copy(
                        rouletteTick = idx + 1,
                        rouletteLockedCount = lockedCount,
                        rouletteDisplayCharms = currentDisplay
                    )
                }
            }

            delay(180L)
            // Roll ONLY picks random unlocked items; user holds 3.5s to reveal prophecy!
            _uiState.update { state ->
                state.copy(
                    isRolling = false,
                    selectedCharms = finalPicks,
                    rouletteDisplayCharms = emptyList(),
                    rouletteLockedCount = 0,
                    variantShift = 0,
                    ritualCompleted = false
                )
            }
        }
    }

    /**
     * Daily Gift chest claim — unlocks 1 random locked charm with streak-boosted rarity odds.
     * Day 7, 14, 21... guarantees EPIC or LEGENDARY!
     */
    fun claimDailyGift() {
        refreshDayIfNeeded()
        val state = _uiState.value
        if (!state.isGiftAvailable) return

        val reward = pickRandomLockedCharm(
            unlockedIds = state.progress.unlockedCharmIds,
            streakDays = state.progress.streakDays
        ) ?: return

        val updatedProgress = state.progress.copy(
            unlockedCharmIds = state.progress.unlockedCharmIds + reward.id,
            lastGiftDate = state.todayDate
        )

        _uiState.update { s ->
            s.copy(
                progress = updatedProgress,
                pendingGiftCharm = reward,
                tableCharms = OracleCatalog.dealTable(
                    count = 12,
                    seedOffset = (s.dealVersion + 1) * 37,
                    unlockedIds = updatedProgress.unlockedCharmIds
                ),
                dealVersion = s.dealVersion + 1
            )
        }
        viewModelScope.launch { repository.saveProgress(updatedProgress) }
    }

    fun dismissGiftDialog() {
        _uiState.update { it.copy(pendingGiftCharm = null) }
    }

    fun dismissComboBanner() {
        _uiState.update { it.copy(newComboBanner = null) }
    }

    fun castFortune(onReady: () -> Unit) {
        val snapshot = _uiState.value
        if (snapshot.selectedCharms.size < MIN_SELECTED_CHARMS) return

        val theme = snapshot.activeCard?.cardTheme ?: CardTheme.CELESTIAL
        val dedication = snapshot.activeCard?.dedication ?: ""
        val showCharms = snapshot.activeCard?.showCharms ?: true
        val showDate = snapshot.activeCard?.showDate ?: true

        val crafted = OracleCatalog.weaveFortune(
            selectedCharms = snapshot.selectedCharms,
            cardTheme = theme,
            variantShift = snapshot.variantShift
        ).copy(
            dedication = dedication,
            showCharms = showCharms,
            showDate = showDate,
            createdAt = System.currentTimeMillis()
        )

        val matchedCombo = crafted.combo
        var banner: ComboDiscoveryBanner? = null
        var updatedProgress = snapshot.progress

        if (matchedCombo != null && matchedCombo.id !in snapshot.progress.discoveredComboIds) {
            val bonusCharm = pickRandomLockedCharm(
                unlockedIds = snapshot.progress.unlockedCharmIds,
                streakDays = snapshot.progress.streakDays
            )
            val nextUnlocked = if (bonusCharm != null) {
                snapshot.progress.unlockedCharmIds + bonusCharm.id
            } else {
                snapshot.progress.unlockedCharmIds
            }
            updatedProgress = snapshot.progress.copy(
                unlockedCharmIds = nextUnlocked,
                discoveredComboIds = snapshot.progress.discoveredComboIds + matchedCombo.id
            )
            banner = ComboDiscoveryBanner(combo = matchedCombo, rewardCharm = bonusCharm)
        }

        _uiState.update {
            it.copy(
                activeCard = crafted,
                progress = updatedProgress,
                newComboBanner = banner
            )
        }
        onReady()

        viewModelScope.launch {
            if (banner != null) {
                repository.saveProgress(updatedProgress)
            }
            val savedId = repository.save(crafted)
            _uiState.update { state ->
                val active = state.activeCard
                if (active != null && active.createdAt == crafted.createdAt) {
                    state.copy(activeCard = active.copy(id = savedId))
                } else {
                    state
                }
            }
        }
    }

    fun reweaveActiveCard() {
        val current = _uiState.value.activeCard ?: return
        val charms = OracleCatalog.charmsByIds(current.charmIds)
        if (charms.isEmpty()) return

        val nextShift = _uiState.value.variantShift + 1
        val rewoven = OracleCatalog.weaveFortune(
            selectedCharms = charms,
            cardTheme = current.cardTheme,
            variantShift = nextShift
        ).copy(
            id = current.id,
            dedication = current.dedication,
            showCharms = current.showCharms,
            showDate = current.showDate,
            isFavorite = current.isFavorite,
            feedback = current.feedback,
            createdAt = current.createdAt
        )

        _uiState.update {
            it.copy(
                variantShift = nextShift,
                activeCard = rewoven
            )
        }
        persistActiveUpdate(rewoven)
    }

    fun setCardTheme(theme: CardTheme) {
        val current = _uiState.value.activeCard ?: return
        val updated = current.copy(cardTheme = theme)
        _uiState.update { it.copy(activeCard = updated) }
        persistActiveUpdate(updated)
    }

    fun setDedication(text: String) {
        val current = _uiState.value.activeCard ?: return
        val trimmed = text.take(40)
        val updated = current.copy(dedication = trimmed)
        _uiState.update { it.copy(activeCard = updated) }
        persistActiveUpdate(updated)
    }

    fun toggleShowCharms() {
        val current = _uiState.value.activeCard ?: return
        val updated = current.copy(showCharms = !current.showCharms)
        _uiState.update { it.copy(activeCard = updated) }
        persistActiveUpdate(updated)
    }

    fun toggleShowDate() {
        val current = _uiState.value.activeCard ?: return
        val updated = current.copy(showDate = !current.showDate)
        _uiState.update { it.copy(activeCard = updated) }
        persistActiveUpdate(updated)
    }

    fun toggleActiveFavorite() {
        val current = _uiState.value.activeCard ?: return
        val nextFav = !current.isFavorite
        val updated = current.copy(isFavorite = nextFav)
        _uiState.update { it.copy(activeCard = updated) }
        if (current.id > 0L) {
            viewModelScope.launch { repository.setFavorite(current.id, nextFav) }
        }
    }

    fun toggleArchiveFavorite(card: FortuneCardModel) {
        val nextFav = !card.isFavorite
        if (_uiState.value.activeCard?.id == card.id) {
            _uiState.update { state ->
                state.copy(activeCard = state.activeCard?.copy(isFavorite = nextFav))
            }
        }
        viewModelScope.launch { repository.setFavorite(card.id, nextFav) }
    }

    fun setCardFeedback(card: FortuneCardModel, targetFeedback: Int) {
        val nextFeedback = if (card.feedback == targetFeedback) 0 else targetFeedback
        if (_uiState.value.activeCard?.id == card.id) {
            _uiState.update { state ->
                state.copy(activeCard = state.activeCard?.copy(feedback = nextFeedback))
            }
        }
        viewModelScope.launch { repository.setFeedback(card.id, nextFeedback) }
    }

    fun openArchivedCard(card: FortuneCardModel, onOpen: () -> Unit) {
        _uiState.update {
            it.copy(
                activeCard = card,
                selectedCharms = OracleCatalog.charmsByIds(card.charmIds),
                variantShift = 0,
                ritualCompleted = true,
                newComboBanner = null
            )
        }
        onOpen()
    }

    fun deleteArchivedCard(card: FortuneCardModel) {
        if (_uiState.value.activeCard?.id == card.id) {
            _uiState.update { it.copy(activeCard = null) }
        }
        viewModelScope.launch { repository.delete(card.id) }
    }

    fun toggleFavoritesFilter() {
        _uiState.update { it.copy(showFavoritesOnly = !it.showFavoritesOnly) }
    }

    fun shareActiveCard(context: Context) {
        val snapshot = _uiState.value
        val card = snapshot.activeCard ?: return
        val lang = snapshot.language
        if (snapshot.isSharingCard) return

        val rankLabel = "${snapshot.progress.rank.localizedTitle(lang)} · ${snapshot.progress.unlockedCharmIds.size}/${OracleCatalog.allCharms.size}"

        _uiState.update { it.copy(isSharingCard = true) }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                FortuneCardRenderer.exportToShareUri(context, card, lang, rankLabel)
            }
            _uiState.update { it.copy(isSharingCard = false) }
            result.onSuccess { uri ->
                val shareText = buildString {
                    append(card.localizedProphecy(lang))
                    card.combo?.let {
                        append("\n✦ ")
                        append(it.localizedTitle(lang))
                    }
                    if (card.dedication.isNotBlank()) {
                        append("\n— ")
                        append(card.dedication)
                    }
                    append("\n\n")
                    append(if (lang == AppLanguage.RU) "✦ Оракул · $rankLabel" else "✦ Oracle · $rankLabel")
                }
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_TEXT, shareText)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                val chooserTitle = if (lang == AppLanguage.RU) {
                    "Поделиться открыткой"
                } else {
                    "Share Fortune Card"
                }
                val chooser = Intent.createChooser(intent, chooserTitle).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(chooser)
            }.onFailure {
                val msg = if (lang == AppLanguage.RU) {
                    "Не удалось создать изображение открытки"
                } else {
                    "Could not export card image"
                }
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun pickRandomLockedCharm(unlockedIds: Set<String>, streakDays: Int): OracleCharm? {
        val locked = OracleCatalog.allCharms.filter { it.id !in unlockedIds }
        if (locked.isEmpty()) return null

        val roll = Random.nextInt(100)
        val preferredRarity = when {
            streakDays > 0 && streakDays % 7 == 0 -> {
                if (roll < 45) CharmRarity.LEGENDARY else CharmRarity.EPIC
            }
            streakDays >= 14 -> when {
                roll < 30 -> CharmRarity.LEGENDARY
                roll < 75 -> CharmRarity.EPIC
                else -> CharmRarity.RARE
            }
            streakDays >= 3 -> when {
                roll < 15 -> CharmRarity.LEGENDARY
                roll < 60 -> CharmRarity.EPIC
                else -> CharmRarity.RARE
            }
            else -> when {
                roll < 10 -> CharmRarity.LEGENDARY
                roll < 40 -> CharmRarity.EPIC
                else -> CharmRarity.RARE
            }
        }

        val rarityPool = locked.filter { it.rarity == preferredRarity }
        return if (rarityPool.isNotEmpty()) {
            rarityPool.random()
        } else {
            locked.random()
        }
    }

    private fun computeArchiveStats(cards: List<FortuneCardModel>): ArchiveStats {
        val rated = cards.filter { it.feedback != 0 }
        val cameTrue = rated.filter { it.feedback == 1 }
        val percent = if (rated.isEmpty()) null else ((cameTrue.size * 100f) / rated.size).toInt()

        val freq = mutableMapOf<String, Int>()
        cameTrue.forEach { card ->
            card.charmIds.forEach { cid ->
                freq[cid] = (freq[cid] ?: 0) + 1
            }
        }
        val topCharmId = freq.maxByOrNull { it.value }?.key
        val luckyCharm = topCharmId?.let { OracleCatalog.charmById(it) }

        return ArchiveStats(
            totalCards = cards.size,
            ratedCount = rated.size,
            cameTrueCount = cameTrue.size,
            matchPercent = percent,
            luckyCharm = luckyCharm
        )
    }

    private fun persistActiveUpdate(card: FortuneCardModel) {
        if (card.id > 0L) {
            viewModelScope.launch { repository.update(card) }
        }
    }
}
