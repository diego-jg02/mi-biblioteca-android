package com.example.bibliotecproyecto.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bibliotecproyecto.DetalleActivity;
import com.example.bibliotecproyecto.EditarLibroActivity;
import com.example.bibliotecproyecto.LibroAdapter;
import com.example.bibliotecproyecto.R;
import com.example.bibliotecproyecto.SesionManager;
import com.example.bibliotecproyecto.api.ApiError;
import com.example.bibliotecproyecto.api.RetrofitClient;
import com.example.bibliotecproyecto.modelo.Libro;
import com.example.bibliotecproyecto.modelo.Usuario;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BibliotecaFragment extends Fragment {

    private final List<Libro> todos = new ArrayList<>();
    private final List<Libro> mostrados = new ArrayList<>();
    private LibroAdapter adapter;
    private TextView tvContador, tvVacio;
    private int filtroActual = R.id.chipTodos;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View vista = inflater.inflate(R.layout.fragment_biblioteca, container, false);

        tvContador = vista.findViewById(R.id.tvContadorLibros);
        tvVacio = vista.findViewById(R.id.tvVacio);
        vista.findViewById(R.id.btnNuevoLibro).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), EditarLibroActivity.class)));

        RecyclerView rv = vista.findViewById(R.id.rvBiblioteca);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new LibroAdapter(mostrados, new LibroAdapter.OnLibroClick() {
            @Override public void alTocarLibro(Libro libro) { abrirDetalle(libro); }
            @Override public void alCambiarFavorito(Libro libro) { guardarFavorito(libro); }
        });
        rv.setAdapter(adapter);

        ChipGroup grupo = vista.findViewById(R.id.chipGroupEstado);
        grupo.setOnCheckedStateChangeListener((group, checkedIds) -> {
            filtroActual = group.getCheckedChipId();
            aplicarFiltro(filtroActual);
        });
        aplicarFiltro(filtroActual);
        return vista;
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarLibros();
    }

    /** Recarga al volver del detalle para mostrar ediciones y eliminaciones. */
    private void cargarLibros() {
        Usuario usuario = new SesionManager(requireContext()).obtenerUsuario();
        if (usuario == null) return;
        RetrofitClient.getApiService().listarLibros(usuario.id).enqueue(new Callback<List<Libro>>() {
            @Override
            public void onResponse(Call<List<Libro>> call, Response<List<Libro>> response) {
                if (!isAdded()) return;
                if (response.isSuccessful() && response.body() != null) {
                    todos.clear();
                    todos.addAll(response.body());
                    aplicarFiltro(filtroActual);
                } else {
                    Toast.makeText(requireContext(),
                            ApiError.mensaje(response, "No se pudo cargar la biblioteca"),
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Libro>> call, Throwable t) {
                if (isAdded()) Toast.makeText(requireContext(),
                        "No se pudo conectar con el servidor", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void aplicarFiltro(int chipId) {
        mostrados.clear();
        for (Libro libro : todos) {
            boolean pasa;
            if (chipId == R.id.chipPorLeer) pasa = "por_leer".equals(libro.estado);
            else if (chipId == R.id.chipLeyendo) pasa = "leyendo".equals(libro.estado);
            else if (chipId == R.id.chipLeidos) pasa = "leido".equals(libro.estado);
            else if (chipId == R.id.chipFavoritos) pasa = libro.favorito;
            else pasa = true;
            if (pasa) mostrados.add(libro);
        }
        if (adapter != null) adapter.notifyDataSetChanged();
        tvContador.setText(mostrados.size() + (mostrados.size() == 1 ? " libro" : " libros"));
        tvVacio.setVisibility(mostrados.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void abrirDetalle(Libro libro) {
        Intent intent = new Intent(getContext(), DetalleActivity.class);
        intent.putExtra("libro", libro);
        startActivity(intent);
    }

    /** Persiste el favorito; si falla, revierte el cambio en la lista. */
    private void guardarFavorito(Libro libro) {
        boolean anterior = libro.favorito;
        libro.favorito = !anterior;
        RetrofitClient.getApiService().actualizarLibro(libro.id, libro)
                .enqueue(new Callback<Libro>() {
                    @Override
                    public void onResponse(Call<Libro> call, Response<Libro> response) {
                        if (!isAdded()) return;
                        if (!response.isSuccessful()) {
                            libro.favorito = anterior;
                            Toast.makeText(requireContext(),
                                    ApiError.mensaje(response, "No se pudo cambiar favorito"),
                                    Toast.LENGTH_SHORT).show();
                        }
                        aplicarFiltro(filtroActual);
                    }

                    @Override
                    public void onFailure(Call<Libro> call, Throwable t) {
                        if (!isAdded()) return;
                        libro.favorito = anterior;
                        aplicarFiltro(filtroActual);
                        Toast.makeText(requireContext(),
                                "No se pudo conectar con el servidor", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
