package com.example.zd3_2_km

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object OmdbApi {

    // Демонстрационный ключ OMDb API. При необходимости замените на свой ключ с omdbapi.com.
    private const val API_KEY = "trilogy"
    private const val BASE_URL = "https://www.omdbapi.com/"

    fun search(query: String): List<Movie> {
        val url = "$BASE_URL?apikey=$API_KEY&s=${encode(query)}&type=movie"
        val json = request(url)
        if (!json.optBoolean("Response")) {
            return emptyList()
        }

        val search = json.optJSONArray("Search") ?: return emptyList()
        val movies = ArrayList<Movie>()
        for (i in 0 until search.length()) {
            val item = search.getJSONObject(i)
            movies.add(
                Movie(
                    imdbID = item.optString("imdbID"),
                    title = item.optString("Title"),
                    year = item.optString("Year"),
                    poster = item.optString("Poster"),
                    type = item.optString("Type")
                )
            )
        }
        return movies
    }

    fun details(imdbID: String): MovieDetails? {
        val url = "$BASE_URL?apikey=$API_KEY&i=${encode(imdbID)}&plot=full"
        val json = request(url)
        if (!json.optBoolean("Response")) {
            return null
        }

        return MovieDetails(
            title = json.optString("Title"),
            year = json.optString("Year"),
            rated = json.optString("Rated"),
            runtime = json.optString("Runtime"),
            genre = json.optString("Genre"),
            director = json.optString("Director"),
            actors = json.optString("Actors"),
            plot = json.optString("Plot"),
            poster = json.optString("Poster"),
            rating = json.optString("imdbRating")
        )
    }

    private fun request(url: String): JSONObject {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 10000
        connection.readTimeout = 10000
        connection.requestMethod = "GET"
        connection.setRequestProperty("Accept", "application/json")
        try {
            return connection.inputStream.bufferedReader().use { JSONObject(it.readText()) }
        } finally {
            connection.disconnect()
        }
    }

    private fun encode(value: String): String {
        return URLEncoder.encode(value, "UTF-8")
    }
}
