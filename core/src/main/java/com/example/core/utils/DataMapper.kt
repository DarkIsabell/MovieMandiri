package com.example.core.utils

import com.example.core.data.source.local.entity.MovieEntity
import com.example.core.data.source.remote.response.MovieGenreResponse
import com.example.core.data.source.remote.response.MovieResponse
import com.example.core.data.source.remote.response.MovieReviewResponse
import com.example.core.data.source.remote.response.MovieVideoResponse
import com.example.core.domain.model.MovieDomain
import com.example.core.domain.model.MovieGenreDomain
import com.example.core.domain.model.MovieReviewDomain
import com.example.core.domain.model.MovieTrailerDomain

object DataMapper {
    fun mapGenreResponseToDomain(input: List<MovieGenreResponse.GenreMovie>): List<MovieGenreDomain> {
        return input.mapIndexed { index, genreMovie ->
            MovieGenreDomain(
                id = genreMovie.id.orZero(),
                name = genreMovie.name.orEmpty(),
                isSelected = index == 0
            )
        }
    }

    fun mapResponsesToDomain(input: List<MovieResponse.NowMovie>): List<MovieDomain> {
        return input.map {
            MovieDomain(
                id = it.id.orZero(),
                title = it.title.orEmpty(),
                overview = it.overview.orEmpty(),
                releaseDate = DateHelper.getFormattedDate(it.releaseDate.orEmpty()),
                voteAverage = NumberHelper.roundOneDecimal(it.voteAverage.orZero()),
                adult = ImageUrl.isAdult(it.adult.orFalse()),
                posterPath = ImageUrl.poster(it.posterPath),
                backdropPath = ImageUrl.poster(it.backdropPath),
                isFavorite = false,
                genreIds = it.genreIds ?: emptyList(),
                originalLanguage = it.originalLanguage.orEmpty(),
                originalTitle = it.originalTitle.orEmpty(),
                popularity = it.popularity.orZero(),
                video = it.video.orFalse(),
                voteCount = it.voteCount.orZero()
            )
        }
    }

    fun mapReviewResponseToDomain(input: List<MovieReviewResponse.MovieReviewItem>): List<MovieReviewDomain> {
        return input.map { review ->
            MovieReviewDomain(
                id = review.id.orEmpty(),
                avatar = ImageUrl.toAvatarUrl(review.authorDetails?.avatarPath.orEmpty()),
                name = review.author.orEmpty(),
                time = DateHelper.getReviewTime(review.createdAt.orEmpty()),
                rating = review.authorDetails?.rating.orZero(),
                review = review.content.orEmpty(),
            )
        }
    }

    fun mapSingleTrailerToDomain(input: MovieVideoResponse.MovieVideoItem) =
        MovieTrailerDomain(
            title = input.name.orEmpty(),
            videoPath = YoutubeHelper.getVideoUrl(input.key),
            thumbnailPath = YoutubeHelper.getThumbnailUrl(input.key)
        )

    fun mapEntitiesToDomain(input: List<MovieEntity>): List<MovieDomain> = input.map {
        MovieDomain(
            id = it.id,
            title = it.title,
            overview = it.overview,
            releaseDate = it.releaseDate,
            voteAverage = it.rating,
            adult = it.adult,
            posterPath = it.poster,
            backdropPath = it.backdrop,
            isFavorite = it.isFavorite,
            genreIds = emptyList(),
            originalLanguage = "",
            originalTitle = "",
            popularity = 0.0,
            video = false,
            voteCount = 0
        )
    }

    fun mapDomainToEntity(input: MovieDomain) = MovieEntity(
        id = input.id,
        title = input.title,
        overview = input.overview,
        releaseDate = input.releaseDate,
        rating = input.voteAverage,
        adult = input.adult,
        poster = input.posterPath,
        backdrop = input.backdropPath,
        isFavorite = input.isFavorite
    )

    fun mapTrailerResponsesToDomainAs(
        title: String,
        item: MovieVideoResponse.MovieVideoItem
    ): MovieTrailerDomain {
        return MovieTrailerDomain(
            title = title,
            videoPath = YoutubeHelper.getVideoUrl(item.key),
            thumbnailPath = YoutubeHelper.getThumbnailUrl(item.key)
        )
    }
}
