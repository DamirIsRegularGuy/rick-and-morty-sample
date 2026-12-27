package ru.appsmile.rickandmorty.network

import retrofit2.http.GET
import ru.appsmile.rickandmorty.model.CharacterResponse
import ru.appsmile.rickandmorty.model.EpisodeResponse

interface RickAndMortyApiService {

    @GET("data/characters.json")
    suspend fun getCharacters(): CharacterResponse

    @GET("data/episodes.json")
    suspend fun getEpisodes(): EpisodeResponse
}
