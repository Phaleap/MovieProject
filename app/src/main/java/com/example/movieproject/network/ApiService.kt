package com.example.movieproject.network

import com.example.movieproject.data.Movie
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.DELETE

interface ApiService {

    @GET("api/movies")
    suspend fun getMovies(): Response<List<Movie>>

    @POST("api/movies")
    suspend fun createMovie(@Body movie: Movie): Response<Movie>

    @PUT("api/movies/{id}")
    suspend fun updateMovie(
        @Path("id") id: Long,
        @Body movie: Movie
    ): Response<Movie>
    @DELETE("api/movies/{id}")
    suspend fun deleteMovie(
        @Path("id") id: Long
    ): Response<Unit>

}