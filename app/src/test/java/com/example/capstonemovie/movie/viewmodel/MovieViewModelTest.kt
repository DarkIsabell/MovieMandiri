package com.example.capstonemovie.movie.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.capstonemovie.utils.getOrAwaitValue
import com.example.core.domain.model.MovieDomain
import com.example.core.domain.usecase.MovieUseCase
import com.example.core.domain.utils.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`

@OptIn(ExperimentalCoroutinesApi::class)
@Suppress("UnusedFlow")
class MovieViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var movieUseCase: MovieUseCase

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        movieUseCase = mock(MovieUseCase::class.java)
        `when`(movieUseCase.getMovieGenre()).thenReturn(flowOf(Resource.Success(emptyList())))
        `when`(movieUseCase.getAllMovie()).thenReturn(flowOf(Resource.Success(emptyList())))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createDummyMovie() = MovieDomain(
        adult = "false",
        backdropPath = "/back.jpg",
        genreIds = listOf(1, 2),
        id = 1,
        originalLanguage = "en",
        originalTitle = "Inception",
        overview = "A mind-bending thriller",
        popularity = 9.5,
        posterPath = "/poster.jpg",
        releaseDate = "2010-07-16",
        title = "Inception",
        video = false,
        voteAverage = 8.8,
        voteCount = 1000,
        isFavorite = false
    )

    @Test
    fun `movies LiveData should emit Success when MovieUseCase returns Success`() {
        val dummyDomainList = listOf(createDummyMovie())
        val flowResource = flowOf(Resource.Success(dummyDomainList))

        `when`(movieUseCase.getAllMovie()).thenReturn(flowResource)

        val viewModel = MovieViewModel(movieUseCase)
        val result = viewModel.movies.getOrAwaitValue()

        assertTrue(result is Resource.Success)
        val data = (result as Resource.Success).data
        assertEquals(1, data?.size)
        assertEquals("Inception", data?.first()?.title)
        verify(movieUseCase).getAllMovie()
    }

    @Test
    fun `movies LiveData should emit Error when MovieUseCase returns Error`() {
        val errorMessage = "Network Error"
        val flowResource = flowOf(Resource.Error<List<MovieDomain>>(errorMessage))

        `when`(movieUseCase.getAllMovie()).thenReturn(flowResource)

        val viewModel = MovieViewModel(movieUseCase)
        val result = viewModel.movies.getOrAwaitValue()

        assertTrue(result is Resource.Error)
        assertEquals(errorMessage, (result as Resource.Error).message)
        verify(movieUseCase).getAllMovie()
    }

    @Test
    fun `fetchDiscoverMovie should emit Success with movies for given genreId`() {
        val dummyDomainList = listOf(createDummyMovie())
        val genreId = 28
        val page = 1

        `when`(movieUseCase.getDiscoverMovie(genreId, page)).thenReturn(
            flowOf(
                Resource.Success(
                    dummyDomainList
                )
            )
        )

        val viewModel = MovieViewModel(movieUseCase)
        viewModel.fetchDiscoverMovie(genreId, page)

        val result = viewModel.discoverMovies.getOrAwaitValue()
        assertTrue(result is Resource.Success)
        val data = (result as Resource.Success).data
        assertEquals(1, data?.size)
        assertEquals("Inception", data?.first()?.title)
        verify(movieUseCase).getDiscoverMovie(genreId, page)
    }
}
