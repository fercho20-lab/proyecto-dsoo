import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class VentanaPlaylists extends JPanel {
    private static final int WIDTH = 760;
    private static final int HEIGHT = 500;
    private Biblioteca biblioteca;
    private JList<Playlist> listaPlaylists;
    private DefaultListModel<Playlist> modeloLista;
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JLabel etiquetaResumen;
    private JButton botonCrear;
    private JButton botonAgregar;
    private JButton botonQuitar;

    public VentanaPlaylists(Biblioteca biblioteca) {
        this.biblioteca = biblioteca;
        setLayout(new BorderLayout());
        createContents();
        cargarPlaylists(null);
    }

    private void createContents() {
        add(Estilo.encabezado("Playlists", "Tus listas personales, " + biblioteca.getUsuarioActual()), BorderLayout.NORTH);

        // Izquierda: las playlists del usuario
        modeloLista = new DefaultListModel<Playlist>();
        listaPlaylists = new JList<Playlist>(modeloLista);
        listaPlaylists.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaPlaylists.setFixedCellHeight(34);
        listaPlaylists.setBorder(new EmptyBorder(4, 8, 4, 8));
        listaPlaylists.addListSelectionListener(new Listener());
        JScrollPane izquierda = Estilo.scroll(listaPlaylists);
        izquierda.setPreferredSize(new Dimension(220, 100));

        // Derecha: contenido de la playlist elegida
        String[] columnas = {"Titulo", "Tipo", "Duracion"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tabla = new JTable(modeloTabla);
        Estilo.tabla(tabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(240);
        tabla.getColumnModel().getColumn(2).setCellRenderer(Estilo.centrado());
        etiquetaResumen = Estilo.etiqueta(" ", Estilo.TEXTO_SUAVE, Estilo.SUBTITULO);
        etiquetaResumen.setBorder(new EmptyBorder(8, 2, 0, 0));
        JPanel derecha = new JPanel(new BorderLayout());
        derecha.setBackground(Estilo.FONDO);
        derecha.add(Estilo.scroll(tabla), BorderLayout.CENTER);
        derecha.add(etiquetaResumen, BorderLayout.SOUTH);

        JPanel centro = new JPanel(new BorderLayout(14, 0));
        centro.setBackground(Estilo.FONDO);
        centro.setBorder(new EmptyBorder(0, 20, 0, 20));
        centro.add(izquierda, BorderLayout.WEST);
        centro.add(derecha, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        JPanel sur = Estilo.barraBotones();
        botonCrear = Estilo.boton("Crear playlist");
        botonAgregar = Estilo.botonGris("Agregar canción o podcast");
        botonQuitar = Estilo.botonPeligro("Quitar contenido");
        botonCrear.addActionListener(new Listener());
        botonAgregar.addActionListener(new Listener());
        botonQuitar.addActionListener(new Listener());
        sur.add(botonCrear);
        sur.add(botonAgregar);
        sur.add(botonQuitar);
        add(sur, BorderLayout.SOUTH);
    }

    // Vuelve a llenar la lista de playlists y deja seleccionada la indicada (o la primera)
    private void cargarPlaylists(Playlist seleccionar) {
        modeloLista.clear();
        Usuario usuario = biblioteca.getUsuarioActual();
        int i = 0;
        while (i < usuario.getPlaylists().size()) {
            modeloLista.addElement(usuario.getPlaylists().get(i));
            i = i + 1;
        }
        if (seleccionar != null) {
            listaPlaylists.setSelectedValue(seleccionar, true);
        } else if (modeloLista.size() > 0) {
            listaPlaylists.setSelectedIndex(0);
        }
        mostrarContenido();
    }

    private void mostrarContenido() {
        modeloTabla.setRowCount(0);
        Playlist playlist = listaPlaylists.getSelectedValue();
        if (playlist == null) {
            etiquetaResumen.setText("El usuario no tiene playlists");
            return;
        }
        int i = 0;
        while (i < playlist.getContenidos().size()) {
            Contenido c = playlist.getContenidos().get(i);
            Object[] fila = {c.getTitulo(), c.getTipo(), c.getDuracionTexto()};
            modeloTabla.addRow(fila);
            i = i + 1;
        }
        int total = playlist.getDuracionTotal();
        int segundos = total % 60;
        String texto = (total / 60) + ":" + segundos;
        if (segundos < 10) {
            texto = (total / 60) + ":0" + segundos;
        }
        etiquetaResumen.setText(playlist.getContenidos().size() + " elementos - duracion total " + texto);
    }

    private void crearPlaylist() {
        String nombre = JOptionPane.showInputDialog(this, "Nombre de la nueva playlist:");
        if (nombre == null) {
            return;
        }
        nombre = nombre.trim();
        if (nombre.length() == 0) {
            Aviso.mensaje(this, "Escribe un nombre");
            return;
        }
        Usuario usuario = biblioteca.getUsuarioActual();
        int i = 0;
        while (i < usuario.getPlaylists().size()) {
            if (usuario.getPlaylists().get(i).getNombre().equalsIgnoreCase(nombre)) {
                Aviso.mensaje(this, "Ya tienes una playlist con ese nombre");
                return;
            }
            i = i + 1;
        }
        Playlist nueva = biblioteca.crearPlaylist(nombre);
        cargarPlaylists(nueva);
    }

    private void agregarContenido() {
        Playlist playlist = listaPlaylists.getSelectedValue();
        if (playlist == null) {
            Aviso.mensaje(this, "Primero crea una playlist");
            return;
        }
        ArrayList<Contenido> disponibles = new ArrayList<Contenido>();
        int i = 0;
        while (i < biblioteca.getContenidos().size()) {
            if (biblioteca.puedeAgregarAPlaylist(playlist, biblioteca.getContenidos().get(i))) {
                disponibles.add(biblioteca.getContenidos().get(i));
            }
            i = i + 1;
        }
        if (disponibles.size() == 0) {
            Aviso.mensaje(this, "No hay mas contenido para agregar");
            return;
        }
        Object elegido = JOptionPane.showInputDialog(this, "Contenido a agregar:", "Agregar a " + playlist.getNombre(), JOptionPane.PLAIN_MESSAGE, null, disponibles.toArray(), disponibles.get(0));
        if (elegido != null) {
            biblioteca.agregarAPlaylist(playlist, (Contenido) elegido);
            cargarPlaylists(playlist);
        }
    }

    private void quitarContenido() {
        Playlist playlist = listaPlaylists.getSelectedValue();
        if (playlist == null || playlist.getContenidos().size() == 0) {
            Aviso.mensaje(this, "La playlist no tiene contenido");
            return;
        }
        Object elegido = null;
        if (tabla.getSelectedRow() >= 0) {
            elegido = playlist.getContenidos().get(tabla.getSelectedRow());
        } else {
            elegido = JOptionPane.showInputDialog(this, "Contenido a quitar:", "Quitar de " + playlist.getNombre(), JOptionPane.PLAIN_MESSAGE, null, playlist.getContenidos().toArray(), playlist.getContenidos().get(0));
        }
        if (elegido != null) {
            biblioteca.quitarDePlaylist(playlist, (Contenido) elegido);
            cargarPlaylists(playlist);
        }
    }

    private class Listener implements ActionListener, ListSelectionListener {
        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == botonCrear) {
                crearPlaylist();
            } else if (e.getSource() == botonAgregar) {
                agregarContenido();
            } else if (e.getSource() == botonQuitar) {
                quitarContenido();
            }
        }

        public void valueChanged(ListSelectionEvent e) {
            if (!e.getValueIsAdjusting()) {
                mostrarContenido();
            }
        }
    }
}
