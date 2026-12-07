import java.util.ArrayList;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class VentanaCanciones extends JPanel {
    private Biblioteca biblioteca;
    private ArrayList<Contenido> mostrados;
    private JTextField campoBusqueda;
    private JList<Contenido> listaVisual;
    private JTextArea detalle;
    private JButton botonBuscar;
    private JButton botonTodo;
    private JButton botonReproducir;
    private JButton botonFavorito;
    private JButton botonDetalle;
    private JButton botonEliminar;
    private JComboBox<String> comboTipo;
    private JTextField campoTitulo;
    private JTextField campoDuracion;
    private JComboBox<String> comboGenero;
    private JComboBox<Artista> comboArtista;
    private JComboBox<Album> comboAlbum;
    private JTextField campoAnfitrion;
    private JTextField campoEpisodio;
    private JButton botonGuardar;
    private JCheckBox checkConfirmarEliminar;

    public VentanaCanciones(Biblioteca biblioteca) {
        this.biblioteca = biblioteca;
        setLayout(new BorderLayout());
        createContents();
        actualizar(biblioteca.getContenidos());
    }

    private void createContents() {
        // Arriba: titulo y buscador
        JPanel norte = Estilo.panel(new BorderLayout());
        norte.add(Estilo.encabezado("Canciones y Podcasts", "Consulta el catálogo y administra sus canciones y podcasts"), BorderLayout.NORTH);
        JPanel busqueda = Estilo.panel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        campoBusqueda = Estilo.campo(24);
        campoBusqueda.addActionListener(new Listener());
        botonBuscar = Estilo.boton("Buscar");
        botonTodo = Estilo.botonGris("Ver todo");
        botonBuscar.addActionListener(new Listener());
        botonTodo.addActionListener(new Listener());
        busqueda.add(campoBusqueda);
        busqueda.add(botonBuscar);
        busqueda.add(botonTodo);
        norte.add(Estilo.margen(busqueda, 20, 0), BorderLayout.SOUTH);
        add(norte, BorderLayout.NORTH);

        // Centro: lista de contenido y detalle del elemento elegido
        listaVisual = new JList<Contenido>();
        listaVisual.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaVisual.setBackground(Estilo.TARJETA);
        listaVisual.setForeground(Estilo.TEXTO);
        listaVisual.setFont(Estilo.NORMAL);
        detalle = Estilo.area();
        JPanel centro = Estilo.panel(new GridLayout(1, 2, 14, 0));
        centro.add(listaVisual);
        centro.add(detalle);
        add(Estilo.margen(centro, 20, 8), BorderLayout.CENTER);

        // Abajo: formulario de registro y botones de accion
        JPanel formulario = Estilo.panel(new GridLayout(5, 4, 8, 8));
        comboTipo = new JComboBox<String>(new String[] {"Cancion", "Podcast"});
        campoTitulo = Estilo.campo(15);
        campoDuracion = Estilo.campo(15);
        comboGenero = new JComboBox<String>(Genero.GENEROS);
        comboArtista = new JComboBox<Artista>();
        int i = 0;
        while (i < biblioteca.getArtistas().size()) {
            comboArtista.addItem(biblioteca.getArtistas().get(i));
            i = i + 1;
        }
        comboAlbum = new JComboBox<Album>();
        actualizarAlbumes();
        comboArtista.addActionListener(new Listener());
        campoAnfitrion = Estilo.campo(15);
        campoEpisodio = Estilo.campo(15);
        botonGuardar = Estilo.boton("Guardar en catálogo");
        botonGuardar.addActionListener(new Listener());
        formulario.add(Estilo.etiqueta("Tipo:"));
        formulario.add(comboTipo);
        formulario.add(Estilo.etiqueta("Título:"));
        formulario.add(campoTitulo);
        formulario.add(Estilo.etiqueta("Duración (segundos):"));
        formulario.add(campoDuracion);
        formulario.add(Estilo.etiqueta("Género (canción):"));
        formulario.add(comboGenero);
        formulario.add(Estilo.etiqueta("Artista (canción):"));
        formulario.add(comboArtista);
        formulario.add(Estilo.etiqueta("Álbum (canción):"));
        formulario.add(comboAlbum);
        formulario.add(Estilo.etiqueta("Anfitrión (podcast):"));
        formulario.add(campoAnfitrion);
        formulario.add(Estilo.etiqueta("Episodio (podcast):"));
        formulario.add(campoEpisodio);
        formulario.add(new JLabel());
        formulario.add(botonGuardar);
        botonReproducir = Estilo.boton("Reproducir");
        botonFavorito = Estilo.botonGris("Favorito");
        botonDetalle = Estilo.botonGris("Ver detalle");
        botonEliminar = Estilo.botonPeligro("Eliminar");
        botonReproducir.addActionListener(new Listener());
        botonFavorito.addActionListener(new Listener());
        botonDetalle.addActionListener(new Listener());
        botonEliminar.addActionListener(new Listener());
        JPanel acciones = Estilo.panel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        acciones.add(botonReproducir);
        acciones.add(botonFavorito);
        acciones.add(botonDetalle);
        checkConfirmarEliminar = new JCheckBox("Confirmar al eliminar");
        checkConfirmarEliminar.setBackground(Estilo.FONDO);
        checkConfirmarEliminar.setForeground(Estilo.TEXTO_SUAVE);
        checkConfirmarEliminar.setFont(Estilo.NORMAL); acciones.add(checkConfirmarEliminar);
        acciones.add(botonEliminar);
        JPanel sur = Estilo.panel(new BorderLayout(0, 10));
        sur.add(formulario, BorderLayout.CENTER);
        sur.add(acciones, BorderLayout.SOUTH);
        add(Estilo.margen(sur, 20, 10), BorderLayout.SOUTH);
    }

    // Llena la lista visual con los contenidos recibidos
    private void actualizar(ArrayList<Contenido> lista) {
        mostrados = lista;
        Contenido[] datos = new Contenido[lista.size()];
        int i = 0;
        while (i < lista.size()) {
            datos[i] = lista.get(i);
            i = i + 1;
        }
        listaVisual.setListData(datos);
    }

    // Vuelve a llenar la lista y deja seleccionada la fila indicada
    private void refrescar(int fila) {
        actualizar(mostrados);
        listaVisual.setSelectedIndex(fila);
        mostrarDetalle();
    }

    private Contenido elegido() {
        int fila = listaVisual.getSelectedIndex();
        if (fila < 0) {
            Aviso.mensaje(this, "Selecciona primero un contenido de la lista");
            return null;
        }
        return mostrados.get(fila);
    }

    private void mostrarDetalle() {
        Contenido c = elegido();
        if (c == null) {
            return;
        }
        String favorito = "no";
        if (biblioteca.getUsuarioActual().esFavorito(c)) {
            favorito = "sí";
        }
        detalle.setText(c.toString() + "\n\nDetalle: " + c.getDetalle()
                + "\nDuración: " + c.getDuracionTexto()
                + "\nReproducciones: " + c.getReproducciones()
                + "\nFavorito: " + favorito);
    }

    private void actualizarAlbumes() {
        comboAlbum.removeAllItems();
        Artista artista = (Artista) comboArtista.getSelectedItem();
        if (artista != null) {
            int i = 0;
            while (i < artista.getAlbumes().size()) {
                comboAlbum.addItem(artista.getAlbumes().get(i));
                i = i + 1;
            }
        }
    }

    private void guardarContenido() {
        String nombre = campoTitulo.getText().trim();
        if (nombre.length() == 0) {
            Aviso.mensaje(this, "Escribe el título del contenido.");
            return;
        }
        if (biblioteca.existeTitulo(nombre)) {
            Aviso.mensaje(this, "Ya existe un contenido con ese título en la biblioteca.");
            return;
        }
        String textoDuracion = campoDuracion.getText().trim();
        if (!Validar.esEntero(textoDuracion, 9)) {
            Aviso.mensaje(this, "La duración debe indicarse con un número entero de segundos.");
            return;
        }
        int segundos = Integer.parseInt(textoDuracion);
        if (segundos <= 0) {
            Aviso.mensaje(this, "La duración debe ser mayor que cero.");
            return;
        }
        if (comboTipo.getSelectedItem().equals("Cancion")) {
            if (comboArtista.getSelectedItem() == null) {
                Aviso.mensaje(this, "Primero agrega un artista desde la sección Artistas y álbumes.");
                return;
            }
            Artista artista = (Artista) comboArtista.getSelectedItem();
            Album album = (Album) comboAlbum.getSelectedItem();
            if (album == null) {
                Aviso.mensaje(this, "Primero agrega un álbum para el artista elegido desde Artistas y álbumes.");
                return;
            }
            Cancion cancion = new Cancion(nombre, segundos,
                    (String) comboGenero.getSelectedItem(), artista);
            cancion.setCreador(biblioteca.getUsuarioActual().getNombre());
            album.agregarCancion(cancion);
            biblioteca.agregarContenido(cancion);
        } else {
            String textoEpisodio = campoEpisodio.getText().trim();
            if (!Validar.esEntero(textoEpisodio, 9)) {
                Aviso.mensaje(this, "El número de episodio debe ser un número entero.");
                return;
            }
            if (campoAnfitrion.getText().trim().length() == 0) {
                Aviso.mensaje(this, "Escribe el nombre del anfitrión.");
                return;
            }
            Podcast podcast = new Podcast(nombre, segundos,
                    campoAnfitrion.getText().trim(), Integer.parseInt(textoEpisodio));
            podcast.setCreador(biblioteca.getUsuarioActual().getNombre());
            biblioteca.agregarContenido(podcast);
        }
        campoTitulo.setText("");
        campoDuracion.setText("");
        campoAnfitrion.setText("");
        campoEpisodio.setText("");
        campoBusqueda.setText("");
        actualizar(biblioteca.getContenidos());
    }

    private void eliminarContenido() {
        Contenido c = elegido();
        if (c == null) {
            return;
        }
        if (!checkConfirmarEliminar.isSelected()) {
            Aviso.mensaje(this, "Marca la casilla \"Confirmar al eliminar\" antes de borrar.");
            return;
        }
        String tituloEliminado = c.getTitulo();
        biblioteca.eliminarContenido(c); checkConfirmarEliminar.setSelected(false);
        campoBusqueda.setText("");
        detalle.setText("");
        actualizar(biblioteca.getContenidos());
        Aviso.mensaje(this, "Contenido eliminado: " + tituloEliminado);
    }

    private class Listener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == comboArtista) {
                actualizarAlbumes();
            } else if (e.getSource() == botonBuscar || e.getSource() == campoBusqueda) {
                actualizar(biblioteca.buscarPorTitulo(campoBusqueda.getText()));
            } else if (e.getSource() == botonTodo) {
                campoBusqueda.setText("");
                actualizar(biblioteca.getContenidos());
            } else if (e.getSource() == botonReproducir) {
                Contenido c = elegido();
                if (c != null) {
                    int fila = listaVisual.getSelectedIndex();
                    biblioteca.reproducir(c);
                    refrescar(fila);
                }
            } else if (e.getSource() == botonFavorito) {
                Contenido c = elegido();
                if (c != null) {
                    int fila = listaVisual.getSelectedIndex();
                    biblioteca.marcarFavorito(c);
                    refrescar(fila);
                }
            } else if (e.getSource() == botonDetalle) {
                mostrarDetalle();
            } else if (e.getSource() == botonEliminar) {
                eliminarContenido();
            } else if (e.getSource() == botonGuardar) {
                guardarContenido();
            }
        }
    }
}