package com.example.core.data.source

import com.example.core.data.source.local.LocalDataSource
import com.example.core.data.source.remote.RemoteDataSource
import com.example.core.data.source.remote.network.ApiResponse
import com.example.core.domain.model.MovieDomain
import com.example.core.domain.model.MovieGenreDomain
import com.example.core.domain.model.MovieReviewDomain
import com.example.core.domain.model.MovieTrailerDomain
import com.example.core.domain.repository.MovieRepository
import com.example.core.domain.utils.Resource
import com.example.core.utils.AppExecutors
import com.example.core.utils.DataMapper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

class MovieRepositoryImp(
    private val remoteDataSource: RemoteDataSource,
    private val localDataSource: LocalDataSource,
    private val appExecutors: AppExecutors
) : MovieRepository {

    override fun getMovieGenre(): Flow<Resource<List<MovieGenreDomain>>> {
        return remoteDataSource.getMovieGenre().map { response ->
            when (response) {
                is ApiResponse.Success -> {
                    Resource.Success(DataMapper.mapGenreResponseToDomain(response.data))
                }

                is ApiResponse.Empty -> Resource.Success(emptyList())
                is ApiResponse.Error -> Resource.Error(response.errorMessage)
            }
        }.onStart { emit(Resource.Loading()) }
    }

    override fun getDiscoverMovie(genreId: Int, page: Int): Flow<Resource<List<MovieDomain>>> {
        return remoteDataSource.getDiscoverMovie(genreId, page).map { apiResponse ->
            when (apiResponse) {
                is ApiResponse.Success -> {
                    Resource.Success(DataMapper.mapResponsesToDomain(apiResponse.data))
                }

                is ApiResponse.Empty -> Resource.Success(emptyList())

                is ApiResponse.Error -> Resource.Error(apiResponse.errorMessage)

            }
        }.onStart {
            emit(Resource.Loading())
        }
    }

    override fun getMovieReview(
        movieId: Int,
        page: Int
    ): Flow<Resource<List<MovieReviewDomain>>> {
        return remoteDataSource.getMovieReviews(movieId, page).map { response ->
            when (response) {
                is ApiResponse.Success -> {
                    Resource.Success(DataMapper.mapReviewResponseToDomain(response.data))
                }

                is ApiResponse.Empty -> Resource.Success(emptyList())

                is ApiResponse.Error -> Resource.Error(response.errorMessage)

            }
        }.onStart {
            emit(Resource.Loading())
        }
    }

    override fun getSingleTrailer(movieId: Int): Flow<Resource<MovieTrailerDomain>> {
        return remoteDataSource.getSingleTrailer(movieId).map { response ->
            when (response) {
                is ApiResponse.Success -> {
                    Resource.Success(DataMapper.mapSingleTrailerToDomain(response.data))
                }

                is ApiResponse.Empty -> Resource.Success(MovieTrailerDomain())

                is ApiResponse.Error -> Resource.Error(response.errorMessage)

            }
        }.onStart {
            emit(Resource.Loading())
        }
    }

    override fun getAllMovie(): Flow<Resource<List<MovieDomain>>> {
        return remoteDataSource.getNowPlayingMovie().map { apiResponse ->
            when (apiResponse) {
                is ApiResponse.Success -> {
                    Resource.Success(DataMapper.mapResponsesToDomain(apiResponse.data))
                }

                is ApiResponse.Empty -> Resource.Success(emptyList())

                is ApiResponse.Error -> Resource.Error(apiResponse.errorMessage)

            }
        }.onStart {
            emit(Resource.Loading())
        }
    }


    override fun getFavoriteMovie(): Flow<List<MovieDomain>> {
        return localDataSource.getFavoriteMovie().map {
            DataMapper.mapEntitiesToDomain(it)
        }
    }

    override fun setFavoriteMovie(movie: MovieDomain, state: Boolean) {
        val movieEntity = DataMapper.mapDomainToEntity(movie)
        appExecutors.diskIO().execute { localDataSource.setFavoriteMovie(movieEntity, state) }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun getTrailerMovies(): Flow<Resource<List<MovieTrailerDomain>>> {
        return localDataSource.getFavoriteMovie()
            .flatMapLatest { movies ->
                if (movies.isEmpty()) {
                    flowOf(Resource.Success(emptyList()))
                } else {
                    remoteDataSource.getMovieTrailers(movies).map { response ->
                        when (response) {
                            is ApiResponse.Success -> Resource.Success(response.data)
                            is ApiResponse.Empty -> Resource.Success(emptyList())
                            is ApiResponse.Error -> Resource.Error(response.errorMessage)
                        }
                    }
                }
            }.onStart {
                emit(Resource.Loading())
            }
    }

}
