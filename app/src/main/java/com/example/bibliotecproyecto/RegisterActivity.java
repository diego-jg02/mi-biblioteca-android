package com.example.bibliotecproyecto;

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

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilNombre, tilEmail, tilPassword, tilPassword2;
    private TextInputEditText etNombre, etEmail, etPassword, etPassword2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        tilNombre = findViewById(R.id.tilNombre);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        tilPassword2 = findViewById(R.id.tilPassword2);
        etNombre = findViewById(R.id.etNombre);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etPassword2 = findViewById(R.id.etPassword2);

        findViewById(R.id.btnRegistrar).setOnClickListener(v -> registrar());

        // "Inicia sesión" → volver al login
        findViewById(R.id.tvIrLogin).setOnClickListener(v -> finish());
    }

    private void registrar() {
        String nombre = texto(etNombre);
        String email = texto(etEmail);
        String pass = texto(etPassword);
        String pass2 = texto(etPassword2);

        tilNombre.setError(null);
        tilEmail.setError(null);
        tilPassword.setError(null);
        tilPassword2.setError(null);

        boolean ok = true;

        if (nombre.isEmpty()) { tilNombre.setError("El nombre es obligatorio"); ok = false; }

        if (email.isEmpty()) {
            tilEmail.setError("El correo es obligatorio"); ok = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Correo no válido"); ok = false;
        }

        if (pass.length() < 4) { tilPassword.setError("Mínimo 4 caracteres"); ok = false; }

        if (!pass2.equals(pass)) { tilPassword2.setError("Las contraseñas no coinciden"); ok = false; }

        if (!ok) return;

        View boton = findViewById(R.id.btnRegistrar);
        View progreso = findViewById(R.id.progressRegister);
        boton.setEnabled(false);
        progreso.setVisibility(View.VISIBLE);

        Map<String, String> datos = new HashMap<>();
        datos.put("nombre", nombre);
        datos.put("email", email);
        datos.put("password", pass);
        RetrofitClient.getApiService().registrar(datos).enqueue(new Callback<Usuario>() {
            @Override
            public void onResponse(Call<Usuario> call, Response<Usuario> response) {
                boton.setEnabled(true);
                progreso.setVisibility(View.GONE);
                if (response.isSuccessful()) {
                    Toast.makeText(RegisterActivity.this,
                            "Cuenta creada. Ahora inicia sesión.", Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    Toast.makeText(RegisterActivity.this,
                            ApiError.mensaje(response, "No se pudo crear la cuenta"),
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Usuario> call, Throwable t) {
                boton.setEnabled(true);
                progreso.setVisibility(View.GONE);
                Toast.makeText(RegisterActivity.this,
                        "No se pudo conectar con el servidor", Toast.LENGTH_LONG).show();
            }
        });
    }

    private String texto(TextInputEditText campo) {
        return campo.getText() != null ? campo.getText().toString().trim() : "";
    }
}
