package com.example.bibliotecproyecto;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bibliotecproyecto.modelo.Usuario;

import java.util.List;

// Muestra cada usuario en el panel de administrador.
public class UsuarioAdapter extends RecyclerView.Adapter<UsuarioAdapter.ViewHolder> {

    public interface OnUsuarioAccion {
        void editar(Usuario usuario);
        void eliminar(Usuario usuario);
    }

    private final List<Usuario> usuarios;
    private final OnUsuarioAccion listener;

    public UsuarioAdapter(List<Usuario> usuarios, OnUsuarioAccion listener) {
        this.usuarios = usuarios;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_usuario, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Usuario u = usuarios.get(position);

        h.tvNombre.setText(u.nombre);
        h.tvEmail.setText(u.email);
        h.tvRol.setText(u.rol);
        // Inicial del nombre para el avatar
        h.tvInicial.setText(u.nombre != null && !u.nombre.isEmpty()
                ? u.nombre.substring(0, 1).toUpperCase() : "?");

        h.btnEditar.setOnClickListener(v -> { if (listener != null) listener.editar(u); });
        h.btnEliminar.setOnClickListener(v -> { if (listener != null) listener.eliminar(u); });
    }

    @Override
    public int getItemCount() {
        return usuarios.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvInicial, tvNombre, tvEmail, tvRol;
        ImageView btnEditar, btnEliminar;

        ViewHolder(@NonNull View v) {
            super(v);
            tvInicial = v.findViewById(R.id.tvInicial);
            tvNombre = v.findViewById(R.id.tvNombre);
            tvEmail = v.findViewById(R.id.tvEmail);
            tvRol = v.findViewById(R.id.tvRol);
            btnEditar = v.findViewById(R.id.btnEditarUsuario);
            btnEliminar = v.findViewById(R.id.btnEliminarUsuario);
        }
    }
}
