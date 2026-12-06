package com.example.zd3_2_km

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class MovieDetailsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_movie_details)

        if (savedInstanceState == null) {
            val imdbID = intent.getStringExtra("imdbID").orEmpty()
            supportFragmentManager.beginTransaction()
                .replace(R.id.details_container, MovieDetailsFragment.newInstance(imdbID))
                .commit()
        }
    }
}
