package com.mycompany.proyectoorganizadortareas;

import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class VentanaLogin extends JFrame {

    private static final Color FONDO = new Color(246, 248, 252);
    private static final Color AZUL = new Color(33, 53, 91);
    private static final Color TEXTO = new Color(37, 49, 68);
    private static final Color GRIS = new Color(105, 116, 135);
    private static final Color BORDE = new Color(160, 178, 214);
    private static final Color PRINCIPAL = new Color(204, 220, 250);
    private static final Color PRINCIPAL_HOVER = new Color(179, 202, 246);
    private static final Color SECUNDARIO = new Color(221, 229, 245);
    private static final Color SECUNDARIO_HOVER = new Color(204, 216, 240);
    private static final Color PELIGRO = new Color(214, 74, 74);

    private final JTextField usuario = new JTextField(20);
    private final JPasswordField contrasena = new JPasswordField(20);
    private final JLabel aviso = new JLabel(" ");

    public VentanaLogin() {
        super("ACADEMIA 2.0 | Iniciar sesión");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(820, 500);
        setResizable(false);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(crearPanelMarca(), BorderLayout.WEST);
        add(crearFormulario(), BorderLayout.CENTER);
    }

    // Panel azul de la izquierda, igual a la barra lateral de la aplicación.
    private JPanel crearPanelMarca() {
        JPanel marca = new JPanel();
        marca.setBackground(AZUL);
        marca.setPreferredSize(new Dimension(300, 0));
        marca.setBorder(new EmptyBorder(32, 28, 20, 16));
        marca.setLayout(new BoxLayout(marca, BoxLayout.Y_AXIS));
        JLabel titulo = new JLabel("ACADEMIA 2.0");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 26));
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel subtitulo = new JLabel("Organizador personal");
        subtitulo.setForeground(new Color(184, 201, 234));
        subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel pie = new JLabel("SC-250  |  Java + Swing");
        pie.setForeground(new Color(184, 201, 234));
        pie.setAlignmentX(Component.LEFT_ALIGNMENT);
        marca.add(Box.createVerticalGlue());
        marca.add(titulo);
        marca.add(Box.createVerticalStrut(8));
        marca.add(subtitulo);
        marca.add(Box.createVerticalGlue());
        marca.add(pie);
        return marca;
    }

    private JPanel crearFormulario() {
        JPanel lado = new JPanel(new GridBagLayout());
        lado.setBackground(FONDO);
        JPanel caja = new JPanel();
        caja.setOpaque(false);
        caja.setLayout(new BoxLayout(caja, BoxLayout.Y_AXIS));
        caja.setPreferredSize(new Dimension(340, 340));

        JLabel h1 = new JLabel("Iniciar sesión");
        h1.setFont(new Font("SansSerif", Font.BOLD, 27));
        h1.setForeground(TEXTO);
        h1.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel h2 = new JLabel("Ingresá para ver tus materias y tareas.");
        h2.setForeground(GRIS);
        h2.setAlignmentX(Component.LEFT_ALIGNMENT);

        estilizarCampo(usuario);
        estilizarCampo(contrasena);
        aviso.setForeground(PELIGRO);
        aviso.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton ingresar = boton("Ingresar", PRINCIPAL, PRINCIPAL_HOVER, Color.BLACK);
        JButton crear = boton("Crear cuenta", SECUNDARIO, SECUNDARIO_HOVER, AZUL);
        ingresar.addActionListener(e -> iniciarSesion());
        crear.addActionListener(e -> crearCuenta());
        JPanel botones = new JPanel(new GridLayout(1, 2, 10, 0));
        botones.setOpaque(false);
        botones.setAlignmentX(Component.LEFT_ALIGNMENT);
        botones.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        botones.add(ingresar);
        botones.add(crear);
        // Con Enter se presiona "Ingresar".
        getRootPane().setDefaultButton(ingresar);

        caja.add(h1);
        caja.add(Box.createVerticalStrut(6));
        caja.add(h2);
        caja.add(Box.createVerticalStrut(28));
        caja.add(etiqueta("Usuario"));
        caja.add(Box.createVerticalStrut(6));
        caja.add(usuario);
        caja.add(Box.createVerticalStrut(16));
        caja.add(etiqueta("Contraseña"));
        caja.add(Box.createVerticalStrut(6));
        caja.add(contrasena);
        caja.add(Box.createVerticalStrut(10));
        caja.add(aviso);
        caja.add(Box.createVerticalStrut(14));
        caja.add(botones);
        lado.add(caja);
        return lado;
    }

    private JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("SansSerif", Font.BOLD, 13));
        l.setForeground(TEXTO);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private void estilizarCampo(JTextField campo) {
        campo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        campo.setBackground(Color.WHITE);
        campo.setForeground(TEXTO);
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE),
                new EmptyBorder(8, 10, 8, 10)));
    }

    private JButton boton(String texto, Color fondo, Color hover, Color frente) {
        JButton b = new JButton(texto);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setBackground(fondo);
        b.setForeground(frente);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setContentAreaFilled(true);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE),
                new EmptyBorder(11, 15, 11, 15)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                b.setBackground(hover);
            }
            @Override public void mouseExited(MouseEvent e) {
                b.setBackground(fondo);
            }
        });
        return b;
    }

    private void iniciarSesion() {
        String clave = new String(contrasena.getPassword());
        if (usuario.getText().isBlank() || clave.isEmpty()) {
            aviso.setText("Escribí tu usuario y tu contraseña.");
            return;
        }
        try {
            if (!Autenticacion.iniciarSesion(usuario.getText(), clave)) {
                aviso.setText("Usuario o contraseña incorrectos.");
                contrasena.setText("");
                return;
            }
        } catch (SQLException error) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo conectar con SQL Server.\nDetalle: "
                    + error.getMessage(),
                    "Atención: error de conexión", JOptionPane.ERROR_MESSAGE);
            return;
        }
        // La sesión ya quedó abierta: se abre la aplicación principal.
        new ProyectoOrganizadorTareas().setVisible(true);
        dispose();
    }

    private void crearCuenta() {
        JTextField nuevoUsuario = new JTextField(20);
        JTextField nombre = new JTextField(20);
        JTextField correo = new JTextField(20);
        JPasswordField clave = new JPasswordField(20);
        JPasswordField repetir = new JPasswordField(20);
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(10, 8, 10, 8));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        agregarCampo(panel, g, 0, "Usuario *", nuevoUsuario);
        agregarCampo(panel, g, 1, "Nombre completo *", nombre);
        agregarCampo(panel, g, 2, "Correo", correo);
        agregarCampo(panel, g, 3, "Contraseña * (mínimo 6)", clave);
        agregarCampo(panel, g, 4, "Repetir contraseña *", repetir);
        while (true) {
            int opcion = JOptionPane.showConfirmDialog(this, panel,
                    "Crear cuenta", JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (opcion != JOptionPane.OK_OPTION) {
                return;
            }
            try {
                String error = Autenticacion.registrarUsuario(
                        nuevoUsuario.getText(), nombre.getText(),
                        correo.getText(), new String(clave.getPassword()),
                        new String(repetir.getPassword()));
                if (error == null) {
                    usuario.setText(nuevoUsuario.getText().trim());
                    contrasena.setText("");
                    aviso.setText(" ");
                    JOptionPane.showMessageDialog(this,
                            "Cuenta creada. Ya podés iniciar sesión.");
                    return;
                }
                JOptionPane.showMessageDialog(this, error);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this,
                        "No se pudo crear la cuenta en SQL Server.\nDetalle: "
                        + e.getMessage(),
                        "Atención: error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
    }

    private void agregarCampo(JPanel panel, GridBagConstraints g, int y,
            String etiqueta, Component campo) {
        g.gridx = 0;
        g.gridy = y;
        g.weightx = 0;
        panel.add(new JLabel(etiqueta), g);
        g.gridx = 1;
        g.weightx = 1;
        panel.add(campo, g);
    }
}