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
import com.example.domain.CardTheme
import com.example.domain.CharmCategory
import com.example.domain.FortuneCardModel
import com.example.domain.OracleCatalog
import com.example.domain.OracleCharm
import com.example.ui.card.FortuneCardRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

const val MAX_SELECTED_CHARMS = 5
const val MIN_SELECTED_CHARMS = 2

data class OracleUiState(
    val language: AppLanguage = AppLanguage.RU,
    val tableCharms: List<OracleCharm> = OracleCatalog.dealTable(count = 12),
    val selectedCharms: List<OracleCharm> = emptyList(),
    val selectedCategory: CharmCategory? = null,
    val activeCard: FortuneCardModel? = null,
    val variantShift: Int = 0,
    val showFavoritesOnly: Boolean = false,
    val isSharingCard: Boolean = false,
    val dealVersion: Int = 0
) {
    val visibleCharms: List<OracleCharm>
        get() = if (selectedCategory == null) {
            tableCharms
        } else {
            OracleCatalog.allCharms.filter { it.category == selectedCategory }
        }

    val livePreview: String
        get() = OracleCatalog.buildLivePreview(selectedCharms, language)

    val canCastFortune: Boolean
        get() = selectedCharms.size >= MIN_SELECTED_CHARMS
}

class OracleViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FortuneRepository by lazy {
        val db = OracleDatabase.getInstance(application)
        FortuneRepository(db.fortuneDao())
    }

    private val _uiState = MutableStateFlow(OracleUiState())
    val uiState: StateFlow<OracleUiState> = _uiState.asStateFlow()

    val archive: StateFlow<List<FortuneCardModel>> = repository.archive
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun toggleLanguage() {
        _uiState.update { state ->
            val next = if (state.language == AppLanguage.RU) AppLanguage.EN else AppLanguage.RU
            state.copy(language = next)
        }
    }

    fun selectCategory(category: CharmCategory?) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun toggleCharm(charm: OracleCharm) {
        _uiState.update { state ->
            val current = state.selectedCharms
            if (current.any { it.id == charm.id }) {
                state.copy(
                    selectedCharms = current.filterNot { it.id == charm.id },
                    variantShift = 0
                )
            } else if (current.size < MAX_SELECTED_CHARMS) {
                state.copy(
                    selectedCharms = current + charm,
                    variantShift = 0
                )
            } else {
                state
            }
        }
    }

    fun removeCharmAt(index: Int) {
        _uiState.update { state ->
            if (index !in state.selectedCharms.indices) return@update state
            val updated = state.selectedCharms.toMutableList().apply { removeAt(index) }
            state.copy(selectedCharms = updated, variantShift = 0)
        }
    }

    fun clearSelection() {
        _uiState.update { it.copy(selectedCharms = emptyList(), variantShift = 0) }
    }

    fun shuffleTable() {
        _uiState.update { state ->
            val nextDeal = state.dealVersion + 1
            val fresh = OracleCatalog.dealTable(count = 12, seedOffset = nextDeal * 37)
            state.copy(
                tableCharms = fresh,
                selectedCategory = null,
                dealVersion = nextDeal
            )
        }
    }

    fun surpriseMe() {
        _uiState.update { state ->
            val pool = state.visibleCharms.ifEmpty { OracleCatalog.allCharms }
            val picks = pool.shuffled().take(4)
            state.copy(
                selectedCharms = picks,
                variantShift = 0
            )
        }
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

        _uiState.update { it.copy(activeCard = crafted) }
        onReady()

        viewModelScope.launch {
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
            viewModelScope.launch {
                repository.setFavorite(current.id, nextFav)
            }
        }
    }

    fun toggleArchiveFavorite(card: FortuneCardModel) {
        val nextFav = !card.isFavorite
        if (_uiState.value.activeCard?.id == card.id) {
            _uiState.update { state ->
                state.copy(activeCard = state.activeCard?.copy(isFavorite = nextFav))
            }
        }
        viewModelScope.launch {
            repository.setFavorite(card.id, nextFav)
        }
    }

    fun openArchivedCard(card: FortuneCardModel, onOpen: () -> Unit) {
        _uiState.update {
            it.copy(
                activeCard = card,
                selectedCharms = OracleCatalog.charmsByIds(card.charmIds),
                variantShift = 0
            )
        }
        onOpen()
    }

    fun deleteArchivedCard(card: FortuneCardModel) {
        if (_uiState.value.activeCard?.id == card.id) {
            _uiState.update { it.copy(activeCard = null) }
        }
        viewModelScope.launch {
            repository.delete(card.id)
        }
    }

    fun toggleFavoritesFilter() {
        _uiState.update { it.copy(showFavoritesOnly = !it.showFavoritesOnly) }
    }

    fun shareActiveCard(context: Context) {
        val card = _uiState.value.activeCard ?: return
        val lang = _uiState.value.language
        if (_uiState.value.isSharingCard) return

        _uiState.update { it.copy(isSharingCard = true) }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                FortuneCardRenderer.exportToShareUri(context, card, lang)
            }
            _uiState.update { it.copy(isSharingCard = false) }
            result.onSuccess { uri ->
                val shareText = buildString {
                    append(card.localizedProphecy(lang))
                    if (card.dedication.isNotBlank()) {
                        append("\n— ")
                        append(card.dedication)
                    }
                    append("\n\n")
                    append(if (lang == AppLanguage.RU) "✦ Предсказание Оракула" else "✦ Oracle Fortune Card")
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

    private fun persistActiveUpdate(card: FortuneCardModel) {
        if (card.id > 0L) {
            viewModelScope.launch {
                repository.update(card)
            }
        }
    }
}
