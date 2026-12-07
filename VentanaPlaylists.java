import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class VentanaPlaylists extends JPanel {
    private Biblioteca biblioteca;
    private JComboBox<Playlist> selector;
    private JTextArea detalle;
    private JTextField campoNueva;
    private JComboBox<Contenido> comboAgregar;
    private JComboBox<Contenido> comboQuitar;
    private JButton botonVer;
    private JButton botonCrear;
    private JButton botonAgregar;
    private JButton botonQuitar;
    private Playlist enPantalla; // playlist cuyos combos estan cargados

    public VentanaPlaylists(Biblioteca biblioteca) {
        this.biblioteca = biblioteca;
        setLayout(new BorderLayout());
        createContents();
        cargarPlaylists(null);
    }

    private void createContents() {
        add(Estilo.encabezado("Playlists", "Tus listas personales, " + biblioteca.getUsuarioActual()), BorderLayout.NORTH);

        // Centro: selector de playlist y su contenido
        selector = new JComboBox<Playlist>();
        botonVer = Estilo.boton("Ver playlist");
        botonVer.addActionListener(new Listener());
        JPanel fila = Estilo.panel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        fila.add(selector);
        fila.add(botonVer);
        detalle = Estilo.area();
        JPanel centro = Estilo.panel(new BorderLayout(0, 12));
        centro.add(fila, BorderLayout.NORTH);
        centro.add(detalle, BorderLayout.CENTER);
        add(Estilo.margen(centro, 20, 8), BorderLayout.CENTER);

        // Abajo: crear, agregar y quitar
        JPanel sur = Estilo.panel(new GridLayout(3, 3, 8, 8));
        campoNueva = Estilo.campo(20);
        botonCrear = Estilo.boton("Crear playlist");
        comboAgregar = new JComboBox<Contenido>();
        botonAgregar = Estilo.botonGris("Agregar");
        comboQuitar = new JComboBox<Contenido>();
        botonQuitar = Estilo.botonPeligro("Quitar");
        botonCrear.addActionListener(new Listener());
        botonAgregar.addActionListener(new Listener());
        botonQuitar.addActionListener(new Listener());
        sur.add(Estilo.etiqueta("Nueva playlist:"));
        sur.add(campoNueva);
        sur.add(botonCrear);
        sur.add(Estilo.etiqueta("Agregar a la playlist elegida:"));
        sur.add(comboAgregar);
        sur.add(botonAgregar);
        sur.add(Estilo.etiqueta("Quitar de la playlist elegida:"));
        sur.add(comboQuitar);
        sur.add(botonQuitar);
        add(Estilo.margen(sur, 20, 10), BorderLayout.SOUTH);
    }

    // Vuelve a llenar el selector y deja elegida la indicada (o la primera)
    private void cargarPlaylists(Playlist seleccionar) {
        selector.removeAllItems();
        Usuario usuario = biblioteca.getUsuarioActual();
        int i = 0;
        while (i < usuario.getPlaylists().size()) {
            selector.addItem(usuario.getPlaylists().get(i));
            i = i + 1;
        }
        if (seleccionar != null) {
            selector.setSelectedItem(seleccionar);
        } else if (selector.getItemCount() > 0) {
            selector.setSelectedIndex(0);
        }
        mostrarPlaylist();
    }

    private void mostrarPlaylist() {
        enPantalla = (Playlist) selector.getSelectedItem();
        comboAgregar.removeAllItems();
        comboQuitar.removeAllItems();
        if (enPantalla == null) {
            detalle.setText("El usuario no tiene playlists. Crea una nueva abajo.");
            return;
        }
        int i = 0;
        while (i < biblioteca.getContenidos().size()) {
            Contenido c = biblioteca.getContenidos().get(i);
            if (biblioteca.puedeAgregarAPlaylist(enPantalla, c)) {
                comboAgregar.addItem(c);
            }
            i = i + 1;
        }
        String texto = "";
        i = 0;
        while (i < enPantalla.getContenidos().size()) {
            Contenido c = enPantalla.getContenidos().get(i);
            comboQuitar.addItem(c);
            texto = texto + c.getTitulo() + " (" + c.getTipo() + ", " + c.getDuracionTexto() + ")\n";
            i = i + 1;
        }
        if (enPantalla.getContenidos().size() == 0) {
            texto = "Esta playlist está vacía\n";
        }
        int total = enPantalla.getDuracionTotal();
        int segundos = total % 60;
        String tiempo = (total / 60) + ":" + segundos;
        if (segundos < 10) {
            tiempo = (total / 60) + ":0" + segundos;
        }
        detalle.setText(texto + "\n" + enPantalla.getContenidos().size() + " elementos - duración total " + tiempo);
    }

    private void crearPlaylist() {
        String nombre = campoNueva.getText().trim();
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
        campoNueva.setText("");
        cargarPlaylists(nueva);
    }

    private void agregarContenido() {
        Playlist playlist = (Playlist) selector.getSelectedItem();
        if (playlist == null) {
            Aviso.mensaje(this, "Primero crea una playlist");
            return;
        }
        if (playlist != enPantalla) {
            Aviso.mensaje(this, "Pulsa primero \"Ver playlist\" con la playlist elegida");
            return;
        }
        Contenido c = (Contenido) comboAgregar.getSelectedItem();
        if (c == null) {
            Aviso.mensaje(this, "No hay más contenido para agregar");
            return;
        }
        biblioteca.agregarAPlaylist(playlist, c);
        cargarPlaylists(playlist);
    }

    private void quitarContenido() {
        Playlist playlist = (Playlist) selector.getSelectedItem();
        if (playlist == null || playlist != enPantalla) {
            Aviso.mensaje(this, "Pulsa primero \"Ver playlist\" con la playlist elegida");
            return;
        }
        Contenido c = (Contenido) comboQuitar.getSelectedItem();
        if (c == null) {
            Aviso.mensaje(this, "La playlist no tiene contenido");
            return;
        }
        biblioteca.quitarDePlaylist(playlist, c);
        cargarPlaylists(playlist);
    }

    private class Listener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == botonVer) {
                mostrarPlaylist();
            } else if (e.getSource() == botonCrear) {
                crearPlaylist();
            } else if (e.getSource() == botonAgregar) {
                agregarContenido();
            } else if (e.getSource() == botonQuitar) {
                quitarContenido();
            }
        }
    }
}