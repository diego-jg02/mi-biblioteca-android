package com.example.bibliotecproyecto.api;

import com.example.bibliotecproyecto.BuildConfig;
import com.example.bibliotecproyecto.modelo.RespuestaGoogleBooks;

import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

// Configura las dos conexiones Retrofit utilizadas por la aplicación.
public class RetrofitClient {

    private static final String GOOGLE_BOOKS_URL = "https://www.googleapis.com/books/v1/";
    // 10.0.2.2 permite que el emulador Android alcance el localhost del equipo.
    // En un teléfono físico debe cambiarse por la IP local del equipo servidor.
    private static final String API_URL = "http://10.0.2.2:3000/api/";

    private static Retrofit googleBooksRetrofit;
    private static Retrofit apiRetrofit;

    // Devuelve el servicio listo para llamar a Google Books
    public static GoogleBooksService getGoogleBooksService() {
        if (googleBooksRetrofit == null) {
            googleBooksRetrofit = new Retrofit.Builder()
                    .baseUrl(GOOGLE_BOOKS_URL)
                    .addConverterFactory(GsonConverterFactory.create()) // convierte el JSON a objetos
                    .build();
        }
        return googleBooksRetrofit.create(GoogleBooksService.class);
    }

    /**
     * Centraliza los parámetros de Google Books. Retrofit omite la clave cuando
     * es null, por lo que la búsqueda pública sigue funcionando sin credenciales.
     */
    public static Call<RespuestaGoogleBooks> buscarEnGoogleBooks(String consulta) {
        String clave = BuildConfig.GOOGLE_BOOKS_API_KEY.trim();
        return getGoogleBooksService().buscarLibros(
                consulta,
                20,
                clave.isEmpty() ? null : clave
        );
    }

    public static ApiService getApiService() {
        if (apiRetrofit == null) {
            apiRetrofit = new Retrofit.Builder()
                    .baseUrl(API_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return apiRetrofit.create(ApiService.class);
    }
}
