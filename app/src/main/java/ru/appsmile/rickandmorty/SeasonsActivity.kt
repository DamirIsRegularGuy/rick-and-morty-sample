package ru.appsmile.rickandmorty.ui.seasons

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch
import ru.appsmile.rickandmorty.R
import ru.appsmile.rickandmorty.databinding.ActivitySeasonsBinding
import ru.appsmile.rickandmorty.databinding.ItemSeasonChipBinding
import ru.appsmile.rickandmorty.ui.episodes.EpisodesAdapter
import ru.appsmile.rickandmorty.ui.episodes.buildEpisodeRows

class SeasonsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySeasonsBinding
    private val viewModel: SeasonsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySeasonsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.seasons_title)

        val adapter = EpisodesAdapter { episode ->
            startActivity(EpisodeCharactersActivity.newIntent(this, episode))
        }
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
        binding.textViewError.setOnClickListener { viewModel.load() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    showSeasons(state.seasons, state.selectedSeason)

                    val episodes = state.episodes.filter {
                        seasonOf(it) == state.selectedSeason
                    }
                    adapter.submitList(buildEpisodeRows(episodes))

                    binding.progressBar.isVisible = state.isLoading
                    binding.textViewError.isVisible = state.errorMessage != null
                    binding.textViewError.text = state.errorMessage
                }
            }
        }
    }

    private fun showSeasons(seasons: List<Int>, selected: Int?) {
        val group = binding.chipGroupSeasons

        if (group.childCount != seasons.size) {
            group.removeAllViews()
            seasons.forEach { season ->
                val chip: Chip = ItemSeasonChipBinding.inflate(layoutInflater, group, false).root
                chip.id = season
                chip.text = getString(R.string.season_format, season)
                chip.setOnClickListener {
                    viewModel.selectSeason(season)
                    binding.recyclerView.scrollToPosition(0)
                }
                group.addView(chip)
            }
        }

        selected?.let { group.check(it) }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
