package com.example.capstonemovie.detail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.capstonemovie.movie.mapper.toDomain
import com.example.capstonemovie.movie.model.MovieUiModel
import com.example.core.domain.model.MovieReviewDomain
import com.example.core.domain.model.MovieTrailerDomain
import com.example.core.domain.usecase.MovieUseCase
import com.example.core.domain.utils.Resource
import kotlinx.coroutines.launch

class DetailMovieViewModel(private val movieUseCase: MovieUseCase) : ViewModel() {

    val reviews: LiveData<Resource<List<MovieReviewDomain>>>
        field = MutableLiveData<Resource<List<MovieReviewDomain>>>()

    val trailer: LiveData<Resource<MovieTrailerDomain>>
        field = MutableLiveData<Resource<MovieTrailerDomain>>()

    private val accumulatedReviews = mutableListOf<MovieReviewDomain>()
    private var currentMovieId: Int = 0
    private var currentPage: Int = 1
    private var isLastPage: Boolean = false
    private var isLoading: Boolean = false

    fun setFavoriteMovie(newMovie: MovieUiModel, newStatus: Boolean) {
        movieUseCase.setFavoriteMovie(newMovie.toDomain(), newStatus)
    }

    fun getSingleTrailer(movieId: Int) {
        viewModelScope.launch {
            movieUseCase.getSingleTrailer(movieId).collect { resource ->
                trailer.value = resource
            }
        }
    }

    fun getReviewMovie(movieId: Int, isNextPage: Boolean = false) {
        if (isLoading) return
        if (isNextPage && isLastPage) return

        if (!isNextPage) {
            currentPage = 1
            isLastPage = false
            accumulatedReviews.clear()
        }

        currentMovieId = movieId
        isLoading = true

        if (!isNextPage) {
            reviews.value = Resource.Loading()
        }

        viewModelScope.launch {
            val pageToFetch = if (isNextPage) currentPage + 1 else 1
            movieUseCase.getMovieReview(movieId, pageToFetch).collect { resource ->
                when (resource) {
                    is Resource.Success -> {
                        isLoading = false
                        val newReviews = resource.data ?: emptyList()
                        if (newReviews.isEmpty()) {
                            isLastPage = true
                        } else {
                            accumulatedReviews.addAll(newReviews)
                            if (isNextPage) {
                                currentPage++
                            }
                        }
                        reviews.value = Resource.Success(accumulatedReviews.toList())
                    }

                    is Resource.Error -> {
                        isLoading = false
                        reviews.value = Resource.Error(resource.message.orEmpty())
                    }

                    is Resource.Loading -> {
                        if (!isNextPage) {
                            reviews.value = Resource.Loading()
                        }
                    }
                }
            }
        }
    }

    fun loadNextReview(movieId: Int) {
        if (!isLoading && !isLastPage && movieId != 0) {
            getReviewMovie(movieId, isNextPage = true)
        }
    }
}
