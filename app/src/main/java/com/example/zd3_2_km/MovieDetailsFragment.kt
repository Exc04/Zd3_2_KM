package com.example.zd3_2_km

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class MovieDetailsFragment : Fragment(R.layout.fragment_movie_details) {

    private var executor: ExecutorService? = null
    private lateinit var poster: ImageView
    private lateinit var title: TextView
    private lateinit var meta: TextView
    private lateinit var plot: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        poster = view.findViewById(R.id.poster)
        title = view.findViewById(R.id.movie_title)
        meta = view.findViewById(R.id.movie_meta)
        plot = view.findViewById(R.id.movie_plot)
        title.text = getString(R.string.loading)

        val imdbID = requireArguments().getString(ARG_IMDB_ID).orEmpty()
        executor = Executors.newSingleThreadExecutor()
        executor?.execute {
            val result = runCatching { OmdbApi.details(imdbID) }
            activity?.runOnUiThread {
                if (!isAdded) {
                    return@runOnUiThread
                }
                result.onSuccess { details ->
                    if (details == null) {
                        title.text = getString(R.string.nothing_found)
                    } else {
                        showDetails(details)
                    }
                }.onFailure {
                    title.text = getString(R.string.loading_error)
                }
            }
        }
    }

    private fun showDetails(details: MovieDetails) {
        title.text = details.title
        meta.text = "${details.year} • ${details.rated} • ${details.runtime}\n" +
                "${details.genre}\n" +
                "Director: ${details.director}\n" +
                "Actors: ${details.actors}\n" +
                "IMDb: ${details.rating}"
        plot.text = details.plot
        ImageLoader.load(details.poster, poster)
    }

    override fun onDestroyView() {
        executor?.shutdownNow()
        executor = null
        super.onDestroyView()
    }

    companion object {
        private const val ARG_IMDB_ID = "imdbID"

        fun newInstance(imdbID: String): MovieDetailsFragment {
            val fragment = MovieDetailsFragment()
            fragment.arguments = Bundle().apply {
                putString(ARG_IMDB_ID, imdbID)
            }
            return fragment
        }
    }
}
