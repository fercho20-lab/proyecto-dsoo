import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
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
        JPanel encabezado = new JPanel(new BorderLayout(20, 0));
        encabezado.setBackground(Estilo.PANEL);
        encabezado.setBorder(new EmptyBorder(18, 28, 18, 28));
        JPanel marca = new JPanel(new GridLayout(2, 1, 0, 3));
        marca.setBackground(Estilo.PANEL);
        marca.add(Estilo.etiqueta("SONORIX  ♪", Estilo.ACENTO, new Font("Segoe UI", Font.BOLD, 25)));
        marca.add(Estilo.etiqueta("BIBLIOTECA MUSICAL", Estilo.TEXTO_SUAVE, new Font("Segoe UI", Font.PLAIN, 10)));
        encabezado.add(marca, BorderLayout.WEST);

        JPanel sesion = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 8));
        sesion.setBackground(Estilo.PANEL);
        sesion.add(Estilo.etiqueta("Conectado como  " + biblioteca.getUsuarioActual().getNombre(), Estilo.TEXTO_SUAVE, Estilo.SUBTITULO));
        botonCerrar = Estilo.botonGris("Cerrar sesión");
        botonCerrar.addActionListener(new Listener());
        sesion.add(botonCerrar);
        encabezado.add(sesion, BorderLayout.EAST);
        add(encabezado, BorderLayout.NORTH);

        JPanel cuerpo = new JPanel(new BorderLayout());
        cuerpo.setBackground(Estilo.FONDO);
        JPanel navegacion = new JPanel(new GridLayout(1, 5, 8, 0));
        navegacion.setBackground(Estilo.FONDO);
        navegacion.setBorder(new EmptyBorder(18, 26, 14, 26));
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
        cuerpo.add(navegacion, BorderLayout.NORTH);

        contenido = new JPanel(new BorderLayout());
        contenido.setBackground(Estilo.FONDO);
        cuerpo.add(contenido, BorderLayout.CENTER);
        add(cuerpo, BorderLayout.CENTER);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.LEFT, 28, 8));
        pie.setBackground(Estilo.PANEL);
        pie.add(Estilo.etiqueta("SONORIX  •  Tu música organizada en un solo lugar", Estilo.TEXTO_SUAVE, Estilo.SUBTITULO));
        add(pie, BorderLayout.SOUTH);
    }

    private void cambiarPanel(JPanel panel) {
        contenido.removeAll();
        contenido.add(panel, BorderLayout.CENTER);
        contenido.revalidate();
        contenido.repaint();
    }

    private void mostrarInicio() {
        JPanel inicio = new JPanel(new BorderLayout(18, 18));
        inicio.setBackground(Estilo.FONDO);
        inicio.setBorder(new EmptyBorder(16, 28, 22, 28));

        JPanel titulo = new JPanel(new GridLayout(2, 1, 0, 5));
        titulo.setBackground(Estilo.FONDO);
        titulo.add(Estilo.etiqueta("Tu espacio musical", Estilo.TEXTO, new Font("Segoe UI", Font.BOLD, 27)));
        titulo.add(Estilo.etiqueta("Hola, " + biblioteca.getUsuarioActual().getNombre() + ". ¿Qué quieres escuchar hoy?", Estilo.TEXTO_SUAVE, Estilo.SUBTITULO));
        inicio.add(titulo, BorderLayout.NORTH);

        JPanel principal = new JPanel(new BorderLayout(18, 0));
        principal.setBackground(Estilo.FONDO);
        JPanel destacado = new JPanel(new BorderLayout(0, 14));
        destacado.setBackground(new Color(25, 78, 48));
        destacado.setBorder(new EmptyBorder(28, 28, 28, 28));
        destacado.add(Estilo.etiqueta("DESCUBRE TU BIBLIOTECA", new Color(190, 240, 205), Estilo.NEGRITA), BorderLayout.NORTH);
        destacado.add(Estilo.etiqueta("Toda tu música.\nEn un solo lugar.", Color.WHITE, new Font("Segoe UI", Font.BOLD, 30)), BorderLayout.CENTER);
        JPanel accionesRapidas = new JPanel(new GridLayout(2, 1, 0, 10));
        accionesRapidas.setBackground(new Color(25, 78, 48));
        JButton explorar = Estilo.boton("Explorar canciones");
        JButton listas = Estilo.botonGris("Ver mis playlists");
        explorar.addActionListener(new ActionListener() { public void actionPerformed(ActionEvent e) { cambiarPanel(new VentanaCanciones(biblioteca)); } });
        listas.addActionListener(new ActionListener() { public void actionPerformed(ActionEvent e) { cambiarPanel(new VentanaPlaylists(biblioteca)); } });
        accionesRapidas.add(explorar);
        accionesRapidas.add(listas);
        destacado.add(accionesRapidas, BorderLayout.SOUTH);
        principal.add(destacado, BorderLayout.CENTER);

        JPanel resumen = new JPanel(new GridLayout(3, 1, 0, 12));
        resumen.setBackground(Estilo.FONDO);
        resumen.setPreferredSize(new Dimension(220, 100));
        resumen.add(tarjeta("" + biblioteca.contarCanciones(), "Canciones"));
        resumen.add(tarjeta("" + biblioteca.contarPodcasts(), "Podcasts"));
        resumen.add(tarjeta("" + biblioteca.getUsuarioActual().getPlaylists().size(), "Tus playlists"));
        principal.add(resumen, BorderLayout.EAST);
        inicio.add(principal, BorderLayout.CENTER);

        JPanel abajo = new JPanel(new BorderLayout(0, 9));
        abajo.setBackground(Estilo.FONDO);
        abajo.add(Estilo.etiqueta("Añadido a la biblioteca", Estilo.TEXTO, new Font("Segoe UI", Font.BOLD, 18)), BorderLayout.NORTH);
        String[] columnas = {"Título", "Tipo", "Artista o detalle", "Duración"};
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) { public boolean isCellEditable(int f, int c) { return false; } };
        int i = 0;
        while (i < biblioteca.getContenidos().size() && i < 4) {
            Contenido c = biblioteca.getContenidos().get(i);
            modelo.addRow(new Object[] {c.getTitulo(), c.getTipo(), c.getDetalle(), c.getDuracionTexto()});
            i++;
        }
        JTable tabla = new JTable(modelo);
        Estilo.tabla(tabla);
        abajo.add(Estilo.scroll(tabla), BorderLayout.CENTER);
        abajo.setPreferredSize(new Dimension(100, 190));
        inicio.add(abajo, BorderLayout.SOUTH);
        cambiarPanel(inicio);
    }

    private JPanel tarjeta(String numero, String texto) {
        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.setBackground(Estilo.TARJETA);
        panel.setBorder(new EmptyBorder(13, 16, 13, 16));
        panel.add(Estilo.etiqueta(numero, Estilo.ACENTO, new Font("Segoe UI", Font.BOLD, 27)), BorderLayout.CENTER);
        panel.add(Estilo.etiqueta(texto, Estilo.TEXTO_SUAVE, Estilo.SUBTITULO), BorderLayout.SOUTH);
        return panel;
    }

    private class Listener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == botonInicio) mostrarInicio();
            else if (e.getSource() == botonCanciones) cambiarPanel(new VentanaCanciones(biblioteca));
            else if (e.getSource() == botonArtistas) cambiarPanel(new VentanaArtistas(biblioteca));
            else if (e.getSource() == botonPlaylists) cambiarPanel(new VentanaPlaylists(biblioteca));
            else if (e.getSource() == botonEstadisticas) cambiarPanel(new VentanaEstadisticas(biblioteca));
            else if (e.getSource() == botonCerrar) ventana.mostrarAcceso();
        }
    }
}
