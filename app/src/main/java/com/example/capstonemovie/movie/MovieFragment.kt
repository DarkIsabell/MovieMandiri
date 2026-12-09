package com.example.capstonemovie.movie

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.capstonemovie.databinding.FragmentMovieBinding
import com.example.capstonemovie.detail.DetailMovieActivity
import com.example.capstonemovie.movie.adapter.MovieAdapter
import com.example.capstonemovie.movie.adapter.MovieGenreAdapter
import com.example.capstonemovie.movie.model.MovieUiModel
import com.example.capstonemovie.movie.viewmodel.MovieViewModel
import com.example.core.domain.model.MovieGenreDomain
import com.example.core.domain.utils.Resource
import org.koin.androidx.viewmodel.ext.android.viewModel

class MovieFragment : Fragment() {

    private var _binding: FragmentMovieBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MovieViewModel by viewModel()
    private val movieAdapter by lazy { MovieAdapter() }
    private val genreAdapter by lazy { MovieGenreAdapter() }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentMovieBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupGenreMovie()
        setupDiscoverMovie()
        setupObserver()
    }

    private fun setupObserver() {
        viewModel.genres.observe(viewLifecycleOwner) { genre ->
            if (genre != null) {
                when (genre) {
                    is Resource.Loading -> binding.pbMovie.visibility = View.VISIBLE
                    is Resource.Success -> {
                        binding.pbMovie.visibility = View.GONE
                        val data = genre.data ?: emptyList()
                        if (data.isNotEmpty()) {
                            genreAdapter.submitList(data)
                            val firstSelectedGenre =
                                data.firstOrNull { it.isSelected } ?: data.firstOrNull()
                            firstSelectedGenre?.let {
                                viewModel.fetchDiscoverMovie(it.id, page = 1)
                            }
                        }
                    }

                    is Resource.Error -> {
                        binding.pbMovie.visibility = View.GONE
                        binding.viewError.root.visibility = View.VISIBLE
                    }
                }

            }
        }

        viewModel.discoverMovies.observe(viewLifecycleOwner) { movies ->
            if (movies != null) {
                when (movies) {
                    is Resource.Loading -> {
                        if (movieAdapter.itemCount == 0) {
                            binding.pbMovie.visibility = View.VISIBLE
                        }
                    }

                    is Resource.Success -> {
                        binding.pbMovie.visibility = View.GONE
                        binding.viewError.root.visibility = View.GONE
                        val data = movies.data ?: emptyList()
                        movieAdapter.submitList(data)
                    }

                    is Resource.Error -> {
                        binding.pbMovie.visibility = View.GONE
                        if (movieAdapter.itemCount == 0) {
                            binding.viewError.root.visibility = View.VISIBLE
                        }
                    }
                }
            }
        }
    }

    private fun setupGenreMovie() {
        binding.rvCategoryMovie.apply {
            layoutManager = LinearLayoutManager(
                activity, LinearLayoutManager.HORIZONTAL, false
            )
            adapter = genreAdapter
        }

        genreAdapter.setOnItemClickCallback(object : MovieGenreAdapter.OnItemClickCallback {
            override fun onItemClicked(data: MovieGenreDomain) {
                viewModel.fetchDiscoverMovie(data.id, page = 1)
            }
        })
    }

    private fun setupDiscoverMovie() {
        val gridLayoutManager = GridLayoutManager(activity, 2)
        binding.rvDiscoverMovie.apply {
            layoutManager = gridLayoutManager
            adapter = movieAdapter

            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)
                    if (dy > 0) {
                        val visibleItemCount = gridLayoutManager.childCount
                        val totalItemCount = gridLayoutManager.itemCount
                        val firstVisibleItemPosition =
                            gridLayoutManager.findFirstVisibleItemPosition()

                        if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount - 2 && firstVisibleItemPosition >= 0) {
                            viewModel.fetchNextPage()
                        }
                    }
                }
            })
        }

        movieAdapter.setOnItemClickCallback(object : MovieAdapter.OnItemClickCallback {
            override fun onItemClicked(data: MovieUiModel) {
                navigateToDetail(data)
            }
        })
    }

    private fun navigateToDetail(movie: MovieUiModel) {
        val intent = Intent(requireContext(), DetailMovieActivity::class.java)
        intent.putExtra(EXTRA_MOVIE, movie)
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val EXTRA_MOVIE = "extra_movie_data"
    }
}
