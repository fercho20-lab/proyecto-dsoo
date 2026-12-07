import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import java.awt.*;
import java.awt.event.*;

public class VentanaArtistas extends JPanel {
    private static final int WIDTH = 640;
    private static final int HEIGHT = 500;
    private Biblioteca biblioteca;
    private JTree arbol;
    private JButton botonAgregarArtista;
    private JButton botonAgregarAlbum;

    public VentanaArtistas(Biblioteca biblioteca) {
        this.biblioteca = biblioteca;
        setLayout(new BorderLayout());
        createContents();
        actualizar();
    }

    private void createContents() {
        add(Estilo.encabezado("Artistas y álbumes", "Explora los artistas, sus álbumes y canciones"), BorderLayout.NORTH);

        arbol = new JTree();
        arbol.setRowHeight(26);
        arbol.setRootVisible(false);
        arbol.setShowsRootHandles(true);
        JPanel centro = new JPanel(new BorderLayout());
        centro.setBackground(Estilo.FONDO);
        centro.setBorder(new EmptyBorder(0, 20, 0, 20));
        centro.add(Estilo.scroll(arbol), BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        JPanel sur = Estilo.barraBotones();
        botonAgregarArtista = Estilo.boton("Agregar artista");
        botonAgregarAlbum = Estilo.botonGris("Agregar album");
        botonAgregarArtista.addActionListener(new Listener());
        botonAgregarAlbum.addActionListener(new Listener());
        sur.add(botonAgregarArtista);
        sur.add(botonAgregarAlbum);
        add(sur, BorderLayout.SOUTH);
    }

    private void actualizar() {
        DefaultMutableTreeNode raiz = new DefaultMutableTreeNode("Artistas");
        int i = 0;
        while (i < biblioteca.getArtistas().size()) {
            Artista artista = biblioteca.getArtistas().get(i);
            DefaultMutableTreeNode nodoArtista = new DefaultMutableTreeNode(artista.getNombre());
            int j = 0;
            while (j < artista.getAlbumes().size()) {
                Album album = artista.getAlbumes().get(j);
                String palabra = " canciones";
                if (album.getCanciones().size() == 1) {
                    palabra = " cancion";
                }
                DefaultMutableTreeNode nodoAlbum = new DefaultMutableTreeNode(album + " - " + album.getCanciones().size() + palabra);
                int k = 0;
                while (k < album.getCanciones().size()) {
                    Cancion c = album.getCanciones().get(k);
                    nodoAlbum.add(new DefaultMutableTreeNode(c.getTitulo() + "  (" + c.getDuracionTexto() + ")"));
                    k = k + 1;
                }
                nodoArtista.add(nodoAlbum);
                j = j + 1;
            }
            raiz.add(nodoArtista);
            i = i + 1;
        }
        arbol.setModel(new DefaultTreeModel(raiz));
        int fila = 0;
        while (fila < arbol.getRowCount()) {
            arbol.expandRow(fila);
            fila = fila + 1;
        }
    }

    private void agregarArtista() {
        String nombre = JOptionPane.showInputDialog(this, "Nombre del artista:");
        if (nombre == null) {
            return;
        }
        nombre = nombre.trim();
        if (nombre.length() == 0) {
            Aviso.mensaje(this, "Escribe el nombre");
        } else if (biblioteca.existeArtista(nombre)) {
            Aviso.mensaje(this, "Ese artista ya existe");
        } else {
            biblioteca.agregarArtista(new Artista(nombre));
            actualizar();
        }
    }

    private void agregarAlbum() {
        if (biblioteca.getArtistas().size() == 0) {
            Aviso.mensaje(this, "Primero registra un artista");
            return;
        }
        JComboBox<Artista> artista = new JComboBox<Artista>();
        int i = 0;
        while (i < biblioteca.getArtistas().size()) {
            artista.addItem(biblioteca.getArtistas().get(i));
            i = i + 1;
        }
        JTextField titulo = new JTextField(15);
        JTextField anio = new JTextField(15);
        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        panel.add(new JLabel("Artista:"));
        panel.add(artista);
        panel.add(new JLabel("Titulo del album:"));
        panel.add(titulo);
        panel.add(new JLabel("Anio:"));
        panel.add(anio);
        int respuesta = JOptionPane.showConfirmDialog(this, panel, "Agregar album", JOptionPane.OK_CANCEL_OPTION);
        if (respuesta != JOptionPane.OK_OPTION) {
            return;
        }
        if (titulo.getText().trim().length() == 0) {
            Aviso.mensaje(this, "Escribe el titulo del album");
            return;
        }
        int numero;
        try {
            numero = Integer.parseInt(anio.getText().trim());
        } catch (NumberFormatException ex) {
            Aviso.mensaje(this, "El anio debe ser un numero");
            return;
        }
        if (numero < 1900 || numero > 2100) {
            Aviso.mensaje(this, "Anio no valido");
            return;
        }
        Artista elegido = (Artista) artista.getSelectedItem();
        Album album = new Album(titulo.getText().trim(), numero);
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
        actualizar();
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
            if (e.getSource() == botonAgregarArtista) {
                agregarArtista();
            } else if (e.getSource() == botonAgregarAlbum) {
                agregarAlbum();
            }
        }
    }
}
