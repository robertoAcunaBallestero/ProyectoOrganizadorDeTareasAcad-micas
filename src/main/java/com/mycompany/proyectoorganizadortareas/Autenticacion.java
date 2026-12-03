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
        ConexionBD.limpiarUsuarioIdActivo();
    }

    public static String registrarUsuario(String nombreUsuario, String correo,
            String contrasena, String confirmacion) throws SQLException {
        String usuarioLimpio = nombreUsuario == null ? "" : nombreUsuario.trim();
        String correoLimpio = correo == null ? "" : correo.trim();
        String clave = contrasena == null ? "" : contrasena;
        String claveConfirmacion = confirmacion == null ? "" : confirmacion;

        if (usuarioLimpio.isBlank()) {
            return "El nombre de usuario es obligatorio.";
        }
        if (usuarioLimpio.length() < 3) {
            return "El usuario debe tener al menos 3 caracteres.";
        }
        if (!correoLimpio.isBlank() && !correoLimpio.contains("@")) {
            return "El correo no es válido.";
        }
        if (clave.length() < 6) {
            return "La contraseña debe tener al menos 6 caracteres.";
        }
        if (!clave.equals(claveConfirmacion)) {
            return "Las contraseñas no coinciden.";
        }
        if (RepositorioUsuarios.existe(usuarioLimpio)) {
            return "Ese nombre de usuario ya existe.";
        }

        RepositorioUsuarios.registrar(usuarioLimpio, correoLimpio, clave);
        return null;
    }
}