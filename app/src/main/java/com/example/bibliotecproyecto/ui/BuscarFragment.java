package com.example.bibliotecproyecto.ui;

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

import com.example.bibliotecproyecto.R;
import com.example.bibliotecproyecto.ResultadoAdapter;
import com.example.bibliotecproyecto.SesionManager;
import com.example.bibliotecproyecto.api.ApiError;
import com.example.bibliotecproyecto.api.RetrofitClient;
import com.example.bibliotecproyecto.modelo.Libro;
import com.example.bibliotecproyecto.modelo.RespuestaGoogleBooks;
import com.example.bibliotecproyecto.modelo.Usuario;
import com.example.bibliotecproyecto.modelo.VolumenInfo;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BuscarFragment extends Fragment {

    private TextInputEditText etBuscar;
    private View progressBuscar, btnBuscar;
    private TextView tvResultadosInfo;
    private ChipGroup chipGroupFiltro;
    private final List<VolumenInfo> resultados = new ArrayList<>();
    private final Set<VolumenInfo> guardando = new HashSet<>();
    private final Set<String> librosExistentes = new HashSet<>();
    private ResultadoAdapter adapter;
    private boolean duplicadosCargados;
    private String errorCargaDuplicados;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View vista = inflater.inflate(R.layout.fragment_buscar, container, false);
        etBuscar = vista.findViewById(R.id.etBuscar);
        progressBuscar = vista.findViewById(R.id.progressBuscar);
        btnBuscar = vista.findViewById(R.id.btnBuscar);
        tvResultadosInfo = vista.findViewById(R.id.tvResultadosInfo);
        chipGroupFiltro = vista.findViewById(R.id.chipGroupFiltro);

        RecyclerView rvResultados = vista.findViewById(R.id.rvResultados);
        adapter = new ResultadoAdapter(resultados, this::mostrarSelectorEstado);
        rvResultados.setLayoutManager(new LinearLayoutManager(getContext()));
        rvResultados.setAdapter(adapter);

        btnBuscar.setOnClickListener(v -> {
            String texto = etBuscar.getText() != null ? etBuscar.getText().toString().trim() : "";
            if (texto.isEmpty()) {
                Toast.makeText(getContext(), "Escribe algo para buscar", Toast.LENGTH_SHORT).show();
                return;
            }
            buscarEnGoogleBooks(prepararConsulta(texto));
        });
        return vista;
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarClavesBiblioteca();
    }

    /** Aplica la sintaxis oficial de filtros de Google Books. */
    private String prepararConsulta(String texto) {
        int chip = chipGroupFiltro.getCheckedChipId();
        if (chip == R.id.chipAutor) return "inauthor:" + texto;
        if (chip == R.id.chipIsbn) return "isbn:" + texto;
        return "intitle:" + texto;
    }

    private void buscarEnGoogleBooks(String consulta) {
        btnBuscar.setEnabled(false);
        progressBuscar.setVisibility(View.VISIBLE);
        RetrofitClient.buscarEnGoogleBooks(consulta)
                .enqueue(new Callback<RespuestaGoogleBooks>() {
                    @Override
                    public void onResponse(@NonNull Call<RespuestaGoogleBooks> call,
                                           @NonNull Response<RespuestaGoogleBooks> response) {
                        if (!isAdded()) return;
                        btnBuscar.setEnabled(true);
                        progressBuscar.setVisibility(View.GONE);
                        if (!response.isSuccessful()) {
                            mostrarErrorGoogle(response.code());
                            return;
                        }
                        resultados.clear();
                        if (response.body() != null && response.body().items != null) {
                            response.body().items.forEach(item -> {
                                if (item.volumeInfo != null) resultados.add(item.volumeInfo);
                            });
                        }
                        adapter.notifyDataSetChanged();
                        for (VolumenInfo info : resultados) {
                            if (yaExiste(info.title, info.getAutor(), info.getIsbn())) {
                                adapter.marcarAgregado(info);
                            }
                        }
                        tvResultadosInfo.setText(resultados.size() == 1
                                ? "1 resultado" : resultados.size() + " resultados");
                        if (resultados.isEmpty()) Toast.makeText(requireContext(),
                                "No se encontraron libros", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onFailure(@NonNull Call<RespuestaGoogleBooks> call,
                                          @NonNull Throwable t) {
                        if (!isAdded()) return;
                        btnBuscar.setEnabled(true);
                        progressBuscar.setVisibility(View.GONE);
                        Toast.makeText(requireContext(),
                                "No se pudo conectar con Google Books", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    /** Mensajes concretos para fallos HTTP, sin confundirlos con cero resultados. */
    private void mostrarErrorGoogle(int codigoHttp) {
        String mensaje;
        if (codigoHttp == 429) {
            mensaje = "Google Books alcanzó el límite temporal de consultas. Intenta de nuevo en unos minutos.";
        } else if (codigoHttp == 403) {
            mensaje = "Google Books rechazó la consulta por cuota o configuración de la API.";
        } else if (codigoHttp == 400) {
            mensaje = "La búsqueda no es válida. Revisa el texto e inténtalo nuevamente.";
        } else if (codigoHttp >= 500) {
            mensaje = "Google Books no está disponible temporalmente.";
        } else {
            mensaje = "Google Books respondió con un error (" + codigoHttp + ").";
        }
        tvResultadosInfo.setText("No se pudo completar la búsqueda");
        Toast.makeText(requireContext(), mensaje, Toast.LENGTH_LONG).show();
    }

    private void mostrarSelectorEstado(VolumenInfo info) {
        if (!duplicadosCargados) {
            String mensaje = errorCargaDuplicados != null
                    ? errorCargaDuplicados
                    : "Espera un momento mientras comprobamos tu biblioteca";
            Toast.makeText(requireContext(), mensaje, Toast.LENGTH_SHORT).show();
            return;
        }
        if (yaExiste(info.title, info.getAutor(), info.getIsbn())) {
            Toast.makeText(requireContext(), "Este libro ya está en tu biblioteca",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        BottomSheetDialog dialogo = new BottomSheetDialog(requireContext());
        View contenido = getLayoutInflater().inflate(R.layout.bottom_status, null);
        dialogo.setContentView(contenido);

        MaterialCardView porLeer = contenido.findViewById(R.id.cardPorLeer);
        MaterialCardView leyendo = contenido.findViewById(R.id.cardLeyendo);
        MaterialCardView leido = contenido.findViewById(R.id.cardLeido);
        final String[] estado = {"por_leer"};
        porLeer.setChecked(true);

        porLeer.setOnClickListener(v -> seleccionarEstado(porLeer, leyendo, leido, estado, "por_leer"));
        leyendo.setOnClickListener(v -> seleccionarEstado(porLeer, leyendo, leido, estado, "leyendo"));
        leido.setOnClickListener(v -> seleccionarEstado(porLeer, leyendo, leido, estado, "leido"));
        contenido.findViewById(R.id.btnConfirmarAgregar).setOnClickListener(v -> {
            dialogo.dismiss();
            guardarDesdeGoogle(info, estado[0]);
        });
        dialogo.show();
    }

    private void seleccionarEstado(MaterialCardView porLeer, MaterialCardView leyendo,
                                   MaterialCardView leido, String[] actual, String nuevo) {
        actual[0] = nuevo;
        porLeer.setChecked("por_leer".equals(nuevo));
        leyendo.setChecked("leyendo".equals(nuevo));
        leido.setChecked("leido".equals(nuevo));
    }

    private void guardarDesdeGoogle(VolumenInfo info, String estado) {
        if (guardando.contains(info)) return;
        Usuario usuario = new SesionManager(requireContext()).obtenerUsuario();
        if (usuario == null) return;
        guardando.add(info);
        Libro libro = new Libro();
        libro.usuarioId = usuario.id;
        libro.titulo = info.title == null ? "Sin título" : info.title;
        libro.autor = info.getAutor();
        libro.editorial = info.publisher;
        try { libro.anio = Integer.parseInt(info.getAnio()); } catch (NumberFormatException ignored) { }
        libro.totalPaginas = info.pageCount;
        libro.paginaActual = "leido".equals(estado) ? info.pageCount : 0;
        libro.isbn = info.getIsbn();
        libro.categoria = info.getCategoria();
        libro.estado = estado;
        libro.sinopsis = info.description;
        libro.portadaColor = colorPara(info.title);

        RetrofitClient.getApiService().crearLibro(libro).enqueue(new Callback<Libro>() {
            @Override
            public void onResponse(Call<Libro> call, Response<Libro> response) {
                if (!isAdded()) return;
                guardando.remove(info);
                if (response.isSuccessful()) {
                    registrarClaves(info.title, info.getAutor(), info.getIsbn());
                    adapter.marcarAgregado(info);
                    Toast.makeText(requireContext(), "Libro agregado a tu biblioteca",
                            Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(requireContext(),
                            ApiError.mensaje(response, "No se pudo agregar el libro"),
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Libro> call, Throwable t) {
                guardando.remove(info);
                if (isAdded()) Toast.makeText(requireContext(),
                        "No se pudo conectar con el servidor", Toast.LENGTH_LONG).show();
            }
        });
    }

    private String colorPara(String titulo) {
        String[] colores = {"amber", "teal", "wine", "green", "purple", "navy"};
        int hash = titulo == null ? 0 : titulo.hashCode();
        return colores[Math.floorMod(hash, colores.length)];
    }

    /**
     * Precarga identificadores persistidos. Se usa ISBN cuando existe y como
     * respaldo título+autor, para evitar altas duplicadas desde Google Books.
     */
    private void cargarClavesBiblioteca() {
        duplicadosCargados = false;
        errorCargaDuplicados = null;
        Usuario usuario = new SesionManager(requireContext()).obtenerUsuario();
        if (usuario == null) {
            errorCargaDuplicados = "No se pudo comprobar tu biblioteca";
            return;
        }
        RetrofitClient.getApiService().listarLibros(usuario.id).enqueue(new Callback<List<Libro>>() {
            @Override
            public void onResponse(Call<List<Libro>> call, Response<List<Libro>> response) {
                if (!isAdded()) return;
                if (!response.isSuccessful() || response.body() == null) {
                    errorCargaDuplicados = "No se pudo comprobar duplicados. Revisa la conexión";
                    return;
                }
                librosExistentes.clear();
                for (Libro libro : response.body()) {
                    registrarClaves(libro.titulo, libro.autor, libro.isbn);
                }
                // La precarga puede terminar después de la búsqueda; actualiza
                // también cualquier resultado que ya esté visible.
                for (VolumenInfo info : resultados) {
                    if (yaExiste(info.title, info.getAutor(), info.getIsbn())) {
                        adapter.marcarAgregado(info);
                    }
                }
                duplicadosCargados = true;
            }
            @Override
            public void onFailure(Call<List<Libro>> call, Throwable t) {
                errorCargaDuplicados = "No se pudo comprobar duplicados. Revisa la conexión";
            }
        });
    }

    private void registrarClaves(String titulo, String autor, String isbn) {
        if (isbn != null && !isbn.trim().isEmpty()) {
            librosExistentes.add(claveIsbn(isbn));
        }
        librosExistentes.add(claveTexto(titulo, autor));
    }

    private boolean yaExiste(String titulo, String autor, String isbn) {
        return (isbn != null && !isbn.trim().isEmpty()
                && librosExistentes.contains(claveIsbn(isbn)))
                || librosExistentes.contains(claveTexto(titulo, autor));
    }

    private String claveIsbn(String isbn) {
        return "isbn:" + isbn.replace("-", "").trim();
    }

    private String claveTexto(String titulo, String autor) {
        String t = titulo == null ? "" : titulo.trim().toLowerCase(Locale.ROOT);
        String a = autor == null ? "" : autor.trim().toLowerCase(Locale.ROOT);
        return "texto:" + t + "|" + a;
    }
}
