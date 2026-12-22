package com.example.bibliotecproyecto;

import android.os.Bundle;
import android.view.View;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bibliotecproyecto.api.ApiError;
import com.example.bibliotecproyecto.api.RetrofitClient;
import com.example.bibliotecproyecto.modelo.Libro;
import com.example.bibliotecproyecto.modelo.Usuario;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditarLibroActivity extends AppCompatActivity {

    private TextInputLayout tilTitulo, tilAutor;
    private TextInputEditText etTitulo, etAutor, etEditorial, etAnio, etTotalPaginas,
            etIsbn, etCategoria, etPaginaActual, etNotas;
    private Spinner spinnerEstado;
    private RatingBar ratingValoracion;
    private SwitchMaterial switchFavorito;
    private Libro libro;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar_libro);
        SystemBarsHelper.aplicar(this, findViewById(R.id.rootEditarLibro));

        tilTitulo = findViewById(R.id.tilTitulo);
        tilAutor = findViewById(R.id.tilAutor);
        etTitulo = findViewById(R.id.etTitulo);
        etAutor = findViewById(R.id.etAutor);
        etEditorial = findViewById(R.id.etEditorial);
        etAnio = findViewById(R.id.etAnio);
        etTotalPaginas = findViewById(R.id.etTotalPaginas);
        etIsbn = findViewById(R.id.etIsbn);
        etCategoria = findViewById(R.id.etCategoria);
        etPaginaActual = findViewById(R.id.etPaginaActual);
        etNotas = findViewById(R.id.etNotas);
        spinnerEstado = findViewById(R.id.spinnerEstado);
        ratingValoracion = findViewById(R.id.ratingValoracion);
        switchFavorito = findViewById(R.id.switchFavorito);

        // Si venimos de "Editar", rellenamos con el libro recibido
        libro = (Libro) getIntent().getSerializableExtra("libro");
        if (libro != null) {
            ((TextView) findViewById(R.id.tvTituloPantalla)).setText("Editar libro");
            rellenar(libro);
        } else {
            ((TextView) findViewById(R.id.tvTituloPantalla)).setText("Nuevo libro");
        }

        findViewById(R.id.btnCerrar).setOnClickListener(v -> finish());
        findViewById(R.id.btnGuardar).setOnClickListener(v -> guardar());
    }

    private void rellenar(Libro l) {
        etTitulo.setText(l.titulo);
        etAutor.setText(l.autor);
        etEditorial.setText(l.editorial);
        if (l.anio > 0) etAnio.setText(String.valueOf(l.anio));
        if (l.totalPaginas > 0) etTotalPaginas.setText(String.valueOf(l.totalPaginas));
        etIsbn.setText(l.isbn);
        etCategoria.setText(l.categoria);
        etPaginaActual.setText(String.valueOf(l.paginaActual));
        etNotas.setText(l.notas);
        ratingValoracion.setRating(l.valoracion);
        switchFavorito.setChecked(l.favorito);
        // Estado en el Spinner: 0=por leer, 1=leyendo, 2=leído
        if ("leyendo".equals(l.estado)) spinnerEstado.setSelection(1);
        else if ("leido".equals(l.estado)) spinnerEstado.setSelection(2);
        else spinnerEstado.setSelection(0);
    }

    private void guardar() {
        tilTitulo.setError(null);
        tilAutor.setError(null);

        String titulo = texto(etTitulo);
        String autor = texto(etAutor);
        int anio = numero(etAnio);
        int totalPag = numero(etTotalPaginas);
        int paginaActual = numero(etPaginaActual);

        boolean ok = true;

        if (titulo.isEmpty()) { tilTitulo.setError("El título es obligatorio"); ok = false; }
        if (autor.isEmpty()) { tilAutor.setError("El autor es obligatorio"); ok = false; }

        int anioActual = Calendar.getInstance().get(Calendar.YEAR);
        if (anio > anioActual) {
            Toast.makeText(this, "El año no puede ser futuro", Toast.LENGTH_SHORT).show();
            ok = false;
        }
        if (totalPag > 0 && paginaActual > totalPag) {
            Toast.makeText(this, "La página actual no puede superar el total", Toast.LENGTH_SHORT).show();
            ok = false;
        }

        if (!ok) return;

        if (libro == null) libro = new Libro();
        Usuario usuario = new SesionManager(this).obtenerUsuario();
        if (usuario == null) return;

        // Se actualiza el mismo objeto para conservar sinopsis y color de portada.
        libro.usuarioId = usuario.id;
        libro.titulo = titulo;
        libro.autor = autor;
        libro.editorial = texto(etEditorial);
        libro.anio = anio;
        libro.totalPaginas = totalPag;
        libro.paginaActual = paginaActual;
        libro.isbn = texto(etIsbn);
        libro.categoria = texto(etCategoria);
        int posicionEstado = spinnerEstado.getSelectedItemPosition();
        libro.estado = posicionEstado == 1 ? "leyendo" : posicionEstado == 2 ? "leido" : "por_leer";
        libro.valoracion = (int) ratingValoracion.getRating();
        libro.favorito = switchFavorito.isChecked();
        libro.notas = texto(etNotas);
        if (libro.portadaColor == null) libro.portadaColor = "amber";

        View boton = findViewById(R.id.btnGuardar);
        boton.setEnabled(false);
        Call<Libro> llamada = libro.id > 0
                ? RetrofitClient.getApiService().actualizarLibro(libro.id, libro)
                : RetrofitClient.getApiService().crearLibro(libro);
        llamada.enqueue(new Callback<Libro>() {
            @Override
            public void onResponse(Call<Libro> call, Response<Libro> response) {
                boton.setEnabled(true);
                if (response.isSuccessful()) {
                    Toast.makeText(EditarLibroActivity.this, "Libro guardado", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Toast.makeText(EditarLibroActivity.this,
                            ApiError.mensaje(response, "No se pudo guardar el libro"),
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Libro> call, Throwable t) {
                boton.setEnabled(true);
                Toast.makeText(EditarLibroActivity.this,
                        "No se pudo conectar con el servidor", Toast.LENGTH_LONG).show();
            }
        });
    }

    private String texto(TextInputEditText c) {
        return c.getText() != null ? c.getText().toString().trim() : "";
    }

    private int numero(TextInputEditText c) {
        String s = texto(c);
        if (s.isEmpty()) return 0;
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { return 0; }
    }
}
