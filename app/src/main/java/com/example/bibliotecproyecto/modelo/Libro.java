package com.example.bibliotecproyecto.modelo;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

// Modelo de un libro. Implementa Serializable para poder pasarlo
// de una pantalla a otra dentro de un Intent (paso de datos).
public class Libro implements Serializable {
    public int id;
    @SerializedName("usuario_id")
    public int usuarioId;
    public String titulo;
    public String autor;
    public String editorial;
    public int anio;
    @SerializedName("total_paginas")
    public int totalPaginas;
    @SerializedName("pagina_actual")
    public int paginaActual;
    public String isbn;
    public String categoria;
    public String estado;        // "por_leer", "leyendo", "leido"
    public boolean favorito;
    public int valoracion;       // 0 a 5
    public String notas;
    public String sinopsis;
    @SerializedName("portada_color")
    public String portadaColor;  // "teal", "amber", "wine", "green", "purple", "navy"

    public Libro() { }

    // Constructor corto para crear libros de ejemplo rápido
    public Libro(String titulo, String autor, String editorial, int anio,
                 int totalPaginas, int paginaActual, String estado,
                 boolean favorito, int valoracion, String portadaColor) {
        this.titulo = titulo;
        this.autor = autor;
        this.editorial = editorial;
        this.anio = anio;
        this.totalPaginas = totalPaginas;
        this.paginaActual = paginaActual;
        this.estado = estado;
        this.favorito = favorito;
        this.valoracion = valoracion;
        this.portadaColor = portadaColor;
    }

    // Devuelve el estado en texto bonito para mostrar
    public String estadoBonito() {
        if ("leyendo".equals(estado)) return "Leyendo";
        if ("leido".equals(estado)) return "Leído";
        return "Por leer";
    }
}
