package com.example.core.data.source.remote.response

import com.google.gson.annotations.SerializedName

data class MovieGenreResponse(
    @SerializedName("genres")
    val genres: List<GenreMovie>? = null
) {
    data class GenreMovie(
        @SerializedName("id")
        val id: Int? = null,
        @SerializedName("name")
        val name: String? = null,
    )
}

