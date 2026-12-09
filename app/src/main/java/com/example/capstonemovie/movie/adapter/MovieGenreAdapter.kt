package com.example.capstonemovie.movie.adapter

import android.view.View
import androidx.core.content.ContextCompat
import com.example.capstonemovie.R
import com.example.capstonemovie.databinding.ItemGenreMovieBinding
import com.example.capstonemovie.utils.view.BaseListAdapter
import com.example.core.domain.model.MovieGenreDomain
import com.example.core.utils.clickWithDebounce

class MovieGenreAdapter : BaseListAdapter<MovieGenreDomain, ItemGenreMovieBinding>(
    inflaterFactory = ItemGenreMovieBinding::inflate,
    areItemsTheSame = { oldItem, newItem -> oldItem.id == newItem.id }
) {
    private lateinit var onItemClickCallback: OnItemClickCallback

    fun setOnItemClickCallback(onItemClickCallback: OnItemClickCallback) {
        this.onItemClickCallback = onItemClickCallback
    }

    override fun onItemBind(): (MovieGenreDomain, ItemGenreMovieBinding, View, Int) -> Unit =
        { item, binding, itemView, position ->
            binding.tvTitle.text = item.name
            itemView.context?.let { context ->
                if (item.isSelected) {
                    binding.llBackground.setBackgroundColor(
                        ContextCompat.getColor(
                            context, R.color.dark_blue_app
                        )
                    )
                    binding.tvTitle.setTextColor(
                        ContextCompat.getColor(
                            context,
                            R.color.white
                        )
                    )

                } else {
                    binding.llBackground.setBackgroundResource(R.drawable.bg_category_unselect)
                    binding.tvTitle.setTextColor(
                        ContextCompat.getColor(
                            context,
                            R.color.dark_blue_app
                        )
                    )
                }
            }


            itemView.clickWithDebounce {
                selectCategory(position)
                onItemClickCallback.onItemClicked(item)
            }
        }

    private fun selectCategory(position: Int) {
        val newList = currentList.mapIndexed { index, item ->
            item.copy(isSelected = index == position)
        }
        submitList(newList)
    }


    interface OnItemClickCallback {
        fun onItemClicked(data: MovieGenreDomain)
    }
}