package com.example.bibliotecproyecto.modelo;

import java.util.List;

// Los datos de un libro tal como los devuelve Google Books.
// (Los nombres de los campos coinciden con las claves del JSON.)
public class VolumenInfo {
    public String title;                              // título
    public List<String> authors;                      // autor(es)
    public String publisher;                          // editorial
    public String publishedDate;                      // fecha (de ahí sacamos el año)
    public int pageCount;                             // páginas
    public String description;                         // sinopsis
    public List<String> categories;                   // categoría(s)
    public List<IdentificadorIndustria> industryIdentifiers; // ISBN
    public ImagenLinks imageLinks;                     // portada

    // --- Métodos de ayuda para usar los datos más fácil ---

    public String getAutor() {
        return (authors != null && !authors.isEmpty()) ? authors.get(0) : "Autor desconocido";
    }

    public String getAnio() {
        if (publishedDate != null && publishedDate.length() >= 4) {
            return publishedDate.substring(0, 4); // solo el año
        }
        return "";
    }

    public String getIsbn() {
        if (industryIdentifiers != null) {
            // ISBN-13 es el identificador más útil para búsquedas y catálogos actuales.
            for (IdentificadorIndustria id : industryIdentifiers) {
                if ("ISBN_13".equals(id.type)) return id.identifier;
            }
            if (!industryIdentifiers.isEmpty()) return industryIdentifiers.get(0).identifier;
        }
        return "";
    }

    public String getCategoria() {
        return (categories != null && !categories.isEmpty()) ? categories.get(0) : "";
    }
}
