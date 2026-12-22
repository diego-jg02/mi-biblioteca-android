package com.example.bibliotecproyecto.api;

import com.example.bibliotecproyecto.modelo.Libro;
import com.example.bibliotecproyecto.modelo.Usuario;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * Contrato de la API REST propia. Los nombres de rutas coinciden con los
 * routers de Express ubicados en servidor/routes.
 */
public interface ApiService {

    @POST("auth/login")
    Call<Usuario> login(@Body Map<String, String> datos);

    @POST("auth/register")
    Call<Usuario> registrar(@Body Map<String, String> datos);

    @GET("libros")
    Call<List<Libro>> listarLibros(@Query("usuario_id") int usuarioId);

    @GET("libros/{id}")
    Call<Libro> obtenerLibro(@Path("id") int id);

    @POST("libros")
    Call<Libro> crearLibro(@Body Libro libro);

    @PUT("libros/{id}")
    Call<Libro> actualizarLibro(@Path("id") int id, @Body Libro libro);

    @DELETE("libros/{id}")
    Call<Map<String, Boolean>> eliminarLibro(@Path("id") int id);

    @GET("usuarios")
    Call<List<Usuario>> listarUsuarios();

    @POST("usuarios")
    Call<Usuario> crearUsuario(@Body Map<String, String> datos);

    @PUT("usuarios/{id}")
    Call<Usuario> actualizarUsuario(@Path("id") int id, @Body Map<String, String> datos);

    @DELETE("usuarios/{id}")
    Call<Map<String, Boolean>> eliminarUsuario(@Path("id") int id);
}
