package com.example.capstonemovie.movie.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.capstonemovie.movie.mapper.toUiModelList
import com.example.capstonemovie.movie.model.MovieUiModel
import com.example.core.domain.usecase.MovieUseCase
import com.example.core.domain.utils.Resource
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class MovieViewModel(private val movieUseCase: MovieUseCase) : ViewModel() {

    val discoverMovies: LiveData<Resource<List<MovieUiModel>>>
        field = MutableLiveData<Resource<List<MovieUiModel>>>()

    private val accumulatedList = mutableListOf<MovieUiModel>()
    private var currentGenreId: Int = 0
    private var currentPage: Int = 1
    private var isLastPage: Boolean = false
    private var isLoading: Boolean = false

    val genres = movieUseCase.getMovieGenre().asLiveData()

    val movies = movieUseCase.getAllMovie().map { resource ->
        when (resource) {
            is Resource.Success -> Resource.Success(
                resource.data?.toUiModelList() ?: emptyList()
            )

            is Resource.Loading -> Resource.Loading()
            is Resource.Error -> Resource.Error(resource.message.orEmpty())
        }
    }.asLiveData()

    fun fetchDiscoverMovie(genreId: Int, page: Int = 1, isNextPage: Boolean = false) {
        if (isLoading) return
        if (isNextPage && isLastPage) return

        if (!isNextPage) {
            currentPage = 1
            isLastPage = false
            accumulatedList.clear()
        }

        currentGenreId = genreId
        isLoading = true

        if (!isNextPage) {
            discoverMovies.value = Resource.Loading()
        }

        viewModelScope.launch {
            movieUseCase.getDiscoverMovie(genreId, page).collect { resource ->
                when (resource) {
                    is Resource.Success -> {
                        isLoading = false
                        val newUiModels = resource.data?.toUiModelList() ?: emptyList()
                        if (newUiModels.isEmpty()) {
                            isLastPage = true
                        } else {
                            accumulatedList.addAll(newUiModels)
                            currentPage = page
                        }
                        discoverMovies.value = Resource.Success(accumulatedList.toList())
                    }

                    is Resource.Error -> {
                        isLoading = false
                        discoverMovies.value = Resource.Error(resource.message.orEmpty())
                    }

                    is Resource.Loading -> {
                        if (!isNextPage) {
                            discoverMovies.value = Resource.Loading()
                        }
                    }
                }
            }
        }
    }

    fun fetchNextPage() {
        if (!isLoading && !isLastPage && currentGenreId != 0) {
            fetchDiscoverMovie(currentGenreId, currentPage + 1, isNextPage = true)
        }
    }
}
