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
import com.example.bibliotecproyecto.LibroAdapter;
import com.example.bibliotecproyecto.R;
import com.example.bibliotecproyecto.SesionManager;
import com.example.bibliotecproyecto.api.ApiError;
import com.example.bibliotecproyecto.api.RetrofitClient;
import com.example.bibliotecproyecto.modelo.Libro;
import com.example.bibliotecproyecto.modelo.Usuario;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InicioFragment extends Fragment {
    private TextView tvTotal, tvLeidos, tvLeyendo, tvPorLeer;
    private TextView tvResumenBiblioteca, tvVacioInicio, tvResumenFavoritos;
    private View progressInicio, seccionFavoritos;
    private RecyclerView rvRecientes, rvFavoritosInicio;
    private final List<Libro> todos = new ArrayList<>();
    private final List<Libro> recientes = new ArrayList<>();
    private final List<Libro> favoritos = new ArrayList<>();
    private LibroAdapter adapterRecientes, adapterFavoritos;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View vista = inflater.inflate(R.layout.fragment_inicio, container, false);
        tvTotal = vista.findViewById(R.id.tvTotal);
        tvLeidos = vista.findViewById(R.id.tvLeidos);
        tvLeyendo = vista.findViewById(R.id.tvLeyendo);
        tvPorLeer = vista.findViewById(R.id.tvPorLeer);
        tvResumenBiblioteca = vista.findViewById(R.id.tvResumenBiblioteca);
        tvVacioInicio = vista.findViewById(R.id.tvVacioInicio);
        progressInicio = vista.findViewById(R.id.progressInicio);
        rvRecientes = vista.findViewById(R.id.rvRecientes);
        seccionFavoritos = vista.findViewById(R.id.seccionFavoritos);
        tvResumenFavoritos = vista.findViewById(R.id.tvResumenFavoritos);
        rvFavoritosInicio = vista.findViewById(R.id.rvFavoritosInicio);

        // Inicio muestra hasta tres libros reales sin duplicar toda la pantalla
        // Biblioteca. Cada tarjeta conserva acceso al detalle y al favorito.
        adapterRecientes = new LibroAdapter(recientes, new LibroAdapter.OnLibroClick() {
            @Override
            public void alTocarLibro(Libro libro) {
                Intent intent = new Intent(requireContext(), DetalleActivity.class);
                intent.putExtra("libro", libro);
                startActivity(intent);
            }

            @Override
            public void alCambiarFavorito(Libro libro) {
                guardarFavorito(libro);
            }
        });
        rvRecientes.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvRecientes.setAdapter(adapterRecientes);
        rvRecientes.setNestedScrollingEnabled(false);

        adapterFavoritos = new LibroAdapter(favoritos, new LibroAdapter.OnLibroClick() {
            @Override
            public void alTocarLibro(Libro libro) {
                Intent intent = new Intent(requireContext(), DetalleActivity.class);
                intent.putExtra("libro", libro);
                startActivity(intent);
            }

            @Override
            public void alCambiarFavorito(Libro libro) {
                guardarFavorito(libro);
            }
        });
        rvFavoritosInicio.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvFavoritosInicio.setAdapter(adapterFavoritos);
        rvFavoritosInicio.setNestedScrollingEnabled(false);

        vista.findViewById(R.id.tvVerBiblioteca).setOnClickListener(v -> {
            BottomNavigationView navegacion = requireActivity().findViewById(R.id.bottomNav);
            navegacion.setSelectedItemId(R.id.nav_biblioteca);
        });

        Locale localeEs = new Locale("es");
        String fecha = new SimpleDateFormat("d 'DE' MMMM, yyyy", localeEs)
                .format(new Date())
                .toUpperCase(localeEs);
        ((TextView) vista.findViewById(R.id.tvFecha)).setText(fecha);

        Usuario usuario = new SesionManager(requireContext()).obtenerUsuario();
        String nombre = usuario == null || usuario.nombre == null
                ? "lector" : usuario.nombre.split(" ")[0];
        ((TextView) vista.findViewById(R.id.tvSaludo)).setText("Hola, " + nombre + " 📚");
        return vista;
    }

    @Override
    public void onResume() {
        super.onResume();
        Usuario usuario = new SesionManager(requireContext()).obtenerUsuario();
        if (usuario == null) return;
        progressInicio.setVisibility(View.VISIBLE);
        tvVacioInicio.setVisibility(View.GONE);

        RetrofitClient.getApiService().listarLibros(usuario.id)
                .enqueue(new Callback<List<Libro>>() {
                    @Override
                    public void onResponse(Call<List<Libro>> call,
                                           Response<List<Libro>> response) {
                        if (!isAdded()) return;
                        progressInicio.setVisibility(View.GONE);
                        if (!response.isSuccessful() || response.body() == null) {
                            mostrarErrorCarga(ApiError.mensaje(
                                    response, "No se pudo cargar tu biblioteca"));
                            return;
                        }
                        mostrarLibros(response.body());
                    }

                    @Override
                    public void onFailure(Call<List<Libro>> call, Throwable t) {
                        if (!isAdded()) return;
                        progressInicio.setVisibility(View.GONE);
                        mostrarErrorCarga("No se pudo conectar con el servidor");
                    }
                });
    }

    private void mostrarLibros(List<Libro> libros) {
        todos.clear();
        todos.addAll(libros);

        int leidos = 0;
        int leyendo = 0;
        int porLeer = 0;
        for (Libro libro : libros) {
            if ("leido".equals(libro.estado)) leidos++;
            else if ("leyendo".equals(libro.estado)) leyendo++;
            else porLeer++;
        }

        tvTotal.setText(String.valueOf(libros.size()));
        tvLeidos.setText(String.valueOf(leidos));
        tvLeyendo.setText(String.valueOf(leyendo));
        tvPorLeer.setText(String.valueOf(porLeer));

        recientes.clear();
        int limite = Math.min(3, libros.size());
        recientes.addAll(libros.subList(0, limite));
        adapterRecientes.notifyDataSetChanged();
        actualizarSeccionFavoritos();

        boolean vacia = libros.isEmpty();
        rvRecientes.setVisibility(vacia ? View.GONE : View.VISIBLE);
        tvVacioInicio.setVisibility(vacia ? View.VISIBLE : View.GONE);
        if (vacia) {
            tvResumenBiblioteca.setText("Aún no has agregado libros");
        } else if (libros.size() == 1) {
            tvResumenBiblioteca.setText("Tu libro agregado recientemente");
        } else {
            tvResumenBiblioteca.setText(
                    "Tus " + limite + " libros agregados recientemente");
        }
    }

    private void mostrarErrorCarga(String mensaje) {
        todos.clear();
        recientes.clear();
        favoritos.clear();
        adapterRecientes.notifyDataSetChanged();
        adapterFavoritos.notifyDataSetChanged();
        rvRecientes.setVisibility(View.GONE);
        seccionFavoritos.setVisibility(View.GONE);
        tvResumenBiblioteca.setText("No pudimos actualizar tus libros");
        tvVacioInicio.setText(mensaje);
        tvVacioInicio.setVisibility(View.VISIBLE);
        Toast.makeText(requireContext(), mensaje, Toast.LENGTH_SHORT).show();
    }

    /** Mantiene el corazón del resumen sincronizado con la API y MySQL. */
    private void guardarFavorito(Libro libro) {
        boolean anterior = libro.favorito;
        libro.favorito = !anterior;
        adapterRecientes.notifyDataSetChanged();
        actualizarSeccionFavoritos();

        RetrofitClient.getApiService().actualizarLibro(libro.id, libro)
                .enqueue(new Callback<Libro>() {
                    @Override
                    public void onResponse(Call<Libro> call, Response<Libro> response) {
                        if (!isAdded()) return;
                        if (!response.isSuccessful()) {
                            libro.favorito = anterior;
                            adapterRecientes.notifyDataSetChanged();
                            actualizarSeccionFavoritos();
                            Toast.makeText(requireContext(),
                                    ApiError.mensaje(response,
                                            "No se pudo cambiar favorito"),
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Libro> call, Throwable t) {
                        if (!isAdded()) return;
                        libro.favorito = anterior;
                        adapterRecientes.notifyDataSetChanged();
                        actualizarSeccionFavoritos();
                        Toast.makeText(requireContext(),
                                "No se pudo conectar con el servidor",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    /** La sección completa desaparece cuando no existe ningún favorito. */
    private void actualizarSeccionFavoritos() {
        favoritos.clear();
        for (Libro libro : todos) {
            if (libro.favorito && favoritos.size() < 3) {
                favoritos.add(libro);
            }
        }
        adapterFavoritos.notifyDataSetChanged();
        boolean hayFavoritos = !favoritos.isEmpty();
        seccionFavoritos.setVisibility(hayFavoritos ? View.VISIBLE : View.GONE);
        if (hayFavoritos) {
            tvResumenFavoritos.setText(favoritos.size() == 1
                    ? "Tu libro favorito"
                    : "Tus " + favoritos.size() + " libros favoritos");
        }
    }
}
