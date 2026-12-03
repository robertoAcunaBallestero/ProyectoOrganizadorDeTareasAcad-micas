package com.mycompany.proyectoorganizadortareas;

public class Usuario {

    private final int id;
    private final String nombreUsuario;
    private final String correo;

    public Usuario(int id, String nombreUsuario, String correo) {
        if (id <= 0) {
            throw new IllegalArgumentException(
                    "El ID de usuario debe ser mayor que cero.");
        }
        if (nombreUsuario == null || nombreUsuario.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre de usuario es obligatorio.");
        }
        this.id = id;
        this.nombreUsuario = nombreUsuario.trim();
        this.correo = correo == null ? "" : correo.trim();
    }

    public int getId() {
        return id;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getCorreo() {
        return correo;
    }

    @Override
    public String toString() {
        return correo.isBlank() ? nombreUsuario : nombreUsuario + " (" + correo + ")";
    }
}