package com.example.core.domain.repository

import com.example.core.domain.model.MovieDomain
import com.example.core.domain.model.MovieGenreDomain
import com.example.core.domain.model.MovieReviewDomain
import com.example.core.domain.model.MovieTrailerDomain
import com.example.core.domain.utils.Resource
import kotlinx.coroutines.flow.Flow

interface MovieRepository {
    fun getMovieGenre(): Flow<Resource<List<MovieGenreDomain>>>
    fun getDiscoverMovie(genreId: Int, page: Int): Flow<Resource<List<MovieDomain>>>
    fun getMovieReview(movieId: Int, page: Int): Flow<Resource<List<MovieReviewDomain>>>
    fun getSingleTrailer(movieId: Int): Flow<Resource<MovieTrailerDomain>>
    fun getAllMovie(): Flow<Resource<List<MovieDomain>>>
    fun getFavoriteMovie(): Flow<List<MovieDomain>>
    fun setFavoriteMovie(movie: MovieDomain, state: Boolean)
    fun getTrailerMovies(): Flow<Resource<List<MovieTrailerDomain>>>
}