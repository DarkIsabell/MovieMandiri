package com.example.capstonemovie.detail

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.IntentCompat
import androidx.core.net.toUri
import androidx.core.view.isVisible
import androidx.core.widget.NestedScrollView
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.capstonemovie.R
import com.example.capstonemovie.databinding.ActivityDetailMovieBinding
import com.example.capstonemovie.movie.MovieFragment.Companion.EXTRA_MOVIE
import com.example.capstonemovie.movie.adapter.MovieReviewAdapter
import com.example.capstonemovie.movie.model.MovieUiModel
import com.example.capstonemovie.utils.view.load
import com.example.core.domain.utils.Resource
import com.example.core.utils.clickWithDebounce
import org.koin.androidx.viewmodel.ext.android.viewModel

class DetailMovieActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailMovieBinding
    private val viewModel: DetailMovieViewModel by viewModel()
    private val movieReviewsAdapter by lazy { MovieReviewAdapter() }
    private val movie: MovieUiModel by lazy {
        IntentCompat.getParcelableExtra(intent, EXTRA_MOVIE, MovieUiModel::class.java)
            ?: MovieUiModel()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetailMovieBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupDetailView()
        setupReviewAdapter()
        setupObserver()
        initFetchData()
        setupListener()
    }

    private fun initFetchData() {
        viewModel.getSingleTrailer(movie.id)
        viewModel.getReviewMovie(movie.id)
    }

    private fun setupObserver() {
        viewModel.reviews.observe(this) { resource ->
            if (resource != null) {
                when (resource) {
                    is Resource.Loading -> {
                        if (movieReviewsAdapter.itemCount == 0) {
                            binding.pbLoading.visibility = View.VISIBLE
                        }
                    }

                    is Resource.Success -> {
                        binding.pbLoading.visibility = View.GONE
                        val data = resource.data ?: emptyList()
                        movieReviewsAdapter.submitList(data)
                        binding.tvTextReview.visibility =
                            if (data.isNotEmpty()) View.VISIBLE else View.GONE
                        binding.vSeparator2.visibility =
                            if (data.isNotEmpty()) View.VISIBLE else View.GONE
                    }

                    is Resource.Error -> {
                        binding.pbLoading.visibility = View.GONE
                    }
                }
            }
        }

        viewModel.trailer.observe(this) { resource ->
            if (resource != null) {
                when (resource) {
                    is Resource.Success -> {
                        val link = resource.data?.videoPath.orEmpty()
                        binding.ivPlay.apply {
                            visibility = View.VISIBLE
                            setOnClickListener { navigateVideo(link) }
                        }

                    }

                    else -> binding.ivPlay.isVisible = false
                }
            }
        }
    }

    private fun navigateVideo(link: String) {
        if (link.isNotBlank()) {
            startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    link.toUri()
                )
            )
        }
    }

    private fun setupListener() = with(binding) {
        var statusFavorite = movie.isFavorite
        setStatusFavorite(statusFavorite)
        fabMovie.clickWithDebounce {
            statusFavorite = !statusFavorite
            viewModel.setFavoriteMovie(movie, statusFavorite)
            setStatusFavorite(statusFavorite)
        }

        ivBack.clickWithDebounce {
            onBackPressedDispatcher.onBackPressed()
        }

        ivPlay.clickWithDebounce {

        }
    }

    private fun setupDetailView() = with(binding) {
        tvTitle.text = movie.title
        tvOverview.text = movie.overview
        tvDate.text = movie.releaseDate
        tvRating.text = movie.rating
        ivPoster.load(movie.posterPath)
        ivTrailer.load(movie.backdropPath)
    }

    private fun setStatusFavorite(statusFavorite: Boolean) {
        if (statusFavorite) {
            binding.fabMovie.setImageDrawable(
                ContextCompat.getDrawable(
                    this@DetailMovieActivity,
                    R.drawable.ic_favorite_white
                )
            )
        } else {
            binding.fabMovie.setImageDrawable(
                ContextCompat.getDrawable(
                    this@DetailMovieActivity,
                    R.drawable.ic_not_favorite_white
                )
            )
        }
    }

    private fun setupReviewAdapter() {
        binding.rvReview.apply {
            isNestedScrollingEnabled = false
            layoutManager = LinearLayoutManager(
                this@DetailMovieActivity,
                LinearLayoutManager.VERTICAL,
                false
            )
            adapter = movieReviewsAdapter
        }

        binding.nsvContent.setOnScrollChangeListener { v, _, scrollY, _, _ ->
            val child = (v as NestedScrollView).getChildAt(0)
            val diff = child.bottom - (v.height + scrollY)
            if (diff <= 200) {
                viewModel.loadNextReview(movie.id)
            }
        }
    }
}
