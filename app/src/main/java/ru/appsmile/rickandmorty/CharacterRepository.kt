package ru.appsmile.rickandmorty.network

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ru.appsmile.rickandmorty.model.CharacterResponse
import ru.appsmile.rickandmorty.model.EpisodeItem
import ru.appsmile.rickandmorty.model.Info
import ru.appsmile.rickandmorty.model.ResultItem

class CharacterRepository(
    private val api: RickAndMortyApiService = RetrofitApi.service
) {

    // Кэш общий для всех экранов, чтобы не скачивать JSON заново на каждом.
    companion object {
        private const val PAGE_SIZE = 20

        private val charactersMutex = Mutex()
        private val episodesMutex = Mutex()

        private var charactersCache: List<ResultItem>? = null
        private var episodesCache: List<EpisodeItem>? = null
    }

    /**
     * Загружает всех персонажей.
     * Повторно скачивать JSON при поиске или смене страницы не нужно.
     */
    private suspend fun getAllCharacters(): List<ResultItem> {
        return charactersMutex.withLock {
            charactersCache ?: api.getCharacters().results.also {
                charactersCache = it
            }
        }
    }

    /**
     * Загружает все эпизоды и сохраняет их в памяти.
     */
    private suspend fun getAllEpisodes(): List<EpisodeItem> {
        return episodesMutex.withLock {
            episodesCache ?: api.getEpisodes().results.also {
                episodesCache = it
            }
        }
    }

    /**
     * Поиск, фильтрация и пагинация выполняются локально.
     */
    suspend fun getCharacters(
        page: Int,
        query: String? = null,
        status: String? = null
    ): CharacterResponse {

        val allCharacters = getAllCharacters()

        val filteredCharacters = allCharacters.filter { character ->

            val matchesName = query
                ?.trim()
                ?.takeIf { it.isNotBlank() }
                ?.let { character.name.contains(it, ignoreCase = true) }
                ?: true

            val matchesStatus = status
                ?.trim()
                ?.takeIf { it.isNotBlank() }
                ?.let { character.status.equals(it, ignoreCase = true) }
                ?: true

            matchesName && matchesStatus
        }

        val totalCount = filteredCharacters.size

        val totalPages = if (totalCount == 0) {
            0
        } else {
            (totalCount + PAGE_SIZE - 1) / PAGE_SIZE
        }

        val currentPage = page.coerceAtLeast(1)

        val startIndex = (currentPage - 1) * PAGE_SIZE
        val endIndex = minOf(
            startIndex + PAGE_SIZE,
            totalCount
        )

        val pageResults = if (startIndex < totalCount) {
            filteredCharacters.subList(startIndex, endIndex)
        } else {
            emptyList()
        }

        return CharacterResponse(
            info = Info(
                count = totalCount,
                pages = totalPages,
                next = if (currentPage < totalPages) {
                    "page=${currentPage + 1}"
                } else {
                    null
                },
                prev = if (currentPage > 1 && currentPage <= totalPages) {
                    "page=${currentPage - 1}"
                } else {
                    null
                }
            ),
            results = pageResults
        )
    }

    /**
     * Все эпизоды по порядку сезонов и серий.
     */
    suspend fun getSortedEpisodes(): List<EpisodeItem> =
        getAllEpisodes().sortedBy { it.episodeCode }

    /**
     * Все персонажи из выбранной серии.
     */
    suspend fun getEpisodeCharacters(episode: EpisodeItem): List<ResultItem> {
        val ids = episode.characters
            .mapNotNull { it.trimEnd('/').substringAfterLast("/").toIntOrNull() }
            .toSet()

        return getAllCharacters().filter { it.id in ids }
    }

    /**
     * Получает эпизоды по URL из поля ResultItem.episode.
     */
    suspend fun getEpisodes(
        episodeUrls: List<String>
    ): List<EpisodeItem> {

        val ids = episodeUrls
            .mapNotNull {
                it.trimEnd('/')
                    .substringAfterLast("/")
                    .toIntOrNull()
            }
            .toSet()

        if (ids.isEmpty()) return emptyList()

        return getAllEpisodes().filter { episode ->
            episode.id in ids
        }
    }
}
