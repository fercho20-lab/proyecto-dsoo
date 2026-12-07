import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

public class VentanaAcceso extends JFrame {
    private Biblioteca biblioteca;
    private JTextField campoUsuario;
    private JPasswordField campoContrasena;
    private JButton botonAcceder;
    private JButton botonRegistro;

    public VentanaAcceso(Biblioteca biblioteca) {
        this.biblioteca = biblioteca;
        setTitle("SONORIX | Acceso");
        setSize(470, 570);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        crearContenido();
        Estilo.ventana(this);
        setResizable(false);
        setVisible(true);
    }

    private void crearContenido() {
        JPanel principal = new JPanel(new BorderLayout());
        principal.setBackground(Estilo.FONDO);
        principal.setBorder(new EmptyBorder(30, 48, 28, 48));

        JPanel marca = new JPanel(new GridLayout(2, 1, 0, 5));
        marca.setBackground(Estilo.FONDO);
        JLabel nombre = Estilo.etiqueta("♫ SONORIX", Estilo.ACENTO, new Font("Segoe UI", Font.BOLD, 30));
        JLabel frase = Estilo.etiqueta("TU BIBLIOTECA MUSICAL", Estilo.TEXTO_SUAVE, Estilo.SUBTITULO);
        marca.add(nombre);
        marca.add(frase);

        JPanel formulario = new JPanel(new GridLayout(4, 1, 0, 9));
        formulario.setBackground(Estilo.FONDO);
        JLabel titulo = Estilo.etiqueta("Bienvenido", Estilo.TEXTO, new Font("Segoe UI", Font.BOLD, 24));
        JLabel detalle = Estilo.etiqueta("Inicia sesión para entrar a tu biblioteca", Estilo.TEXTO_SUAVE, Estilo.SUBTITULO);
        campoUsuario = Estilo.campo(20);
        campoContrasena = new JPasswordField();
        Estilo.prepararCampo(campoContrasena);
        JPanel usuario = campoConEtiqueta("Nombre de usuario", campoUsuario);
        JPanel contrasena = campoConEtiqueta("Contraseña", campoContrasena);
        formulario.add(titulo);
        formulario.add(detalle);
        formulario.add(usuario);
        formulario.add(contrasena);

        JPanel acciones = new JPanel(new GridLayout(2, 1, 0, 12));
        acciones.setBackground(Estilo.FONDO);
        botonAcceder = Estilo.boton("Iniciar sesión");
        botonRegistro = Estilo.botonGris("Crear una cuenta");
        botonAcceder.setPreferredSize(new Dimension(300, 42));
        botonRegistro.setPreferredSize(new Dimension(300, 40));
        botonAcceder.addActionListener(new Listener());
        botonRegistro.addActionListener(new Listener());
        acciones.add(botonAcceder);
        acciones.add(botonRegistro);

        principal.add(marca, BorderLayout.NORTH);
        principal.add(formulario, BorderLayout.CENTER);
        principal.add(acciones, BorderLayout.SOUTH);
        add(principal, BorderLayout.CENTER);
        getRootPane().setDefaultButton(botonAcceder);
    }

    private JPanel campoConEtiqueta(String texto, JComponent campo) {
        JPanel panel = new JPanel(new BorderLayout(0, 7));
        panel.setBackground(Estilo.FONDO);
        JLabel etiqueta = Estilo.etiqueta(texto, Estilo.TEXTO, Estilo.NEGRITA);
        campo.setPreferredSize(new Dimension(300, 40));
        panel.add(etiqueta, BorderLayout.NORTH);
        panel.add(campo, BorderLayout.CENTER);
        return panel;
    }

    private void iniciarSesion() {
        String nombre = campoUsuario.getText().trim();
        String clave = new String(campoContrasena.getPassword());
        if (nombre.length() == 0 || clave.length() == 0) {
            Aviso.mensaje(this, "Completa el nombre de usuario y la contraseña.");
            return;
        }
        int i = 0;
        while (i < biblioteca.getUsuarios().size()) {
            Usuario usuario = biblioteca.getUsuarios().get(i);
            if (usuario.getNombre().equalsIgnoreCase(nombre) && usuario.getContrasena().equals(clave)) {
                biblioteca.setUsuarioActual(usuario);
                mostrarBiblioteca();
                return;
            }
            i = i + 1;
        }
        Aviso.mensaje(this, "El usuario o la contraseña no son correctos.");
    }

    private void mostrarBiblioteca() {
        setTitle("SONORIX | Biblioteca musical");
        setSize(1050, 680);
        setMinimumSize(new Dimension(900, 600));
        setResizable(true);
        setContentPane(new VentanaPrincipal(biblioteca, this));
        revalidate();
        repaint();
        setLocationRelativeTo(null);
    }

    public void mostrarAcceso() {
        getContentPane().removeAll();
        setTitle("SONORIX | Acceso");
        setSize(470, 570);
        setMinimumSize(new Dimension(470, 570));
        setResizable(false);
        crearContenido();
        revalidate();
        repaint();
        setLocationRelativeTo(null);
    }

    private void registrar() {
        JTextField nombre = Estilo.campo(18);
        JPasswordField clave = new JPasswordField();
        JPasswordField confirmar = new JPasswordField();
        Estilo.prepararCampo(clave);
        Estilo.prepararCampo(confirmar);
        JPanel panel = new JPanel(new GridLayout(3, 2, 8, 10));
        panel.add(new JLabel("Nombre de usuario:"));
        panel.add(nombre);
        panel.add(new JLabel("Contraseña:"));
        panel.add(clave);
        panel.add(new JLabel("Repetir contraseña:"));
        panel.add(confirmar);
        int respuesta = JOptionPane.showConfirmDialog(this, panel, "Crear cuenta SONORIX", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (respuesta != JOptionPane.OK_OPTION) {
            return;
        }
        String usuarioNuevo = nombre.getText().trim();
        String claveNueva = new String(clave.getPassword());
        String repetida = new String(confirmar.getPassword());
        if (usuarioNuevo.length() < 3) {
            Aviso.mensaje(this, "El nombre de usuario debe tener al menos 3 caracteres.");
            return;
        }
        if (claveNueva.length() < 4) {
            Aviso.mensaje(this, "La contraseña debe tener al menos 4 caracteres.");
            return;
        }
        if (!claveNueva.equals(repetida)) {
            Aviso.mensaje(this, "Las contraseñas no coinciden.");
            return;
        }
        int i = 0;
        while (i < biblioteca.getUsuarios().size()) {
            if (biblioteca.getUsuarios().get(i).getNombre().equalsIgnoreCase(usuarioNuevo)) {
                Aviso.mensaje(this, "Ese nombre de usuario ya está registrado.");
                return;
            }
            i = i + 1;
        }
        Usuario nuevo = new Usuario(usuarioNuevo, claveNueva);
        biblioteca.agregarUsuario(nuevo);
        biblioteca.setUsuarioActual(nuevo);
        mostrarBiblioteca();
    }

    private class Listener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == botonAcceder) {
                iniciarSesion();
            } else if (e.getSource() == botonRegistro) {
                registrar();
            }
        }
    }
}
