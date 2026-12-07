import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class VentanaPrincipal extends JPanel {
    private Biblioteca biblioteca;
    private VentanaAcceso ventana;
    private JPanel contenido;
    private JButton botonInicio;
    private JButton botonCanciones;
    private JButton botonArtistas;
    private JButton botonPlaylists;
    private JButton botonEstadisticas;
    private JButton botonCerrar;

    public VentanaPrincipal(Biblioteca biblioteca, VentanaAcceso ventana) {
        this.biblioteca = biblioteca;
        this.ventana = ventana;
        setLayout(new BorderLayout());
        setBackground(Estilo.FONDO);
        crearContenido();
        mostrarInicio();
    }

    private void crearContenido() {
        JPanel encabezado = Estilo.panel(new BorderLayout(20, 0), Estilo.PANEL);
        JPanel marca = Estilo.panel(new GridLayout(2, 1, 0, 3), Estilo.PANEL);
        marca.add(Estilo.etiqueta("SONORIX  ♪", Estilo.ACENTO, new Font("Segoe UI", Font.BOLD, 25)));
        marca.add(Estilo.etiqueta("BIBLIOTECA MUSICAL", Estilo.TEXTO_SUAVE, new Font("Segoe UI", Font.PLAIN, 10)));
        encabezado.add(marca, BorderLayout.WEST);
        JPanel sesion = Estilo.panel(new FlowLayout(FlowLayout.RIGHT, 12, 8), Estilo.PANEL);
        sesion.add(Estilo.etiqueta("Conectado como  " + biblioteca.getUsuarioActual().getNombre(), Estilo.TEXTO_SUAVE, Estilo.SUBTITULO));
        botonCerrar = Estilo.botonGris("Cerrar sesión");
        botonCerrar.addActionListener(new Listener());
        sesion.add(botonCerrar);
        encabezado.add(sesion, BorderLayout.EAST);
        add(encabezado, BorderLayout.NORTH);
        JPanel cuerpo = Estilo.panel(new BorderLayout());
        JPanel navegacion = Estilo.panel(new GridLayout(1, 5, 8, 0));
        botonInicio = Estilo.boton("Inicio");
        botonCanciones = Estilo.botonGris("Biblioteca");
        botonArtistas = Estilo.botonGris("Artistas y álbumes");
        botonPlaylists = Estilo.botonGris("Playlists");
        botonEstadisticas = Estilo.botonGris("Estadísticas");
        JButton[] botones = {botonInicio, botonCanciones, botonArtistas, botonPlaylists, botonEstadisticas};
        for (int i = 0; i < botones.length; i++) {
            botones[i].setPreferredSize(new Dimension(150, 42));
            botones[i].addActionListener(new Listener());
            navegacion.add(botones[i]);
        }
        cuerpo.add(Estilo.margen(navegacion, 26, 14), BorderLayout.NORTH);
        contenido = Estilo.panel(new BorderLayout());
        cuerpo.add(contenido, BorderLayout.CENTER);
        add(cuerpo, BorderLayout.CENTER);
        JPanel pie = Estilo.panel(new FlowLayout(FlowLayout.LEFT, 28, 8), Estilo.PANEL);
        pie.add(Estilo.etiqueta("SONORIX  •  Tu música organizada en un solo lugar", Estilo.TEXTO_SUAVE, Estilo.SUBTITULO));
        add(pie, BorderLayout.SOUTH);
    }

    private void cambiarPanel(JPanel panel) {
        contenido.removeAll();
        contenido.add(panel, BorderLayout.CENTER);
        contenido.validate();
        contenido.repaint();
    }

    private void mostrarInicio() {
        JPanel inicio = Estilo.panel(new BorderLayout(18, 18));
        JPanel titulo = Estilo.panel(new GridLayout(2, 1, 0, 5));
        titulo.add(Estilo.etiqueta("Tu espacio musical", Estilo.TEXTO, new Font("Segoe UI", Font.BOLD, 27)));
        titulo.add(Estilo.etiqueta("Hola, " + biblioteca.getUsuarioActual().getNombre() + ". ¿Qué quieres escuchar hoy?", Estilo.TEXTO_SUAVE, Estilo.SUBTITULO));
        inicio.add(titulo, BorderLayout.NORTH);
        JPanel principal = Estilo.panel(new BorderLayout(18, 0));
        JPanel interior = Estilo.panel(new BorderLayout(0, 14), new Color(25, 78, 48));
        interior.add(Estilo.etiqueta("DESCUBRE TU BIBLIOTECA", new Color(190, 240, 205), Estilo.NEGRITA), BorderLayout.NORTH);
        JPanel lema = Estilo.panel(new GridLayout(2, 1, 0, 2), new Color(25, 78, 48));
        Font fuenteLema = new Font("Segoe UI", Font.BOLD, 30);
        lema.add(Estilo.etiqueta("Toda tu música.", Color.WHITE, fuenteLema));
        lema.add(Estilo.etiqueta("En un solo lugar.", Color.WHITE, fuenteLema));
        interior.add(lema, BorderLayout.CENTER);
        JPanel accionesRapidas = Estilo.panel(new GridLayout(2, 1, 0, 10), new Color(25, 78, 48));
        JButton explorar = Estilo.boton("Explorar canciones");
        JButton listas = Estilo.botonGris("Ver mis playlists");
        explorar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cambiarPanel(new VentanaCanciones(biblioteca));
            }
        });
        listas.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cambiarPanel(new VentanaPlaylists(biblioteca));
            }
        });
        accionesRapidas.add(explorar);
        accionesRapidas.add(listas);
        interior.add(accionesRapidas, BorderLayout.SOUTH);
        principal.add(Estilo.margen(interior, 28, 28), BorderLayout.CENTER);
        JPanel resumen = Estilo.panel(new GridLayout(3, 1, 0, 12));
        resumen.setPreferredSize(new Dimension(220, 100));
        resumen.add(tarjeta("" + biblioteca.contarCanciones(), "Canciones"));
        resumen.add(tarjeta("" + biblioteca.contarPodcasts(), "Podcasts"));
        resumen.add(tarjeta("" + biblioteca.getUsuarioActual().getPlaylists().size(), "Tus playlists"));
        principal.add(resumen, BorderLayout.EAST);
        inicio.add(principal, BorderLayout.CENTER);

        JPanel abajo = Estilo.panel(new BorderLayout(0, 9));
        abajo.add(Estilo.etiqueta("Añadido a la biblioteca", Estilo.TEXTO, new Font("Segoe UI", Font.BOLD, 18)), BorderLayout.NORTH);
        JTextArea lista = Estilo.area();
        String texto = "";
        int i = 0;
        while (i < biblioteca.getContenidos().size() && i < 4) {
            Contenido c = biblioteca.getContenidos().get(i);
            texto = texto + c.getTitulo() + "  |  " + c.getTipo() + "  |  " + c.getDetalle() + "  |  " + c.getDuracionTexto() + "\n";
            i = i + 1;
        }
        lista.setText(texto);
        abajo.add(lista, BorderLayout.CENTER);
        abajo.setPreferredSize(new Dimension(100, 190));
        inicio.add(abajo, BorderLayout.SOUTH);

        cambiarPanel(Estilo.margen(inicio, 28, 16));
    }

    private JPanel tarjeta(String numero, String texto) {
        JPanel panel = Estilo.panel(new BorderLayout(0, 5), Estilo.TARJETA);
        panel.add(Estilo.etiqueta(numero, Estilo.ACENTO, new Font("Segoe UI", Font.BOLD, 27)), BorderLayout.CENTER);
        panel.add(Estilo.etiqueta(texto, Estilo.TEXTO_SUAVE, Estilo.SUBTITULO), BorderLayout.SOUTH);
        return Estilo.margen(panel, 14, 12);
    }

    private class Listener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == botonInicio) {
                mostrarInicio();
            } else if (e.getSource() == botonCanciones) {
                cambiarPanel(new VentanaCanciones(biblioteca));
            } else if (e.getSource() == botonArtistas) {
                cambiarPanel(new VentanaArtistas(biblioteca));
            } else if (e.getSource() == botonPlaylists) {
                cambiarPanel(new VentanaPlaylists(biblioteca));
            } else if (e.getSource() == botonEstadisticas) {
                cambiarPanel(new VentanaEstadisticas(biblioteca));
            } else if (e.getSource() == botonCerrar) {
                ventana.mostrarAcceso();
            }
        }
    }
}