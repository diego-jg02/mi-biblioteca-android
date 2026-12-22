package com.example.bibliotecproyecto;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bibliotecproyecto.api.ApiError;
import com.example.bibliotecproyecto.api.RetrofitClient;
import com.example.bibliotecproyecto.modelo.Usuario;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminActivity extends AppCompatActivity implements UsuarioAdapter.OnUsuarioAccion {
    private final List<Usuario> usuarios = new ArrayList<>();
    private UsuarioAdapter adapter;
    private TextView tvContador, tvVacio;
    private SesionManager sesion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sesion = new SesionManager(this);
        if (!sesion.esAdmin()) {
            finish();
            return;
        }
        setContentView(R.layout.activity_admin);
        SystemBarsHelper.aplicar(this, findViewById(R.id.rootAdmin));
        tvContador = findViewById(R.id.tvContadorUsuarios);
        tvVacio = findViewById(R.id.tvVacioUsuarios);

        RecyclerView rv = findViewById(R.id.rvUsuarios);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new UsuarioAdapter(usuarios, this);
        rv.setAdapter(adapter);

        findViewById(R.id.fabCrearUsuario).setOnClickListener(v ->
                startActivity(new Intent(this, FormUsuarioActivity.class)));
        // El administrador entra directamente a este panel, por lo que este
        // botón cierra su sesión y limpia el historial de navegación.
        findViewById(R.id.btnCerrarSesion).setOnClickListener(v -> cerrarSesion());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!sesion.esAdmin()) {
            finish();
        } else if (adapter != null) {
            cargarUsuarios();
        }
    }

    private void cargarUsuarios() {
        RetrofitClient.getApiService().listarUsuarios().enqueue(new Callback<List<Usuario>>() {
            @Override
            public void onResponse(Call<List<Usuario>> call, Response<List<Usuario>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    usuarios.clear();
                    usuarios.addAll(response.body());
                    adapter.notifyDataSetChanged();
                    actualizarContador();
                } else {
                    Toast.makeText(AdminActivity.this,
                            ApiError.mensaje(response, "No se pudieron cargar los usuarios"),
                            Toast.LENGTH_LONG).show();
                }
            }
            @Override
            public void onFailure(Call<List<Usuario>> call, Throwable t) {
                Toast.makeText(AdminActivity.this,
                        "No se pudo conectar con el servidor", Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void editar(Usuario usuario) {
        Intent intent = new Intent(this, FormUsuarioActivity.class);
        intent.putExtra("usuario", usuario);
        startActivity(intent);
    }

    @Override
    public void eliminar(Usuario usuario) {
        Usuario actual = sesion.obtenerUsuario();
        if (actual != null && actual.id == usuario.id) {
            Toast.makeText(this, "No puedes eliminar tu propia sesión", Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Eliminar usuario")
                .setMessage("¿Eliminar a \"" + usuario.nombre + "\"?")
                .setPositiveButton("Eliminar", (d, w) ->
                        RetrofitClient.getApiService().eliminarUsuario(usuario.id)
                                .enqueue(new Callback<Map<String, Boolean>>() {
                                    @Override
                                    public void onResponse(Call<Map<String, Boolean>> call,
                                                           Response<Map<String, Boolean>> response) {
                                        if (response.isSuccessful()) {
                                            cargarUsuarios();
                                            Toast.makeText(AdminActivity.this,
                                                    "Usuario eliminado", Toast.LENGTH_SHORT).show();
                                        } else {
                                            Toast.makeText(AdminActivity.this,
                                                    ApiError.mensaje(response, "No se pudo eliminar"),
                                                    Toast.LENGTH_LONG).show();
                                        }
                                    }
                                    @Override
                                    public void onFailure(Call<Map<String, Boolean>> call, Throwable t) {
                                        Toast.makeText(AdminActivity.this,
                                                "No se pudo conectar con el servidor",
                                                Toast.LENGTH_LONG).show();
                                    }
                                }))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void actualizarContador() {
        tvContador.setText(usuarios.size() + (usuarios.size() == 1 ? " usuario" : " usuarios"));
        tvVacio.setVisibility(usuarios.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void cerrarSesion() {
        sesion.cerrar();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
