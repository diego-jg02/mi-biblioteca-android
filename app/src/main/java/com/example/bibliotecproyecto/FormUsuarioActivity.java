package com.example.bibliotecproyecto;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bibliotecproyecto.modelo.Usuario;
import com.example.bibliotecproyecto.api.ApiError;
import com.example.bibliotecproyecto.api.RetrofitClient;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FormUsuarioActivity extends AppCompatActivity {

    private TextInputLayout tilNombre, tilEmail, tilPassword;
    private TextInputEditText etNombre, etEmail, etPassword;
    private Spinner spinnerRol;
    private boolean editando = false;
    private Usuario usuario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form_nuevo_usuario);
        // Respeta el recorte de cámara y las barras superior/inferior en
        // cualquier tamaño de pantalla.
        SystemBarsHelper.aplicar(this, findViewById(R.id.formUsuarioRoot));

        tilNombre = findViewById(R.id.tilNombre);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etNombre = findViewById(R.id.etNombre);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        spinnerRol = findViewById(R.id.spinnerRol);

        // Si venimos de "Editar", rellenamos los datos
        usuario = (Usuario) getIntent().getSerializableExtra("usuario");
        if (usuario != null) {
            editando = true;
            ((TextView) findViewById(R.id.tvTituloForm)).setText("Editar usuario");
            etNombre.setText(usuario.nombre);
            etEmail.setText(usuario.email);
            // La API de edición no modifica contraseñas; ocultamos el campo para
            // no hacer creer al usuario que ese dato será guardado.
            tilPassword.setVisibility(View.GONE);
            spinnerRol.setSelection("admin".equals(usuario.rol) ? 1 : 0);
        } else {
            ((TextView) findViewById(R.id.tvTituloForm)).setText("Nuevo usuario");
        }

        findViewById(R.id.btnCerrar).setOnClickListener(v -> finish());
        findViewById(R.id.btnGuardarUsuario).setOnClickListener(v -> guardar());
    }

    private void guardar() {
        tilNombre.setError(null);
        tilEmail.setError(null);
        tilPassword.setError(null);

        String nombre = texto(etNombre);
        String email = texto(etEmail);
        String pass = texto(etPassword);

        boolean ok = true;

        if (nombre.isEmpty()) { tilNombre.setError("El nombre es obligatorio"); ok = false; }

        if (email.isEmpty()) {
            tilEmail.setError("El correo es obligatorio"); ok = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Correo no válido"); ok = false;
        }

        // La contraseña solo es obligatoria al CREAR un usuario nuevo
        if (!editando && pass.isEmpty()) {
            tilPassword.setError("La contraseña es obligatoria"); ok = false;
        }

        if (!ok) return;

        // Leemos el rol elegido: posición 0 = Lector, 1 = Administrador
        String rol = spinnerRol.getSelectedItemPosition() == 1 ? "admin" : "lector";

        Map<String, String> datos = new HashMap<>();
        datos.put("nombre", nombre);
        datos.put("email", email);
        datos.put("rol", rol);
        if (!editando) datos.put("password", pass);

        View boton = findViewById(R.id.btnGuardarUsuario);
        boton.setEnabled(false);
        Call<Usuario> llamada = editando
                ? RetrofitClient.getApiService().actualizarUsuario(usuario.id, datos)
                : RetrofitClient.getApiService().crearUsuario(datos);
        llamada.enqueue(new Callback<Usuario>() {
            @Override
            public void onResponse(Call<Usuario> call, Response<Usuario> response) {
                boton.setEnabled(true);
                if (response.isSuccessful()) {
                    if (response.body() != null) {
                        SesionManager sesion = new SesionManager(FormUsuarioActivity.this);
                        Usuario actual = sesion.obtenerUsuario();
                        if (actual != null && response.body().id == actual.id) {
                            sesion.guardar(response.body());
                        }
                    }
                    Toast.makeText(FormUsuarioActivity.this,
                            "Usuario guardado", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Toast.makeText(FormUsuarioActivity.this,
                            ApiError.mensaje(response, "No se pudo guardar el usuario"),
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Usuario> call, Throwable t) {
                boton.setEnabled(true);
                Toast.makeText(FormUsuarioActivity.this,
                        "No se pudo conectar con el servidor", Toast.LENGTH_LONG).show();
            }
        });
    }

    private String texto(TextInputEditText c) {
        return c.getText() != null ? c.getText().toString().trim() : "";
    }
}
