package com.example.zd3_2_km

data class Movie(
    val imdbID: String,
    val title: String,
    val year: String,
    val poster: String,
    val type: String
)

data class MovieDetails(
    val title: String,
    val year: String,
    val rated: String,
    val runtime: String,
    val genre: String,
    val director: String,
    val actors: String,
    val plot: String,
    val poster: String,
    val rating: String
)
