package com.example.core.domain.model

data class MovieGenreDomain(
    val id: Int,
    val name: String,
    val isSelected: Boolean = false
)