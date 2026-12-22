package com.example.bibliotecproyecto;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bibliotecproyecto.modelo.VolumenInfo;

import java.util.List;
import java.util.HashSet;
import java.util.Set;

// Muestra en la lista cada libro encontrado en Google Books.
public class ResultadoAdapter extends RecyclerView.Adapter<ResultadoAdapter.ViewHolder> {

    public interface OnAgregarClick {
        void agregar(VolumenInfo libro);
    }

    private final List<VolumenInfo> resultados;
    private final Set<VolumenInfo> agregados = new HashSet<>();
    private final OnAgregarClick listener;

    public ResultadoAdapter(List<VolumenInfo> resultados, OnAgregarClick listener) {
        this.resultados = resultados;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_resultado, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        VolumenInfo libro = resultados.get(position);
        holder.tvTitulo.setText(libro.title);
        holder.tvAutor.setText(libro.getAutor());
        holder.tvAnio.setText(libro.getAnio());
        holder.tvPortada.setText(libro.title);
        boolean agregado = agregados.contains(libro);
        holder.tvEnBiblioteca.setVisibility(agregado ? View.VISIBLE : View.GONE);
        holder.btnAgregar.setVisibility(agregado ? View.GONE : View.VISIBLE);
        holder.btnAgregar.setOnClickListener(v -> {
            if (listener != null) listener.agregar(libro);
        });
    }

    @Override
    public int getItemCount() {
        return resultados.size();
    }

    public void marcarAgregado(VolumenInfo libro) {
        agregados.add(libro);
        int posicion = resultados.indexOf(libro);
        if (posicion >= 0) notifyItemChanged(posicion);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitulo, tvAutor, tvAnio, tvPortada, tvEnBiblioteca;
        View btnAgregar;

        ViewHolder(@NonNull View v) {
            super(v);
            tvTitulo = v.findViewById(R.id.tvTitulo);
            tvAutor = v.findViewById(R.id.tvAutor);
            tvAnio = v.findViewById(R.id.tvAnio);
            tvPortada = v.findViewById(R.id.tvPortada);
            tvEnBiblioteca = v.findViewById(R.id.tvEnBiblioteca);
            btnAgregar = v.findViewById(R.id.btnAgregar);
        }
    }
}
