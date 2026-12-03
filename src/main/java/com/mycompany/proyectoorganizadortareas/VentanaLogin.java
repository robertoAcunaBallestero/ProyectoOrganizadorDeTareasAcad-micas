package com.mycompany.proyectoorganizadortareas;

import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.util.prefs.Preferences;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class VentanaLogin extends JFrame {

    private static final Color FONDO = new Color(244, 247, 252);
    private static final Color AZUL = new Color(28, 49, 88);
    private static final Color AZUL_CLARO = new Color(53, 86, 145);
    private static final Color TEXTO = new Color(31, 41, 55);
    private static final Color GRIS = new Color(107, 114, 128);
    private static final Color BORDE = new Color(148, 163, 184);
    private static final Color PRINCIPAL = new Color(219, 234, 254);
    private static final Color PRINCIPAL_HOVER = new Color(191, 219, 254);
    private static final Color PRINCIPAL_BORDE = new Color(30, 64, 175);
    private static final Color SECUNDARIO = Color.WHITE;
    private static final Color SECUNDARIO_HOVER = new Color(241, 245, 249);
    private static final Color PELIGRO = new Color(185, 28, 28);
    private static final Color EXITO = new Color(21, 128, 61);

    private static final String PREF_RECORDAR = "academia_recordar_credenciales";
    private static final String PREF_USUARIO = "academia_usuario";
    private static final String PREF_CLAVE = "academia_contrasena";

    private final Preferences prefs = Preferences.userNodeForPackage(VentanaLogin.class);
    private final JTextField usuario = new JTextField(20);
    private final JPasswordField contrasena = new JPasswordField(20);
    private final JCheckBox recordarCredenciales = new JCheckBox("Recordar credenciales");
    private final JLabel aviso = new JLabel(" ");
    private char ecoContrasena;

    public VentanaLogin() {
        super("ACADEMIA 2.0 | Iniciar sesión");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(880, 560);
        setResizable(false);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        ecoContrasena = contrasena.getEchoChar();

        add(crearPanelMarca(), BorderLayout.WEST);
        add(crearFormulario(), BorderLayout.CENTER);

        cargarCredencialesGuardadas();
    }

    private JPanel crearPanelMarca() {
        JPanel marca = new JPanel();
        marca.setBackground(AZUL);
        marca.setPreferredSize(new Dimension(310, 0));
        marca.setBorder(new EmptyBorder(36, 30, 28, 26));
        marca.setLayout(new BoxLayout(marca, BoxLayout.Y_AXIS));

        JLabel insignia = new JLabel("ORGANIZADOR ACADÉMICO");
        insignia.setFont(new Font("SansSerif", Font.BOLD, 11));
        insignia.setForeground(new Color(147, 197, 253));
        insignia.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titulo = new JLabel("ACADEMIA 2.0");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 28));
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitulo = new JLabel("<html>Organizá tus materias, entregas y pendientes en un solo lugar.</html>");
        subtitulo.setForeground(new Color(203, 213, 225));
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitulo.setMaximumSize(new Dimension(250, 60));

        JPanel tarjetaInfo = new JPanel();
        tarjetaInfo.setBackground(AZUL_CLARO);
        tarjetaInfo.setBorder(new EmptyBorder(14, 14, 14, 14));
        tarjetaInfo.setLayout(new BoxLayout(tarjetaInfo, BoxLayout.Y_AXIS));
        tarjetaInfo.setAlignmentX(Component.LEFT_ALIGNMENT);
        tarjetaInfo.setMaximumSize(new Dimension(250, 110));

        JLabel item1 = new JLabel("• Acceso seguro por usuario");
        item1.setForeground(Color.WHITE);
        item1.setFont(new Font("SansSerif", Font.PLAIN, 13));
        JLabel item2 = new JLabel("• Sincronizado con SQL Server");
        item2.setForeground(Color.WHITE);
        item2.setFont(new Font("SansSerif", Font.PLAIN, 13));
        JLabel item3 = new JLabel("• Seguimiento diario de tareas");
        item3.setForeground(Color.WHITE);
        item3.setFont(new Font("SansSerif", Font.PLAIN, 13));

        tarjetaInfo.add(item1);
        tarjetaInfo.add(Box.createVerticalStrut(6));
        tarjetaInfo.add(item2);
        tarjetaInfo.add(Box.createVerticalStrut(6));
        tarjetaInfo.add(item3);

        JLabel pie = new JLabel("SC-250  |  Java + Swing");
        pie.setForeground(new Color(148, 163, 184));
        pie.setFont(new Font("SansSerif", Font.PLAIN, 12));
        pie.setAlignmentX(Component.LEFT_ALIGNMENT);

        marca.add(insignia);
        marca.add(Box.createVerticalStrut(6));
        marca.add(titulo);
        marca.add(Box.createVerticalStrut(10));
        marca.add(subtitulo);
        marca.add(Box.createVerticalStrut(24));
        marca.add(tarjetaInfo);
        marca.add(Box.createVerticalGlue());
        marca.add(pie);
        return marca;
    }

    private JPanel crearFormulario() {
        JPanel lado = new JPanel(new GridBagLayout());
        lado.setBackground(FONDO);

        JPanel caja = new JPanel();
        caja.setBackground(Color.WHITE);
        caja.setLayout(new BoxLayout(caja, BoxLayout.Y_AXIS));
        caja.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE),
                new EmptyBorder(24, 30, 22, 30)));
        caja.setPreferredSize(new Dimension(420, 468));

        JLabel h1 = new JLabel("Iniciar sesión");
        h1.setFont(new Font("SansSerif", Font.BOLD, 25));
        h1.setForeground(TEXTO);
        h1.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel h2 = new JLabel("Ingresá con tu alias de usuario para continuar.");
        h2.setFont(new Font("SansSerif", Font.PLAIN, 13));
        h2.setForeground(GRIS);
        h2.setAlignmentX(Component.LEFT_ALIGNMENT);

        estilizarCampo(usuario);
        estilizarCampo(contrasena);

        JLabel pistaUsuario = pista("Tu nombre de acceso o alias (ej. estudiante01).");
        JLabel pistaClave = pista("Ingresá la contraseña de tu cuenta.");

        JCheckBox mostrarClave = new JCheckBox("Mostrar contraseña");
        mostrarClave.setFont(new Font("SansSerif", Font.PLAIN, 12));
        mostrarClave.setForeground(GRIS);
        mostrarClave.setOpaque(false);
        mostrarClave.setFocusPainted(false);
        mostrarClave.setAlignmentX(Component.LEFT_ALIGNMENT);
        mostrarClave.addActionListener(e ->
                contrasena.setEchoChar(mostrarClave.isSelected() ? (char) 0 : ecoContrasena));

        recordarCredenciales.setFont(new Font("SansSerif", Font.PLAIN, 12));
        recordarCredenciales.setForeground(TEXTO);
        recordarCredenciales.setOpaque(false);
        recordarCredenciales.setFocusPainted(false);
        recordarCredenciales.setAlignmentX(Component.LEFT_ALIGNMENT);

        aviso.setFont(new Font("SansSerif", Font.PLAIN, 12));
        aviso.setForeground(PELIGRO);
        aviso.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton ingresar = boton("Ingresar", PRINCIPAL, PRINCIPAL_HOVER, Color.BLACK, PRINCIPAL_BORDE);
        JButton crear = boton("Crear cuenta", SECUNDARIO, SECUNDARIO_HOVER, Color.BLACK, BORDE);
        ingresar.addActionListener(e -> iniciarSesion());
        crear.addActionListener(e -> crearCuenta());

        JPanel botones = new JPanel(new GridLayout(1, 2, 12, 0));
        botones.setOpaque(false);
        botones.setAlignmentX(Component.LEFT_ALIGNMENT);
        botones.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        botones.add(ingresar);
        botones.add(crear);

        getRootPane().setDefaultButton(ingresar);

        caja.add(h1);
        caja.add(Box.createVerticalStrut(4));
        caja.add(h2);
        caja.add(Box.createVerticalStrut(16));
        caja.add(etiqueta("Usuario (alias de acceso)"));
        caja.add(Box.createVerticalStrut(5));
        caja.add(usuario);
        caja.add(Box.createVerticalStrut(3));
        caja.add(pistaUsuario);
        caja.add(Box.createVerticalStrut(11));
        caja.add(etiqueta("Contraseña"));
        caja.add(Box.createVerticalStrut(5));
        caja.add(contrasena);
        caja.add(Box.createVerticalStrut(3));
        caja.add(pistaClave);
        caja.add(Box.createVerticalStrut(8));
        caja.add(mostrarClave);
        caja.add(Box.createVerticalStrut(4));
        caja.add(recordarCredenciales);
        caja.add(Box.createVerticalStrut(8));
        caja.add(aviso);
        caja.add(Box.createVerticalStrut(10));
        caja.add(botones);

        lado.add(caja);
        return lado;
    }

    private void cargarCredencialesGuardadas() {
        boolean recordar = prefs.getBoolean(PREF_RECORDAR, false);
        recordarCredenciales.setSelected(recordar);
        if (recordar) {
            usuario.setText(prefs.get(PREF_USUARIO, ""));
            contrasena.setText(prefs.get(PREF_CLAVE, ""));
        } else {
            usuario.setText("");
            contrasena.setText("");
        }
    }

    private void guardarPreferenciaCredenciales(String alias, String clave) {
        if (recordarCredenciales.isSelected()) {
            prefs.putBoolean(PREF_RECORDAR, true);
            prefs.put(PREF_USUARIO, alias.trim());
            prefs.put(PREF_CLAVE, clave);
        } else {
            prefs.putBoolean(PREF_RECORDAR, false);
            prefs.remove(PREF_USUARIO);
            prefs.remove(PREF_CLAVE);
        }
    }

    private JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("SansSerif", Font.BOLD, 13));
        l.setForeground(TEXTO);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JLabel pista(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("SansSerif", Font.PLAIN, 11));
        l.setForeground(GRIS);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private void estilizarCampo(JTextField campo) {
        campo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        campo.setBackground(Color.WHITE);
        campo.setForeground(TEXTO);
        campo.setCaretColor(PRINCIPAL_BORDE);
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE),
                new EmptyBorder(8, 10, 8, 10)));
    }

    private JButton boton(String texto, Color fondo, Color hover, Color frente, Color borde) {
        JButton b = new JButton(texto);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setBackground(fondo);
        b.setForeground(frente);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setContentAreaFilled(true);
        b.setBorderPainted(true);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borde, 1),
                new EmptyBorder(10, 14, 10, 14)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                b.setBackground(hover);
                b.setForeground(frente);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                b.setBackground(fondo);
                b.setForeground(frente);
            }
        });
        return b;
    }

    private void iniciarSesion() {
        String alias = usuario.getText();
        String clave = new String(contrasena.getPassword());
        if (alias.isBlank() || clave.isEmpty()) {
            aviso.setForeground(PELIGRO);
            aviso.setText("Escribí tu usuario y tu contraseña.");
            return;
        }
        try {
            if (!Autenticacion.iniciarSesion(alias, clave)) {
                aviso.setForeground(PELIGRO);
                aviso.setText("Usuario o contraseña incorrectos.");
                contrasena.setText("");
                contrasena.requestFocusInWindow();
                return;
            }
        } catch (SQLException error) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo conectar con SQL Server.\nDetalle: "
                    + error.getMessage(),
                    "Atención: error de conexión", JOptionPane.ERROR_MESSAGE);
            return;
        }
        guardarPreferenciaCredenciales(alias, clave);
        new ProyectoOrganizadorTareas().setVisible(true);
        dispose();
    }

    private void crearCuenta() {
        JTextField nuevoUsuario = new JTextField(20);
        JTextField correo = new JTextField(20);
        JPasswordField clave = new JPasswordField(20);
        JPasswordField repetir = new JPasswordField(20);

        estilizarCampo(nuevoUsuario);
        estilizarCampo(correo);
        estilizarCampo(clave);
        estilizarCampo(repetir);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(14, 14, 14, 14));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0;
        g.gridy = 0;
        g.gridwidth = 2;
        JLabel guia = new JLabel("<html><b>Elegí un alias o nombre de usuario</b> para iniciar sesión (no es cédula; ej. <i>estudiante01</i>).</html>");
        guia.setFont(new Font("SansSerif", Font.PLAIN, 12));
        guia.setForeground(TEXTO);
        panel.add(guia, g);

        g.gridwidth = 1;
        agregarCampo(panel, g, 1, "Usuario (alias) *", nuevoUsuario,
                "Mínimo 3 caracteres, sin depender de cédula.");
        agregarCampo(panel, g, 3, "Correo (opcional)", correo,
                "Podés dejarlo vacío o escribir ej. alumno@correo.com.");
        agregarCampo(panel, g, 5, "Contraseña *", clave,
                "Mínimo 6 caracteres.");
        agregarCampo(panel, g, 7, "Repetir contraseña *", repetir,
                "Debe coincidir exactamente con la contraseña.");

        while (true) {
            int opcion = JOptionPane.showConfirmDialog(this, panel,
                    "Crear cuenta — ACADEMIA 2.0", JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (opcion != JOptionPane.OK_OPTION) {
                return;
            }
            try {
                String error = Autenticacion.registrarUsuario(
                        nuevoUsuario.getText(),
                        correo.getText(),
                        new String(clave.getPassword()),
                        new String(repetir.getPassword()));
                if (error == null) {
                    usuario.setText(nuevoUsuario.getText().trim());
                    contrasena.setText("");
                    aviso.setForeground(EXITO);
                    aviso.setText("Cuenta creada. Ya podés iniciar sesión.");
                    contrasena.requestFocusInWindow();
                    return;
                }
                JOptionPane.showMessageDialog(this, error,
                        "Validación", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this,
                        "No se pudo crear la cuenta en SQL Server.\nDetalle: "
                        + e.getMessage(),
                        "Atención: error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
    }

    private void agregarCampo(JPanel panel, GridBagConstraints g, int filaBase,
            String textoEtiqueta, Component campo, String textoAyuda) {
        g.gridx = 0;
        g.gridy = filaBase;
        g.weightx = 0;
        JLabel lbl = new JLabel(textoEtiqueta);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(TEXTO);
        panel.add(lbl, g);

        g.gridx = 1;
        g.weightx = 1;
        panel.add(campo, g);

        g.gridx = 1;
        g.gridy = filaBase + 1;
        g.insets = new Insets(0, 6, 8, 6);
        JLabel ayuda = new JLabel(textoAyuda);
        ayuda.setFont(new Font("SansSerif", Font.PLAIN, 11));
        ayuda.setForeground(GRIS);
        panel.add(ayuda, g);
        g.insets = new Insets(4, 6, 4, 6);
    }
}