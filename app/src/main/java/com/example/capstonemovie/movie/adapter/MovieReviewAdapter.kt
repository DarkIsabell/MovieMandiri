package com.example.capstonemovie.movie.adapter

import android.view.View
import com.example.capstonemovie.R
import com.example.capstonemovie.databinding.ItemMovieReviewBinding
import com.example.capstonemovie.utils.view.BaseListAdapter
import com.example.capstonemovie.utils.view.load
import com.example.core.domain.model.MovieReviewDomain

class MovieReviewAdapter : BaseListAdapter<MovieReviewDomain, ItemMovieReviewBinding>(
    inflaterFactory = ItemMovieReviewBinding::inflate,
    areItemsTheSame = { oldItem, newItem -> oldItem.id == newItem.id }
) {

    override fun onItemBind(): (MovieReviewDomain, ItemMovieReviewBinding, View, Int) -> Unit =
        { item, binding, _, _ ->
            binding.tvName.text = item.name
            binding.tvRating.text = item.rating.toString()
            binding.tvTime.text = item.time
            binding.tvReview.text = item.review
            binding.ivAvatar.load(item.avatar, R.drawable.ic_launcher_foreground)

        }
}