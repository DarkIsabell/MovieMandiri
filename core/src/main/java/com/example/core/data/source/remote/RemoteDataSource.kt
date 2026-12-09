package com.example.core.data.source.remote

import com.example.core.data.source.local.entity.MovieEntity
import com.example.core.data.source.remote.network.ApiResponse
import com.example.core.data.source.remote.network.MovieService
import com.example.core.data.source.remote.response.MovieGenreResponse
import com.example.core.data.source.remote.response.MovieResponse
import com.example.core.data.source.remote.response.MovieReviewResponse
import com.example.core.data.source.remote.response.MovieVideoResponse
import com.example.core.domain.model.MovieTrailerDomain
import com.example.core.utils.DataMapper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

class RemoteDataSource(private val movieService: MovieService) {

    fun getMovieGenre(): Flow<ApiResponse<List<MovieGenreResponse.GenreMovie>>> {
        return flow {
            try {
                val response = movieService.getGenreMovie()
                val dataArray = response.genres
                if (!dataArray.isNullOrEmpty()) {
                    emit(ApiResponse.Success(dataArray))
                } else {
                    emit(ApiResponse.Empty)
                }
            } catch (e: Exception) {
                emit(ApiResponse.Error(e.message.toString()))
            }
        }.flowOn(Dispatchers.IO)
    }

    fun getDiscoverMovie(genreId: Int, page: Int): Flow<ApiResponse<List<MovieResponse.NowMovie>>> {
        return flow {
            try {
                val response = movieService.getDiscoverMovie(genreId, page)
                val dataArray = response.movieList
                if (!dataArray.isNullOrEmpty()) {
                    emit(ApiResponse.Success(dataArray))
                } else {
                    emit(ApiResponse.Empty)
                }
            } catch (e: Exception) {
                emit(ApiResponse.Error(e.message.toString()))
            }
        }.flowOn(Dispatchers.IO)
    }

    fun getNowPlayingMovie(): Flow<ApiResponse<List<MovieResponse.NowMovie>>> {
        return flow {
            try {
                val response = movieService.getNowPlayingMovie()
                val dataArray = response.movieList
                if (!dataArray.isNullOrEmpty()) {
                    emit(ApiResponse.Success(dataArray))
                } else {
                    emit(ApiResponse.Empty)
                }
            } catch (e: Exception) {
                emit(ApiResponse.Error(e.message.toString()))
            }
        }.flowOn(Dispatchers.IO)
    }

    fun getMovieReviews(
        movieId: Int,
        page: Int
    ): Flow<ApiResponse<List<MovieReviewResponse.MovieReviewItem>>> {
        return flow {
            try {
                val response = movieService.getMovieReviews(movieId, page)
                val dataArray = response.results
                if (!dataArray.isNullOrEmpty()) {
                    emit(ApiResponse.Success(dataArray))
                } else {
                    emit(ApiResponse.Empty)
                }
            } catch (e: Exception) {
                emit(ApiResponse.Error(e.message.toString()))
            }
        }.flowOn(Dispatchers.IO)
    }

    fun getSingleTrailer(movieId: Int): Flow<ApiResponse<MovieVideoResponse.MovieVideoItem>> {
        return flow {
            try {
                val response = movieService.getMovieVideos(movieId)
                val dataArray = response.results
                if (!dataArray.isNullOrEmpty()) {
                    val latestTrailer = dataArray.last()
                    emit(ApiResponse.Success(latestTrailer))
                } else {
                    emit(ApiResponse.Empty)
                }
            } catch (e: Exception) {
                emit(ApiResponse.Error(e.message.toString()))
            }
        }.flowOn(Dispatchers.IO)
    }

    fun getMovieTrailers(
        movies: List<MovieEntity>
    ): Flow<ApiResponse<List<MovieTrailerDomain>>> {
        return flow {
            if (movies.isEmpty()) {
                emit(ApiResponse.Empty)
                return@flow
            }

            try {
                val semaphore = Semaphore(permits = 4)
                val trailers = coroutineScope {
                    movies.distinctBy { it.id }.map { movie ->
                        async {
                            semaphore.withPermit {
                                val lastVideo = movieService.getMovieVideos(movie.id)
                                    .results
                                    ?.lastOrNull { !it.key.isNullOrBlank() }

                                lastVideo?.let {
                                    DataMapper.mapTrailerResponsesToDomainAs(
                                        movie.title,
                                        it
                                    )
                                }
                            }
                        }
                    }.awaitAll().filterNotNull()
                }

                if (trailers.isNotEmpty()) {
                    emit(ApiResponse.Success(trailers))
                } else {
                    emit(ApiResponse.Empty)
                }
            } catch (e: Exception) {
                emit(ApiResponse.Error(e.message.toString()))
            }
        }.flowOn(Dispatchers.IO)
    }
}