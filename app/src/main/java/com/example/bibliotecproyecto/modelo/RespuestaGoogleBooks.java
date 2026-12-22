package com.example.bibliotecproyecto.modelo;

import java.util.List;

// Representa la respuesta completa que devuelve Google Books.
// Retrofit + Gson convierten el JSON en este objeto automáticamente.
public class RespuestaGoogleBooks {
    public int totalItems;              // cuántos libros encontró
    public List<VolumenItem> items;     // la lista de resultados
}
