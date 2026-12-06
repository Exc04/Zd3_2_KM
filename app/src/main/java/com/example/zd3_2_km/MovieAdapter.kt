package com.example.zd3_2_km

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class MovieAdapter(private val onClick: (Movie) -> Unit) :
    RecyclerView.Adapter<MovieAdapter.MovieViewHolder>() {

    private val items = ArrayList<Movie>()

    fun submit(movies: List<Movie>) {
        items.clear()
        items.addAll(movies)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.movies_adapter, parent, false)
        return MovieViewHolder(view)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        val movie = items[position]
        holder.title.text = movie.title
        holder.description.text = "${movie.year} • ${movie.type}"
        ImageLoader.load(movie.poster, holder.image)
        holder.itemView.setOnClickListener { onClick(movie) }
    }

    override fun getItemCount(): Int = items.size

    class MovieViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.image_movie)
        val title: TextView = view.findViewById(R.id.title_movie)
        val description: TextView = view.findViewById(R.id.descr_movie)
    }
}
