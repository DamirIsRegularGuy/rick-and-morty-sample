package ru.appsmile.rickandmorty.ui.seasons

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.appsmile.rickandmorty.model.EpisodeItem
import ru.appsmile.rickandmorty.network.CharacterRepository

data class SeasonsUiState(
    val episodes: List<EpisodeItem> = emptyList(),
    val seasons: List<Int> = emptyList(),
    val selectedSeason: Int? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

/** "S03E07" -> 3 */
fun seasonOf(episode: EpisodeItem): Int =
    episode.episodeCode.substringAfter('S').substringBefore('E').toIntOrNull() ?: 0

class SeasonsViewModel : ViewModel() {

    private val repository = CharacterRepository()

    private val _uiState = MutableStateFlow(SeasonsUiState())
    val uiState: StateFlow<SeasonsUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val episodes = repository.getSortedEpisodes()
                val seasons = episodes.map(::seasonOf).distinct()
                _uiState.value = SeasonsUiState(episodes, seasons, seasons.firstOrNull())
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Не удалось загрузить. Нажмите, чтобы повторить")
                }
            }
        }
    }

    fun selectSeason(season: Int) {
        _uiState.update { it.copy(selectedSeason = season) }
    }
}
