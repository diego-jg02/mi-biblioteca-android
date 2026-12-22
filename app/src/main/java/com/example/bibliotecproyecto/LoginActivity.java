package com.example.bibliotecproyecto;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import com.example.bibliotecproyecto.api.ApiError;
import com.example.bibliotecproyecto.api.RetrofitClient;
import com.example.bibliotecproyecto.modelo.Usuario;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        // Botón "Iniciar sesión"
        findViewById(R.id.btnLogin).setOnClickListener(v -> iniciarSesion());

        // Enlace "Regístrate"
        findViewById(R.id.tvIrRegistro).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void iniciarSesion() {
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String pass = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        // Limpiar errores previos
        tilEmail.setError(null);
        tilPassword.setError(null);

        boolean ok = true;

        // Validación del correo
        if (email.isEmpty()) {
            tilEmail.setError("El correo es obligatorio");
            ok = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Correo no válido");
            ok = false;
        }

        // Validación de la contraseña
        if (pass.isEmpty()) {
            tilPassword.setError("La contraseña es obligatoria");
            ok = false;
        }

        if (!ok) return;

        View boton = findViewById(R.id.btnLogin);
        View progreso = findViewById(R.id.progressLogin);
        boton.setEnabled(false);
        progreso.setVisibility(View.VISIBLE);

        Map<String, String> datos = new HashMap<>();
        datos.put("email", email);
        datos.put("password", pass);
        RetrofitClient.getApiService().login(datos).enqueue(new Callback<Usuario>() {
            @Override
            public void onResponse(Call<Usuario> call, Response<Usuario> response) {
                boton.setEnabled(true);
                progreso.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    new SesionManager(LoginActivity.this).guardar(response.body());
                    abrirAplicacion();
                } else {
                    Toast.makeText(LoginActivity.this,
                            ApiError.mensaje(response, "No se pudo iniciar sesión"),
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Usuario> call, Throwable t) {
                boton.setEnabled(true);
                progreso.setVisibility(View.GONE);
                Toast.makeText(LoginActivity.this,
                        "No se pudo conectar con el servidor", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void abrirAplicacion() {
        SesionManager sesion = new SesionManager(this);
        Class<?> destino = sesion.esAdmin() ? AdminActivity.class : MainActivity.class;
        Intent intent = new Intent(this, destino);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
