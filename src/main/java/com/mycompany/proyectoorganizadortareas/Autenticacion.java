package com.mycompany.proyectoorganizadortareas;

import java.sql.SQLException;

public class Autenticacion {


    private static Usuario usuarioActivo;

    private Autenticacion() {
    }

    public static Usuario getUsuarioActivo() {
        return usuarioActivo;
    }

    public static boolean iniciarSesion(String nombreUsuario, String contrasena)
            throws SQLException {
        if (nombreUsuario == null || nombreUsuario.isBlank()
                || contrasena == null || contrasena.isEmpty()) {
            return false;
        }
        Usuario usuario = RepositorioUsuarios.validar(
                nombreUsuario.trim(), contrasena);
        if (usuario == null) {
            return false;
        }
        usuarioActivo = usuario;
        ConexionBD.setUsuarioIdActivo(usuario.getId());
        return true;
    }

    public static void cerrarSesion() {
        usuarioActivo = null;
    }

    public static String registrarUsuario(String nombreUsuario,
            String nombreCompleto, String correo,
            String contrasena, String confirmacion) throws SQLException {
        if (nombreUsuario.isBlank() || nombreCompleto.isBlank()) {
            return "El usuario y el nombre completo son obligatorios.";
        }
        if (nombreUsuario.trim().length() < 3) {
            return "El usuario debe tener al menos 3 caracteres.";
        }
        if (!correo.isBlank() && !correo.contains("@")) {
            return "El correo no es válido.";
        }
        if (contrasena.length() < 6) {
            return "La contraseña debe tener al menos 6 caracteres.";
        }
        if (!contrasena.equals(confirmacion)) {
            return "Las contraseñas no coinciden.";
        }
        if (RepositorioUsuarios.existe(nombreUsuario.trim())) {
            return "Ese nombre de usuario ya existe.";
        }
        RepositorioUsuarios.registrar(nombreUsuario.trim(),
                nombreCompleto.trim(), correo.trim(), contrasena);
        return null;
    }
}
    

