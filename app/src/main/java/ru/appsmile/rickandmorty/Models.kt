package ru.appsmile.rickandmorty.model

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class CharacterResponse(
    @SerializedName("info")
    val info: Info,

    @SerializedName("results")
    val results: List<ResultItem>
)

data class Info(
    @SerializedName("count")
    val count: Int,

    @SerializedName("pages")
    val pages: Int,

    @SerializedName("next")
    val next: String?,

    @SerializedName("prev")
    val prev: String?
)

data class ResultItem(
    @SerializedName("id")
    val id: Int,

    @SerializedName("name")
    val name: String,

    @SerializedName("status")
    val status: String,

    @SerializedName("species")
    val species: String,

    @SerializedName("type")
    val type: String,

    @SerializedName("gender")
    val gender: String,

    @SerializedName("image")
    val image: String,

    @SerializedName("origin")
    val origin: LocationItem,

    @SerializedName("location")
    val location: LocationItem,

    @SerializedName("episode")
    val episode: List<String>,

    @SerializedName("created")
    val created: String
) : Serializable

data class LocationItem(
    @SerializedName("name")
    val name: String,

    @SerializedName("url")
    val url: String
) : Serializable

data class EpisodeResponse(
    @SerializedName("info")
    val info: DataInfo,

    @SerializedName("results")
    val results: List<EpisodeItem>
)

data class DataInfo(
    @SerializedName("count")
    val count: Int
)

data class EpisodeItem(
    @SerializedName("id")
    val id: Int,

    @SerializedName("name")
    val name: String,

    @SerializedName("air_date")
    val airDate: String,

    @SerializedName("episode")
    val episodeCode: String,

    @SerializedName("characters")
    val characters: List<String>,

    @SerializedName("created")
    val created: String
) : Serializable
