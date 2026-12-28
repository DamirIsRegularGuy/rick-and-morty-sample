package ru.appsmile.rickandmorty.ui.seasons

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import ru.appsmile.rickandmorty.adapter.CharacterListItem
import ru.appsmile.rickandmorty.adapter.RickAndMortyAdapter
import ru.appsmile.rickandmorty.data.FavoritesRepository
import ru.appsmile.rickandmorty.databinding.ActivityEpisodesBinding
import ru.appsmile.rickandmorty.model.EpisodeItem
import ru.appsmile.rickandmorty.network.CharacterRepository
import ru.appsmile.rickandmorty.ui.detail.DetailActivity

class EpisodeCharactersActivity : AppCompatActivity() {

    private val repository = CharacterRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Разметка та же, что у списка эпизодов: тулбар, список, загрузка, ошибка.
        val binding = ActivityEpisodesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val episode = intent.getSerializableExtra(EXTRA_EPISODE) as? EpisodeItem
        if (episode == null) {
            finish()
            return
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = episode.name
        supportActionBar?.subtitle = episode.episodeCode
        binding.toolbar.setSubtitleTextColor(getColor(ru.appsmile.rickandmorty.R.color.subtitle))

        val adapter = RickAndMortyAdapter(
            onItemClick = { startActivity(DetailActivity.newIntent(this, it)) },
            onFavoriteClick = { FavoritesRepository.toggleFavorite(it) }
        )
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                binding.progressBar.isVisible = adapter.itemCount == 0
                binding.textViewError.isVisible = false

                flow { emit(runCatching { repository.getEpisodeCharacters(episode) }) }
                    .combine(FavoritesRepository.favorites) { result, favorites ->
                        result to favorites.map { it.id }.toSet()
                    }
                    .collect { (result, favoriteIds) ->
                        val characters = result.getOrNull().orEmpty()
                        adapter.submitList(
                            characters.map { CharacterListItem(it, it.id in favoriteIds) }
                        )
                        binding.progressBar.isVisible = false
                        binding.textViewError.isVisible = characters.isEmpty()
                        binding.textViewError.text =
                            if (result.isFailure) "Не удалось загрузить персонажей"
                            else "Персонажи не найдены"
                    }
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    companion object {
        private const val EXTRA_EPISODE = "extra_episode"

        fun newIntent(context: Context, episode: EpisodeItem): Intent =
            Intent(context, EpisodeCharactersActivity::class.java)
                .putExtra(EXTRA_EPISODE, episode)
    }
}
