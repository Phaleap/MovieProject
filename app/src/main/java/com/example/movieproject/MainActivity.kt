package com.example.movieproject

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.movieproject.data.Movie
import com.example.movieproject.network.RetrofitClient
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val idInput = findViewById<EditText>(R.id.idInput)
        val titleInput = findViewById<EditText>(R.id.titleInput)
        val genreInput = findViewById<EditText>(R.id.genreInput)
        val yearInput = findViewById<EditText>(R.id.yearInput)
        val ratingInput = findViewById<EditText>(R.id.ratingInput)

        val addButton = findViewById<Button>(R.id.addButton)
        val updateButton = findViewById<Button>(R.id.updateButton)
        val deleteButton = findViewById<Button>(R.id.deleteButton)
        val loadButton = findViewById<Button>(R.id.loadButton)
        val statusText = findViewById<TextView>(R.id.statusText)

        val recyclerView = findViewById<RecyclerView>(R.id.movieRecyclerView)
        val adapter = MovieAdapter(emptyList())

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        fun clearInputs() {
            idInput.text.clear()
            titleInput.text.clear()
            genreInput.text.clear()
            yearInput.text.clear()
            ratingInput.text.clear()
        }

        fun loadMovies() {
            lifecycleScope.launch {
                try {
                    statusText.text = "Loading..."

                    val response = RetrofitClient.api.getMovies()

                    if (response.isSuccessful) {
                        val movies = response.body().orEmpty()
                        adapter.updateMovies(movies)
                        statusText.text = "Success"
                    } else {
                        statusText.text = "Failed: ${response.code()}"
                    }
                } catch (e: Exception) {
                    statusText.text = "Error: ${e.message}"
                }
            }
        }

        loadButton.setOnClickListener {
            loadMovies()
        }

        addButton.setOnClickListener {
            val title = titleInput.text.toString().trim()
            val genre = genreInput.text.toString().trim()
            val yearText = yearInput.text.toString().trim()
            val ratingText = ratingInput.text.toString().trim()

            if (title.isEmpty() || genre.isEmpty() || yearText.isEmpty() || ratingText.isEmpty()) {
                statusText.text = "Please fill all fields"
                return@setOnClickListener
            }

            val year = yearText.toIntOrNull()
            val rating = ratingText.toDoubleOrNull()

            if (year == null || rating == null) {
                statusText.text = "Invalid year or rating"
                return@setOnClickListener
            }

            val newMovie = Movie(
                id = null,
                title = title,
                genre = genre,
                year = year,
                rating = rating
            )

            lifecycleScope.launch {
                try {
                    statusText.text = "Adding movie..."

                    val response = RetrofitClient.api.createMovie(newMovie)

                    if (response.isSuccessful) {
                        statusText.text = "Movie added successfully"
                        clearInputs()
                        loadMovies()
                    } else {
                        statusText.text = "Add failed: ${response.code()}"
                    }
                } catch (e: Exception) {
                    statusText.text = "Error: ${e.message}"
                }
            }
        }

        updateButton.setOnClickListener {
            val idText = idInput.text.toString().trim()
            val title = titleInput.text.toString().trim()
            val genre = genreInput.text.toString().trim()
            val yearText = yearInput.text.toString().trim()
            val ratingText = ratingInput.text.toString().trim()

            if (idText.isEmpty() || title.isEmpty() || genre.isEmpty() || yearText.isEmpty() || ratingText.isEmpty()) {
                statusText.text = "Please fill all fields"
                return@setOnClickListener
            }

            val id = idText.toLongOrNull()
            val year = yearText.toIntOrNull()
            val rating = ratingText.toDoubleOrNull()

            if (id == null || year == null || rating == null) {
                statusText.text = "Invalid input"
                return@setOnClickListener
            }

            val updatedMovie = Movie(
                id = null,
                title = title,
                genre = genre,
                year = year,
                rating = rating
            )

            lifecycleScope.launch {
                try {
                    statusText.text = "Updating movie..."

                    val response = RetrofitClient.api.updateMovie(id, updatedMovie)

                    if (response.isSuccessful) {
                        statusText.text = "Movie updated successfully"
                        clearInputs()
                        loadMovies()
                    } else {
                        statusText.text = "Update failed: ${response.code()}"
                    }
                } catch (e: Exception) {
                    statusText.text = "Error: ${e.message}"
                }
            }
        }

        deleteButton.setOnClickListener {
            val idText = idInput.text.toString().trim()

            if (idText.isEmpty()) {
                statusText.text = "Please enter movie ID"
                return@setOnClickListener
            }

            val id = idText.toLongOrNull()

            if (id == null) {
                statusText.text = "Invalid ID"
                return@setOnClickListener
            }

            lifecycleScope.launch {
                try {
                    statusText.text = "Deleting movie..."

                    val response = RetrofitClient.api.deleteMovie(id)

                    if (response.isSuccessful) {
                        statusText.text = "Movie deleted successfully"
                        clearInputs()
                        loadMovies()
                    } else {
                        statusText.text = "Delete failed: ${response.code()}"
                    }
                } catch (e: Exception) {
                    statusText.text = "Error: ${e.message}"
                }
            }
        }
    }
}