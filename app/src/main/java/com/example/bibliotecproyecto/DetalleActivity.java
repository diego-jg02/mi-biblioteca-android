package com.example.bibliotecproyecto;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.bibliotecproyecto.modelo.Libro;
import com.example.bibliotecproyecto.api.ApiError;
import com.example.bibliotecproyecto.api.RetrofitClient;

import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DetalleActivity extends AppCompatActivity {

    private Libro libro;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle);
        SystemBarsHelper.aplicar(this, findViewById(R.id.rootDetalle));

        // Recibimos el libro que se tocó en la lista (paso de datos)
        libro = (Libro) getIntent().getSerializableExtra("libro");
        if (libro == null) libro = new Libro();

        mostrarDatos();

        // Volver
        findViewById(R.id.btnVolver).setOnClickListener(v -> finish());

        // Favorito (cambia el corazón)
        ImageView btnFav = findViewById(R.id.btnFavorito);
        btnFav.setAlpha(libro.favorito ? 1f : 0.4f);
        btnFav.setOnClickListener(v -> cambiarFavorito(btnFav));

        // Editar → abre el formulario con este libro
        findViewById(R.id.btnEditar).setOnClickListener(v -> {
            Intent intent = new Intent(this, EditarLibroActivity.class);
            intent.putExtra("libro", libro);
            startActivity(intent);
        });

        // Eliminar → confirmación
        findViewById(R.id.btnEliminar).setOnClickListener(v -> confirmarEliminar());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Al regresar del formulario recuperamos la versión guardada en MySQL.
        if (libro != null && libro.id > 0) {
            RetrofitClient.getApiService().obtenerLibro(libro.id).enqueue(new Callback<Libro>() {
                @Override
                public void onResponse(Call<Libro> call, Response<Libro> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        libro = response.body();
                        mostrarDatos();
                        ImageView fav = findViewById(R.id.btnFavorito);
                        fav.setAlpha(libro.favorito ? 1f : 0.4f);
                    }
                }

                @Override public void onFailure(Call<Libro> call, Throwable t) { }
            });
        }
    }

    private void cambiarFavorito(ImageView boton) {
        boolean anterior = libro.favorito;
        libro.favorito = !anterior;
        boton.setEnabled(false);
        RetrofitClient.getApiService().actualizarLibro(libro.id, libro).enqueue(new Callback<Libro>() {
            @Override
            public void onResponse(Call<Libro> call, Response<Libro> response) {
                boton.setEnabled(true);
                if (response.isSuccessful()) {
                    boton.setAlpha(libro.favorito ? 1f : 0.4f);
                } else {
                    libro.favorito = anterior;
                    Toast.makeText(DetalleActivity.this,
                            ApiError.mensaje(response, "No se pudo cambiar favorito"),
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Libro> call, Throwable t) {
                boton.setEnabled(true);
                libro.favorito = anterior;
                Toast.makeText(DetalleActivity.this,
                        "No se pudo conectar con el servidor", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void mostrarDatos() {
        ((TextView) findViewById(R.id.tvTitulo)).setText(libro.titulo);
        ((TextView) findViewById(R.id.tvAutor)).setText(libro.autor);
        ((TextView) findViewById(R.id.tvEditorial)).setText(vacioSi(libro.editorial));
        ((TextView) findViewById(R.id.tvAnio)).setText(libro.anio > 0 ? String.valueOf(libro.anio) : "—");
        ((TextView) findViewById(R.id.tvPaginas)).setText(libro.totalPaginas > 0 ? String.valueOf(libro.totalPaginas) : "—");
        ((TextView) findViewById(R.id.tvGenero)).setText(vacioSi(libro.categoria));
        ((TextView) findViewById(R.id.tvEstado)).setText(libro.estadoBonito());
        ((TextView) findViewById(R.id.tvValoracion)).setText(estrellas(libro.valoracion));
        ((TextView) findViewById(R.id.tvNotas)).setText(libro.notas != null && !libro.notas.isEmpty() ? libro.notas : "Sin notas.");
        ((TextView) findViewById(R.id.tvSinopsis)).setText(libro.sinopsis != null && !libro.sinopsis.isEmpty() ? libro.sinopsis : "Sin sinopsis.");

        TextView tvPortada = findViewById(R.id.tvPortada);
        tvPortada.setText(libro.titulo);
        tvPortada.setBackgroundResource(colorPortada(libro.portadaColor));

        ((TextView) findViewById(R.id.tvProgreso)).setText("Pág. " + libro.paginaActual + " de " + libro.totalPaginas);
        ProgressBar barra = findViewById(R.id.progressLibro);
        barra.setMax(libro.totalPaginas > 0 ? libro.totalPaginas : 100);
        barra.setProgress(libro.paginaActual);
    }

    private void confirmarEliminar() {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar libro")
                .setMessage("¿Seguro que quieres eliminar \"" + libro.titulo + "\"?")
                .setPositiveButton("Eliminar", (d, w) -> eliminarLibro())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void eliminarLibro() {
        RetrofitClient.getApiService().eliminarLibro(libro.id)
                .enqueue(new Callback<Map<String, Boolean>>() {
                    @Override
                    public void onResponse(Call<Map<String, Boolean>> call,
                                           Response<Map<String, Boolean>> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(DetalleActivity.this,
                                    "Libro eliminado", Toast.LENGTH_SHORT).show();
                            setResult(RESULT_OK);
                            finish();
                        } else {
                            Toast.makeText(DetalleActivity.this,
                                    ApiError.mensaje(response, "No se pudo eliminar el libro"),
                                    Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Map<String, Boolean>> call, Throwable t) {
                        Toast.makeText(DetalleActivity.this,
                                "No se pudo conectar con el servidor", Toast.LENGTH_LONG).show();
                    }
                });
    }

    private String vacioSi(String s) { return (s == null || s.isEmpty()) ? "—" : s; }

    private String estrellas(int v) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5; i++) sb.append(i < v ? "★" : "☆");
        return sb.toString();
    }

    private int colorPortada(String color) {
        if (color == null) return R.drawable.bg_portada;
        switch (color) {
            case "teal":   return R.drawable.bg_cover_teal;
            case "wine":   return R.drawable.bg_cover_wine;
            case "green":  return R.drawable.bg_cover_green;
            case "purple": return R.drawable.bg_cover_purple;
            case "navy":   return R.drawable.bg_cover_navy;
            default:        return R.drawable.bg_portada;
        }
    }
}
