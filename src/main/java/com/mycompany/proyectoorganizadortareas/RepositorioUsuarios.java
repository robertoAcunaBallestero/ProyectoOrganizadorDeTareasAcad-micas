package com.mycompany.proyectoorganizadortareas;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

public class RepositorioUsuarios {
    
    private RepositorioUsuarios() {
    }

    public static String calcularHash(String contrasena) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(
                    contrasena.getBytes(StandardCharsets.UTF_8));
            StringBuilder texto = new StringBuilder();
            for (byte b : bytes) {
                texto.append(String.format("%02x", b));
            }
            return texto.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible.", e);
        }
    }

    public static Usuario validar(String nombreUsuario, String contrasena)
            throws SQLException {
        String sql = "SELECT UsuarioId, NombreUsuario, NombreCompleto, Correo "
                + "FROM dbo.Usuarios "
                + "WHERE NombreUsuario = ? AND ContrasenaHash = ? AND Activo = 1";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, nombreUsuario);
            consulta.setString(2, calcularHash(contrasena));
            try (ResultSet resultado = consulta.executeQuery()) {
                if (resultado.next()) {
                    return new Usuario(
                            resultado.getInt("UsuarioId"),
                            resultado.getString("NombreUsuario"),
                            resultado.getString("NombreCompleto"),
                            resultado.getString("Correo"));
                }
            }
        }
        return null;
    }

    public static boolean existe(String nombreUsuario) throws SQLException {
        String sql = "SELECT 1 FROM dbo.Usuarios WHERE NombreUsuario = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, nombreUsuario);
            try (ResultSet resultado = consulta.executeQuery()) {
                return resultado.next();
            }
        }
    }

    public static void registrar(String nombreUsuario, String nombreCompleto,
            String correo, String contrasena) throws SQLException {
        String sql = "INSERT INTO dbo.Usuarios "
                + "(NombreUsuario, NombreCompleto, Correo, ContrasenaHash) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, nombreUsuario);
            consulta.setString(2, nombreCompleto);
            if (correo == null || correo.isBlank()) {
                consulta.setNull(3, Types.NVARCHAR);
            } else {
                consulta.setString(3, correo);
            }
            consulta.setString(4, calcularHash(contrasena));
            consulta.executeUpdate();
        }
    }
    
}
