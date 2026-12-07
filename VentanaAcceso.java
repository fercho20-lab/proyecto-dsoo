import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class VentanaAcceso extends JFrame {
    private Biblioteca biblioteca;
    private JPanel vistaAcceso;
    private JPanel vistaRegistro;
    private JTextField campoUsuario;
    private JTextField campoContrasena;
    private JTextField campoNuevoUsuario;
    private JTextField campoNuevaContrasena;
    private JTextField campoRepetida;
    private JButton botonAcceder;
    private JButton botonIrRegistro;
    private JButton botonRegistrar;
    private JButton botonVolver;

    public VentanaAcceso(Biblioteca biblioteca) {
        this.biblioteca = biblioteca;
        setTitle("SONORIX | Acceso");
        setSize(470, 570);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        crearVistaAcceso();
        crearVistaRegistro();
        mostrar(vistaAcceso);
        setVisible(true);
    }

    private void crearVistaAcceso() {
        JPanel marca = Estilo.panel(new GridLayout(2, 1, 0, 5));
        marca.add(Estilo.etiqueta("♫ SONORIX", Estilo.ACENTO, new Font("Segoe UI", Font.BOLD, 30)));
        marca.add(Estilo.etiqueta("TU BIBLIOTECA MUSICAL", Estilo.TEXTO_SUAVE, Estilo.SUBTITULO));

        JPanel formulario = Estilo.panel(new GridLayout(6, 1, 0, 8));
        formulario.add(Estilo.etiqueta("Bienvenido", Estilo.TEXTO, new Font("Segoe UI", Font.BOLD, 24)));
        formulario.add(Estilo.etiqueta("Inicia sesión para entrar a tu biblioteca", Estilo.TEXTO_SUAVE, Estilo.SUBTITULO));
        formulario.add(Estilo.etiqueta("Nombre de usuario", Estilo.TEXTO, Estilo.NEGRITA));
        campoUsuario = Estilo.campo(20);
        formulario.add(campoUsuario);
        formulario.add(Estilo.etiqueta("Contraseña", Estilo.TEXTO, Estilo.NEGRITA));
        campoContrasena = Estilo.campo(20);
        formulario.add(campoContrasena);

        JPanel acciones = Estilo.panel(new GridLayout(2, 1, 0, 12));
        botonAcceder = Estilo.boton("Iniciar sesión");
        botonIrRegistro = Estilo.botonGris("Crear una cuenta");
        botonAcceder.addActionListener(new Listener());
        botonIrRegistro.addActionListener(new Listener());
        acciones.add(botonAcceder);
        acciones.add(botonIrRegistro);

        JPanel columna = Estilo.panel(new BorderLayout(0, 24));
        columna.add(marca, BorderLayout.NORTH);
        columna.add(formulario, BorderLayout.CENTER);
        columna.add(acciones, BorderLayout.SOUTH);
        vistaAcceso = Estilo.margen(columna, 48, 30);
    }

    private void crearVistaRegistro() {
        JPanel formulario = Estilo.panel(new GridLayout(7, 1, 0, 6));
        formulario.add(Estilo.etiqueta("Crear cuenta", Estilo.TEXTO, new Font("Segoe UI", Font.BOLD, 24)));
        formulario.add(Estilo.etiqueta("Nombre de usuario (mínimo 3 caracteres)", Estilo.TEXTO, Estilo.NEGRITA));
        campoNuevoUsuario = Estilo.campo(20);
        formulario.add(campoNuevoUsuario);
        formulario.add(Estilo.etiqueta("Contraseña (mínimo 4 caracteres)", Estilo.TEXTO, Estilo.NEGRITA));
        campoNuevaContrasena = Estilo.campo(20);
        formulario.add(campoNuevaContrasena);
        formulario.add(Estilo.etiqueta("Repetir contraseña", Estilo.TEXTO, Estilo.NEGRITA));
        campoRepetida = Estilo.campo(20);
        formulario.add(campoRepetida);

        JPanel acciones = Estilo.panel(new GridLayout(2, 1, 0, 12));
        botonRegistrar = Estilo.boton("Crear cuenta");
        botonVolver = Estilo.botonGris("Volver al acceso");
        botonRegistrar.addActionListener(new Listener());
        botonVolver.addActionListener(new Listener());
        acciones.add(botonRegistrar);
        acciones.add(botonVolver);

        JPanel columna = Estilo.panel(new BorderLayout(0, 24));
        columna.add(formulario, BorderLayout.CENTER);
        columna.add(acciones, BorderLayout.SOUTH);
        vistaRegistro = Estilo.margen(columna, 48, 30);
    }

    // Cambia la vista visible dentro de la ventana
    private void mostrar(JPanel vista) {
        setContentPane(vista);
        validate();
        repaint();
    }

    private void iniciarSesion() {
        String nombre = campoUsuario.getText().trim();
        String clave = campoContrasena.getText();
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
        setSize(1050, 680); setResizable(true);
        setContentPane(new VentanaPrincipal(biblioteca, this));
        validate();
        repaint();
    }

    public void mostrarAcceso() {
        setTitle("SONORIX | Acceso");
        setSize(470, 570);
        setResizable(false);
        campoContrasena.setText("");
        mostrar(vistaAcceso);
    }

    private void registrar() {
        String usuarioNuevo = campoNuevoUsuario.getText().trim();
        String claveNueva = campoNuevaContrasena.getText();
        String repetida = campoRepetida.getText();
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
            } else if (e.getSource() == botonIrRegistro) {
                mostrar(vistaRegistro);
            } else if (e.getSource() == botonRegistrar) {
                registrar();
            } else if (e.getSource() == botonVolver) {
                mostrar(vistaAcceso);
            }
        }
    }
}