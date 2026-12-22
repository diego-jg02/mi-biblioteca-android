package com.example.bibliotecproyecto.api;

import com.example.bibliotecproyecto.modelo.RespuestaGoogleBooks;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

// Contrato de búsqueda de Google Books.
public interface GoogleBooksService {

    @GET("volumes")
    Call<RespuestaGoogleBooks> buscarLibros(
            @Query("q") String consulta,
            @Query("maxResults") int maxResults,
            @Query("key") String apiKey
    );
}
