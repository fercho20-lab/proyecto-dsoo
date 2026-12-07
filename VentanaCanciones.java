import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class VentanaCanciones extends JPanel {
    private static final int WIDTH = 980;
    private static final int HEIGHT = 600;
    private Biblioteca biblioteca;
    private ArrayList<Contenido> mostrados;
    private JTextField campoBusqueda;
    private JTable tabla;
    private DefaultTableModel modelo;
    private JButton botonBuscar;
    private JButton botonTodo;
    private JButton botonReproducir;
    private JButton botonFavorito;
    private JButton botonAgregar;
    private JButton botonEliminar;

    public VentanaCanciones(Biblioteca biblioteca) {
        this.biblioteca = biblioteca;
        setLayout(new BorderLayout());
        createContents();
        actualizar(biblioteca.getContenidos());
    }

    private void createContents() {
        // Arriba: titulo y buscador
        JPanel norte = new JPanel(new BorderLayout());
        norte.setBackground(Estilo.FONDO);
        norte.add(Estilo.encabezado("Canciones y Podcasts", "Consulta el catálogo y administra sus canciones y podcasts"), BorderLayout.NORTH);
        JPanel busqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        busqueda.setBackground(Estilo.FONDO);
        busqueda.setBorder(new EmptyBorder(0, 12, 6, 12));
        campoBusqueda = Estilo.campo(24);
        campoBusqueda.addActionListener(new Listener());
        botonBuscar = Estilo.boton("Buscar");
        botonTodo = Estilo.botonGris("Ver todo");
        botonBuscar.addActionListener(new Listener());
        botonTodo.addActionListener(new Listener());
        busqueda.add(campoBusqueda);
        busqueda.add(botonBuscar);
        busqueda.add(botonTodo);
        norte.add(busqueda, BorderLayout.SOUTH);
        add(norte, BorderLayout.NORTH);

        // Centro: tabla de contenido
        String[] columnas = {"Titulo", "Tipo", "Detalle", "Duracion", "Reprod.", "Favorito"};
        modelo = new DefaultTableModel(columnas, 0) {
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tabla = new JTable(modelo);
        Estilo.tabla(tabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(230);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(70);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(210);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(70);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(90);
        tabla.getColumnModel().getColumn(5).setPreferredWidth(70);
        tabla.getColumnModel().getColumn(3).setCellRenderer(Estilo.centrado());
        tabla.getColumnModel().getColumn(4).setCellRenderer(Estilo.centrado());
        tabla.getColumnModel().getColumn(5).setCellRenderer(Estilo.centrado());
        JPanel centro = new JPanel(new BorderLayout());
        centro.setBackground(Estilo.FONDO);
        centro.setBorder(new EmptyBorder(0, 20, 0, 20));
        centro.add(Estilo.scroll(tabla), BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        // Abajo: acciones
        JPanel sur = Estilo.barraBotones();
        botonReproducir = Estilo.boton("Reproducir");
        botonFavorito = Estilo.botonGris("Favorito");
        botonAgregar = Estilo.botonGris("Agregar al catálogo");
        botonEliminar = Estilo.botonPeligro("Eliminar");
        botonReproducir.addActionListener(new Listener());
        botonFavorito.addActionListener(new Listener());
        botonAgregar.addActionListener(new Listener());
        botonEliminar.addActionListener(new Listener());
        sur.add(botonReproducir);
        sur.add(botonFavorito);
        sur.add(botonAgregar);
        sur.add(botonEliminar);
        add(sur, BorderLayout.SOUTH);
    }

    private void actualizar(ArrayList<Contenido> lista) {
        Contenido anterior = null;
        if (tabla.getSelectedRow() >= 0 && mostrados != null) {
            anterior = mostrados.get(tabla.getSelectedRow());
        }
        mostrados = lista;
        modelo.setRowCount(0);
        int i = 0;
        while (i < lista.size()) {
            Contenido c = lista.get(i);
            String marca = "";
            if (biblioteca.getUsuarioActual().esFavorito(c)) {
                marca = "\u2605";
            }
            Object[] fila = {c.getTitulo(), c.getTipo(), c.getDetalle(), c.getDuracionTexto(), c.getReproducciones(), marca};
            modelo.addRow(fila);
            i = i + 1;
        }
        if (anterior != null && lista.contains(anterior)) {
            int fila = lista.indexOf(anterior);
            tabla.setRowSelectionInterval(fila, fila);
        }
    }

    private Contenido elegido() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            Aviso.mensaje(this, "Selecciona primero una fila de la tabla");
            return null;
        }
        return mostrados.get(fila);
    }

    private void agregarContenido() {
        JComboBox<String> tipo = new JComboBox<String>(new String[] {"Cancion", "Podcast"});
        JTextField titulo = new JTextField(15);
        JTextField duracion = new JTextField(15);
        JComboBox<Genero> genero = new JComboBox<Genero>(Genero.values());
        JComboBox<Artista> artista = new JComboBox<Artista>();
        int i = 0;
        while (i < biblioteca.getArtistas().size()) {
            artista.addItem(biblioteca.getArtistas().get(i));
            i = i + 1;
        }
        JTextField anfitrion = new JTextField(15);
        JTextField episodio = new JTextField(15);
        JPanel panel = new JPanel(new GridLayout(7, 2, 8, 9));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));
        panel.add(new JLabel("Tipo de contenido:"));
        panel.add(tipo);
        panel.add(new JLabel("Titulo:"));
        panel.add(titulo);
        panel.add(new JLabel("Duración en segundos:"));
        panel.add(duracion);
        panel.add(new JLabel("Género (si es canción):"));
        panel.add(genero);
        panel.add(new JLabel("Artista (si es canción):"));
        panel.add(artista);
        panel.add(new JLabel("Anfitrión (si es podcast):"));
        panel.add(anfitrion);
        panel.add(new JLabel("Número de episodio:"));
        panel.add(episodio);
        int respuesta = JOptionPane.showConfirmDialog(this, panel, "Registrar contenido en SONORIX", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (respuesta != JOptionPane.OK_OPTION) {
            return;
        }
        String nombre = titulo.getText().trim();
        if (nombre.length() == 0) {
            Aviso.mensaje(this, "Escribe el título del contenido.");
            return;
        }
        if (biblioteca.existeTitulo(nombre)) {
            Aviso.mensaje(this, "Ya existe un contenido con ese título en la biblioteca.");
            return;
        }
        int segundos;
        try {
            segundos = Integer.parseInt(duracion.getText().trim());
        } catch (NumberFormatException ex) {
            Aviso.mensaje(this, "La duración debe indicarse con un número entero de segundos.");
            return;
        }
        if (segundos <= 0) {
            Aviso.mensaje(this, "La duración debe ser mayor que cero.");
            return;
        }
        if (tipo.getSelectedItem().equals("Cancion")) {
            if (artista.getSelectedItem() == null) {
                Aviso.mensaje(this, "Primero agrega un artista desde la sección Artistas y álbumes.");
                return;
            }
            biblioteca.agregarContenido(new Cancion(nombre, segundos, (Genero) genero.getSelectedItem(), (Artista) artista.getSelectedItem()));
        } else {
            int numero;
            try {
                numero = Integer.parseInt(episodio.getText().trim());
            } catch (NumberFormatException ex) {
                Aviso.mensaje(this, "El número de episodio debe ser un número entero.");
                return;
            }
            if (anfitrion.getText().trim().length() == 0) {
                Aviso.mensaje(this, "Escribe el nombre del anfitrión.");
                return;
            }
            biblioteca.agregarContenido(new Podcast(nombre, segundos, anfitrion.getText().trim(), numero));
        }
        campoBusqueda.setText("");
        actualizar(biblioteca.getContenidos());
    }

    private void eliminarContenido() {
        Contenido c = elegido();
        if (c == null) {
            return;
        }
        int respuesta = JOptionPane.showConfirmDialog(this, "Eliminar \"" + c.getTitulo() + "\"?", "Eliminar", JOptionPane.YES_NO_OPTION);
        if (respuesta == JOptionPane.YES_OPTION) {
            biblioteca.eliminarContenido(c);
            campoBusqueda.setText("");
            actualizar(biblioteca.getContenidos());
        }
    }

    private class Listener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == botonBuscar || e.getSource() == campoBusqueda) {
                actualizar(biblioteca.buscarPorTitulo(campoBusqueda.getText()));
            } else if (e.getSource() == botonTodo) {
                campoBusqueda.setText("");
                actualizar(biblioteca.getContenidos());
            } else if (e.getSource() == botonReproducir) {
                Contenido c = elegido();
                if (c != null) {
                    biblioteca.reproducir(c);
                    actualizar(mostrados);
                }
            } else if (e.getSource() == botonFavorito) {
                Contenido c = elegido();
                if (c != null) {
                    biblioteca.marcarFavorito(c);
                    actualizar(mostrados);
                }
            } else if (e.getSource() == botonAgregar) {
                agregarContenido();
            } else if (e.getSource() == botonEliminar) {
                eliminarContenido();
            }
        }
    }
}
