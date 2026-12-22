package com.example.bibliotecproyecto.ui;

import android.content.Intent;
import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.bibliotecproyecto.AdminActivity;
import com.example.bibliotecproyecto.LoginActivity;
import com.example.bibliotecproyecto.R;
import com.example.bibliotecproyecto.SesionManager;
import com.example.bibliotecproyecto.api.ApiError;
import com.example.bibliotecproyecto.api.RetrofitClient;
import com.example.bibliotecproyecto.modelo.Libro;
import com.example.bibliotecproyecto.modelo.Usuario;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PerfilFragment extends Fragment {
    private ImageView ivAvatarFoto;
    private TextView tvAvatar;
    private TextInputEditText etNombre, etEmail;
    private TextView tvTotal, tvLeidos, tvFavoritos;
    private SesionManager sesion;
    private Usuario usuario;

    private final ActivityResultLauncher<PickVisualMediaRequest> selectorFoto =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) mostrarFoto(uri);
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View vista = inflater.inflate(R.layout.fragment_perfil, container, false);
        sesion = new SesionManager(requireContext());
        usuario = sesion.obtenerUsuario();

        ivAvatarFoto = vista.findViewById(R.id.ivAvatarFoto);
        tvAvatar = vista.findViewById(R.id.tvAvatar);
        etNombre = vista.findViewById(R.id.etNombrePerfil);
        etEmail = vista.findViewById(R.id.etEmailPerfil);
        tvTotal = vista.findViewById(R.id.tvPerfilTotal);
        tvLeidos = vista.findViewById(R.id.tvPerfilLeidos);
        tvFavoritos = vista.findViewById(R.id.tvPerfilFavoritos);

        if (usuario != null) {
            etNombre.setText(usuario.nombre);
            etEmail.setText(usuario.email);
            tvAvatar.setText(usuario.nombre == null || usuario.nombre.isEmpty()
                    ? "?" : usuario.nombre.substring(0, 1).toUpperCase());
            ((TextView) vista.findViewById(R.id.tvRol)).setText(
                    "admin".equals(usuario.rol) ? "Administrador" : "Lector");
            String foto = requireContext().getSharedPreferences("perfil_fotos", Context.MODE_PRIVATE)
                    .getString("foto_" + usuario.id, null);
            if (foto != null) {
                try { mostrarFoto(Uri.parse(foto)); } catch (RuntimeException ignored) { }
            }
        }

        vista.findViewById(R.id.btnCambiarFoto).setOnClickListener(v ->
                selectorFoto.launch(new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build()));

        TextInputLayout tilNombre = vista.findViewById(R.id.tilNombrePerfil);
        TextInputLayout tilEmail = vista.findViewById(R.id.tilEmailPerfil);
        vista.findViewById(R.id.btnGuardarPerfil).setOnClickListener(v ->
                guardarPerfil(tilNombre, tilEmail));

        View btnAdmin = vista.findViewById(R.id.btnPanelAdmin);
        btnAdmin.setVisibility(sesion.esAdmin() ? View.VISIBLE : View.GONE);
        btnAdmin.setOnClickListener(v -> startActivity(new Intent(getContext(), AdminActivity.class)));
        vista.findViewById(R.id.btnCerrarSesion).setOnClickListener(v -> cerrarSesion());
        return vista;
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarEstadisticas();
    }

    private void guardarPerfil(TextInputLayout tilNombre, TextInputLayout tilEmail) {
        tilNombre.setError(null);
        tilEmail.setError(null);
        String nombre = texto(etNombre);
        String email = texto(etEmail);
        if (nombre.isEmpty()) { tilNombre.setError("El nombre es obligatorio"); return; }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Correo no válido");
            return;
        }
        Map<String, String> datos = new HashMap<>();
        datos.put("nombre", nombre);
        datos.put("email", email);
        datos.put("rol", usuario.rol);
        RetrofitClient.getApiService().actualizarUsuario(usuario.id, datos)
                .enqueue(new Callback<Usuario>() {
                    @Override
                    public void onResponse(Call<Usuario> call, Response<Usuario> response) {
                        if (!isAdded()) return;
                        if (response.isSuccessful() && response.body() != null) {
                            usuario = response.body();
                            sesion.guardar(usuario);
                            tvAvatar.setText(nombre.substring(0, 1).toUpperCase());
                            Toast.makeText(requireContext(), "Perfil guardado", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(requireContext(),
                                    ApiError.mensaje(response, "No se pudo guardar el perfil"),
                                    Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Usuario> call, Throwable t) {
                        if (isAdded()) Toast.makeText(requireContext(),
                                "No se pudo conectar con el servidor", Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void cargarEstadisticas() {
        if (usuario == null) return;
        RetrofitClient.getApiService().listarLibros(usuario.id).enqueue(new Callback<List<Libro>>() {
            @Override
            public void onResponse(Call<List<Libro>> call, Response<List<Libro>> response) {
                if (!isAdded() || !response.isSuccessful() || response.body() == null) return;
                int leidos = 0, favoritos = 0;
                for (Libro libro : response.body()) {
                    if ("leido".equals(libro.estado)) leidos++;
                    if (libro.favorito) favoritos++;
                }
                tvTotal.setText(String.valueOf(response.body().size()));
                tvLeidos.setText(String.valueOf(leidos));
                tvFavoritos.setText(String.valueOf(favoritos));
            }
            @Override public void onFailure(Call<List<Libro>> call, Throwable t) { }
        });
    }

    private String texto(TextInputEditText campo) {
        return campo.getText() == null ? "" : campo.getText().toString().trim();
    }

    private void mostrarFoto(Uri uri) {
        if (usuario != null) {
            // El URI se asocia al usuario; si el proveedor permite permiso
            // persistente, se conserva también después de reiniciar la app.
            try {
                requireContext().getContentResolver().takePersistableUriPermission(
                        uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (SecurityException ignored) { }
            requireContext().getSharedPreferences("perfil_fotos", Context.MODE_PRIVATE)
                    .edit().putString("foto_" + usuario.id, uri.toString()).apply();
        }
        ivAvatarFoto.setImageURI(uri);
        ivAvatarFoto.setVisibility(View.VISIBLE);
        tvAvatar.setVisibility(View.GONE);
    }

    private void cerrarSesion() {
        sesion.cerrar();
        Intent intent = new Intent(getActivity(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
