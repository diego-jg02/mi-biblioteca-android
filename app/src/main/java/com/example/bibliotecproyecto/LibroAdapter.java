package com.example.bibliotecproyecto;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bibliotecproyecto.modelo.Libro;

import java.util.List;

// Muestra cada libro de "Mi Biblioteca" en una fila.
public class LibroAdapter extends RecyclerView.Adapter<LibroAdapter.ViewHolder> {

    // Interfaz para avisar cuándo se toca un libro (abrir el detalle)
    public interface OnLibroClick {
        void alTocarLibro(Libro libro);
        void alCambiarFavorito(Libro libro);
    }

    private final List<Libro> libros;
    private final OnLibroClick listener;

    public LibroAdapter(List<Libro> libros, OnLibroClick listener) {
        this.libros = libros;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_libro, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Libro libro = libros.get(position);

        h.tvTitulo.setText(libro.titulo);
        h.tvAutor.setText(libro.autor);
        h.tvEstado.setText(libro.estadoBonito());
        h.tvValoracion.setText(estrellas(libro.valoracion));
        h.tvPortada.setText(libro.titulo);
        h.tvPortada.setBackgroundResource(colorPortada(libro.portadaColor));

        // Corazón lleno/vacío según sea favorito
        h.ivFavorito.setAlpha(libro.favorito ? 1f : 0.3f);
        h.ivFavorito.setOnClickListener(v -> {
            if (listener != null) listener.alCambiarFavorito(libro);
        });

        // Tocar toda la fila → abrir el detalle
        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.alTocarLibro(libro);
        });
    }

    @Override
    public int getItemCount() {
        return libros.size();
    }

    // Convierte un número (0-5) en estrellas
    private String estrellas(int valoracion) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5; i++) sb.append(i < valoracion ? "★" : "☆");
        return sb.toString();
    }

    // Elige el degradado de portada según el color guardado
    private int colorPortada(String color) {
        if (color == null) return R.drawable.bg_portada;
        switch (color) {
            case "teal":   return R.drawable.bg_cover_teal;
            case "wine":   return R.drawable.bg_cover_wine;
            case "green":  return R.drawable.bg_cover_green;
            case "purple": return R.drawable.bg_cover_purple;
            case "navy":   return R.drawable.bg_cover_navy;
            default:        return R.drawable.bg_portada; // ámbar
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvPortada, tvTitulo, tvAutor, tvEstado, tvValoracion;
        ImageView ivFavorito;

        ViewHolder(@NonNull View v) {
            super(v);
            tvPortada = v.findViewById(R.id.tvPortada);
            tvTitulo = v.findViewById(R.id.tvTitulo);
            tvAutor = v.findViewById(R.id.tvAutor);
            tvEstado = v.findViewById(R.id.tvEstado);
            tvValoracion = v.findViewById(R.id.tvValoracion);
            ivFavorito = v.findViewById(R.id.ivFavorito);
        }
    }
}
