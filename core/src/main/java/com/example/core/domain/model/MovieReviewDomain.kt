package com.example.core.domain.model

data class MovieReviewDomain(
    val id: String,
    val avatar: String,
    val name: String,
    val time: String,
    val review: String,
    val rating: Double
)

