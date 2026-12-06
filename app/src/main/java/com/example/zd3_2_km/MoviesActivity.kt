package com.example.zd3_2_km

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.concurrent.Executors

class MoviesActivity : AppCompatActivity() {

    private lateinit var adapter: MovieAdapter
    private lateinit var status: TextView
    private lateinit var search: EditText
    private val executor = Executors.newSingleThreadExecutor()
    private var allMovies: List<Movie> = emptyList()
    private var isLoading = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_movies)

        val recycler = findViewById<RecyclerView>(R.id.recyclers)
        recycler.layoutManager = GridLayoutManager(this, 3)
        adapter = MovieAdapter { movie ->
            val intent = Intent(this, MovieDetailsActivity::class.java)
            intent.putExtra("imdbID", movie.imdbID)
            startActivity(intent)
        }
        recycler.adapter = adapter

        status = findViewById(R.id.status)
        search = findViewById(R.id.search)
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                if (!isLoading) {
                    filterMovies(s?.toString().orEmpty())
                }
            }
        })

        loadChannel("action")
        findViewById<View>(R.id.channel_action).requestFocus()
    }

    fun selectChannel(view: View) {
        search.setText("")
        loadChannel(view.tag.toString())
    }

    private fun loadChannel(query: String) {
        isLoading = true
        allMovies = emptyList()
        adapter.submit(emptyList())
        showStatus(getString(R.string.loading))

        executor.execute {
            val result = runCatching { OmdbApi.search(query) }
            runOnUiThread {
                if (isFinishing) {
                    return@runOnUiThread
                }
                isLoading = false
                result.onSuccess { movies ->
                    allMovies = movies
                    filterMovies(search.text.toString())
                }.onFailure {
                    allMovies = emptyList()
                    adapter.submit(emptyList())
                    showStatus(getString(R.string.loading_error))
                }
            }
        }
    }

    private fun filterMovies(query: String) {
        val filtered = if (query.isBlank()) {
            allMovies
        } else {
            allMovies.filter { it.title.contains(query, ignoreCase = true) }
        }
        adapter.submit(filtered)

        if (filtered.isEmpty()) {
            showStatus(getString(R.string.nothing_found))
        } else {
            hideStatus()
        }
    }

    private fun showStatus(text: String) {
        status.text = text
        status.visibility = View.VISIBLE
    }

    private fun hideStatus() {
        status.visibility = View.GONE
    }

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }
}
