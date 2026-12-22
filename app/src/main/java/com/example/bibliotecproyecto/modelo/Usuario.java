package com.example.bibliotecproyecto.modelo;

import java.io.Serializable;

// Modelo de un usuario (lector o administrador).
public class Usuario implements Serializable {
    public int id;
    public String nombre;
    public String email;
    public String rol;   // "lector" o "admin"

    public Usuario() { }

    public Usuario(int id, String nombre, String email, String rol) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.rol = rol;
    }
}
