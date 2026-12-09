package com.example.capstonemovie.movie.adapter

import android.view.View
import com.example.capstonemovie.databinding.ItemDiscoverMovieBinding
import com.example.capstonemovie.movie.model.MovieUiModel
import com.example.capstonemovie.utils.view.BaseListAdapter
import com.example.capstonemovie.utils.view.load
import com.example.core.utils.clickWithDebounce
import com.example.core.utils.toShortMonth

class MovieAdapter : BaseListAdapter<MovieUiModel, ItemDiscoverMovieBinding>(
    inflaterFactory = ItemDiscoverMovieBinding::inflate,
    areItemsTheSame = { oldItem, newItem -> oldItem.id == newItem.id }
) {

    private lateinit var onItemClickCallback: OnItemClickCallback

    fun setOnItemClickCallback(onItemClickCallback: OnItemClickCallback) {
        this.onItemClickCallback = onItemClickCallback
    }


    override fun onItemBind(): (MovieUiModel, ItemDiscoverMovieBinding, View, Int) -> Unit =
        { item, binding, itemView, _ ->
            binding.tvRelease.text = item.releaseDate.toShortMonth()
            binding.tvRating.text = item.rating
            binding.tvAdult.text = item.labelAdult
            binding.ivMovie.load(item.posterPath)
            binding.tvTitle.text = item.title

            itemView.clickWithDebounce {
                onItemClickCallback.onItemClicked(item)
            }
        }


    interface OnItemClickCallback {
        fun onItemClicked(data: MovieUiModel)
    }
}