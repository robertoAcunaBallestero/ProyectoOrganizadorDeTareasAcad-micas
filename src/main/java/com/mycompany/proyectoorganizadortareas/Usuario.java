package com.mycompany.proyectoorganizadortareas;

public class Usuario {
    
    private final int id;
    private final String nombreUsuario;
    private final String nombreCompleto;
    private final String correo;

    public Usuario(int id, String nombreUsuario,
            String nombreCompleto, String correo) {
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
        this.nombreCompleto = nombreCompleto == null ? "" : nombreCompleto.trim();
        this.correo = correo == null ? "" : correo.trim();
    }

    public int getId() {
        return id;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getCorreo() {
        return correo;
    }

    @Override
    public String toString() {
        return nombreUsuario + " - " + nombreCompleto;
    }
}
    

