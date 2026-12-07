import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class VentanaArtistas extends JPanel {
    private Biblioteca biblioteca;
    private JComboBox<Artista> selector;
    private JTextArea detalle;
    private JTextField campoArtista;
    private JTextField campoTituloAlbum;
    private JTextField campoAnio;
    private JButton botonVer;
    private JButton botonAgregarArtista;
    private JButton botonAgregarAlbum;

    public VentanaArtistas(Biblioteca biblioteca) {
        this.biblioteca = biblioteca;
        setLayout(new BorderLayout());
        createContents();
        actualizarSelector();
        mostrarDetalle();
    }

    private void createContents() {
        add(Estilo.encabezado("Artistas y álbumes", "Elige un artista para ver sus álbumes y canciones"), BorderLayout.NORTH);

        // Centro: selector de artista y detalle en texto
        selector = new JComboBox<Artista>();
        botonVer = Estilo.boton("Ver artista");
        botonVer.addActionListener(new Listener());
        JPanel fila = Estilo.panel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        fila.add(selector);
        fila.add(botonVer);
        detalle = Estilo.area();
        JPanel centro = Estilo.panel(new BorderLayout(0, 12));
        centro.add(fila, BorderLayout.NORTH);
        centro.add(detalle, BorderLayout.CENTER);
        add(Estilo.margen(centro, 20, 8), BorderLayout.CENTER);

        // Abajo: formularios de nuevo artista y nuevo album
        JPanel sur = Estilo.panel(new GridLayout(3, 3, 8, 8));
        campoArtista = Estilo.campo(20);
        botonAgregarArtista = Estilo.boton("Agregar artista");
        botonAgregarArtista.addActionListener(new Listener());
        campoTituloAlbum = Estilo.campo(20);
        campoAnio = Estilo.campo(20);
        botonAgregarAlbum = Estilo.botonGris("Agregar álbum al artista elegido");
        botonAgregarAlbum.addActionListener(new Listener());
        sur.add(Estilo.etiqueta("Nuevo artista:"));
        sur.add(campoArtista);
        sur.add(botonAgregarArtista);
        sur.add(Estilo.etiqueta("Título del álbum:"));
        sur.add(campoTituloAlbum);
        sur.add(new JLabel());
        sur.add(Estilo.etiqueta("Año del álbum:"));
        sur.add(campoAnio);
        sur.add(botonAgregarAlbum);
        add(Estilo.margen(sur, 20, 10), BorderLayout.SOUTH);
    }

    private void actualizarSelector() {
        selector.removeAllItems();
        int i = 0;
        while (i < biblioteca.getArtistas().size()) {
            selector.addItem(biblioteca.getArtistas().get(i));
            i = i + 1;
        }
    }

    private void mostrarDetalle() {
        Artista artista = (Artista) selector.getSelectedItem();
        if (artista == null) {
            detalle.setText("Aún no hay artistas registrados.");
            return;
        }
        if (artista.getAlbumes().size() == 0) {
            detalle.setText("Este artista aún no tiene álbumes.");
            return;
        }
        String texto = "";
        int j = 0;
        while (j < artista.getAlbumes().size()) {
            Album album = artista.getAlbumes().get(j);
            texto = texto + album + " - " + album.getCanciones().size() + " canciones\n";
            int k = 0;
            while (k < album.getCanciones().size()) {
                Cancion c = album.getCanciones().get(k);
                texto = texto + "      " + c.getTitulo() + " (" + c.getDuracionTexto() + ")\n";
                k = k + 1;
            }
            texto = texto + "\n";
            j = j + 1;
        }
        detalle.setText(texto);
    }

    private void agregarArtista() {
        String nombre = campoArtista.getText().trim();
        if (nombre.length() == 0) {
            Aviso.mensaje(this, "Escribe el nombre del artista");
        } else if (biblioteca.existeArtista(nombre)) {
            Aviso.mensaje(this, "Ese artista ya existe");
        } else {
            biblioteca.agregarArtista(new Artista(nombre));
            campoArtista.setText("");
            actualizarSelector();
            selector.setSelectedIndex(selector.getItemCount() - 1);
            mostrarDetalle();
        }
    }

    private void agregarAlbum() {
        if (biblioteca.getArtistas().size() == 0) {
            Aviso.mensaje(this, "Primero registra un artista");
            return;
        }
        String titulo = campoTituloAlbum.getText().trim();
        if (titulo.length() == 0) {
            Aviso.mensaje(this, "Escribe el título del álbum");
            return;
        }
        String textoAnio = campoAnio.getText().trim();
        if (!Validar.esEntero(textoAnio, 4)) {
            Aviso.mensaje(this, "El año debe ser un número de 4 cifras");
            return;
        }
        int numero = Integer.parseInt(textoAnio);
        if (numero < 1900 || numero > 2100) {
            Aviso.mensaje(this, "Año no válido");
            return;
        }
        Artista elegido = (Artista) selector.getSelectedItem();
        Album album = new Album(titulo, numero);
        // Las canciones del artista que aun no estan en un album pasan a este album nuevo
        int j = 0;
        while (j < biblioteca.getContenidos().size()) {
            Contenido c = biblioteca.getContenidos().get(j);
            if (c instanceof Cancion && ((Cancion) c).getArtista() == elegido && !estaEnAlbum(elegido, (Cancion) c)) {
                album.agregarCancion((Cancion) c);
            }
            j = j + 1;
        }
        biblioteca.agregarAlbum(elegido, album);
        campoTituloAlbum.setText("");
        campoAnio.setText("");
        mostrarDetalle();
    }

    private boolean estaEnAlbum(Artista artista, Cancion cancion) {
        int i = 0;
        while (i < artista.getAlbumes().size()) {
            if (artista.getAlbumes().get(i).getCanciones().contains(cancion)) {
                return true;
            }
            i = i + 1;
        }
        return false;
    }

    private class Listener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == botonVer) {
                mostrarDetalle();
            } else if (e.getSource() == botonAgregarArtista) {
                agregarArtista();
            } else if (e.getSource() == botonAgregarAlbum) {
                agregarAlbum();
            }
        }
    }
}