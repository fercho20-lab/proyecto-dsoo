This file is a merged representation of the entire codebase, combined into a single document by Repomix.

<file_summary>
This section contains a summary of this file.

<purpose>
This file contains a packed representation of the entire repository's contents.
It is designed to be easily consumable by AI systems for analysis, code review,
or other automated processes.
</purpose>

<file_format>
The content is organized as follows:
1. This summary section
2. Repository information
3. Directory structure
4. Repository files (if enabled)
5. Multiple file entries, each consisting of:
  - File path as an attribute
  - Full contents of the file
</file_format>

<usage_guidelines>
- This file should be treated as read-only. Any changes should be made to the
  original repository files, not this packed version.
- When processing this file, use the file path to distinguish
  between different files in the repository.
- Be aware that this file may contain sensitive information. Handle it with
  the same level of security as you would the original repository.
</usage_guidelines>

<notes>
- Some files may have been excluded based on .gitignore rules and Repomix's configuration
- Binary files are not included in this packed representation. Please refer to the Repository Structure section for a complete list of file paths, including binary files
- Files matching patterns in .gitignore are excluded
- Files matching default ignore patterns are excluded
- Files are sorted by Git change count (files with more changes are at the bottom)
</notes>

</file_summary>

<directory_structure>
Album.java
Artista.java
Aviso.java
BaseDatos.java
Biblioteca.java
Cancion.java
Contenido.java
DatosDemo.java
Estilo.java
Favoritable.java
Genero.java
Playlist.java
Podcast.java
Principal.java
Reproducible.java
Usuario.java
Validar.java
VentanaAcceso.java
VentanaArtistas.java
VentanaCanciones.java
VentanaEstadisticas.java
VentanaPlaylists.java
VentanaPrincipal.java
</directory_structure>

<files>
This section contains the contents of the repository's files.

<file path="Album.java">
import java.util.ArrayList;

public class Album {
    private String titulo;
    private int anio;
    private ArrayList<Cancion> canciones;

    public Album(String titulo, int anio) {
        this.titulo = titulo;
        this.anio = anio;
        canciones = new ArrayList<Cancion>();
    }

    public void agregarCancion(Cancion cancion) {
        canciones.add(cancion);
    }

    public String getTitulo() {
        return titulo;
    }

    public int getAnio() {
        return anio;
    }

    public ArrayList<Cancion> getCanciones() {
        return canciones;
    }

    public String toString() {
        return titulo + " (" + anio + ")";
    }
}
</file>

<file path="Artista.java">
import java.util.ArrayList;

public class Artista {
    private String nombre;
    private ArrayList<Album> albumes;

    public Artista(String nombre) {
        this.nombre = nombre;
        albumes = new ArrayList<Album>();
    }

    public void agregarAlbum(Album album) {
        albumes.add(album);
    }

    public String getNombre() {
        return nombre;
    }

    public ArrayList<Album> getAlbumes() {
        return albumes;
    }

    public String toString() {
        return nombre;
    }
}
</file>

<file path="Aviso.java">
import java.awt.Component;
import javax.swing.JOptionPane;

public class Aviso {
    public static void mensaje(Component padre, String texto) {
        JOptionPane.showMessageDialog(padre, texto);
    }
}
</file>

<file path="BaseDatos.java">
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import javax.swing.JOptionPane;

// Acceso a la base de datos MySQL con JDBC (Tema 8).
// Claves de las tablas: artista(nombre), album(artista, titulo), contenido(titulo),
// usuario(nombre), playlist(usuario, nombre).
public class BaseDatos {
    public static final String NOMBRE = "biblioteca_musical";
    private static final String SERVIDOR = "jdbc:mysql://localhost:3306/";
    private static final String OPCIONES = "?useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=UTF-8";
    private String usuario;
    private String clave;
    private Connection conexion;

    public BaseDatos(String usuario, String clave) {
        this.usuario = usuario;
        this.clave = clave;
    }

    // Se conecta al servidor, crea la base de datos y las tablas si todavia no existen
    public void conectar() throws SQLException {
        Connection inicial = DriverManager.getConnection(SERVIDOR + OPCIONES, usuario, clave);
        Statement st = inicial.createStatement();
        st.executeUpdate("CREATE DATABASE IF NOT EXISTS " + NOMBRE + " CHARACTER SET utf8mb4");
        st.close();
        inicial.close();
        conexion = DriverManager.getConnection(SERVIDOR + NOMBRE + OPCIONES, usuario, clave);
        crearTablas();
    }

    private void crearTablas() throws SQLException {
        String[] tablas = {
            "CREATE TABLE IF NOT EXISTS artista ("
                + "nombre VARCHAR(80) NOT NULL PRIMARY KEY)",
            "CREATE TABLE IF NOT EXISTS album ("
                + "artista VARCHAR(80) NOT NULL, titulo VARCHAR(100) NOT NULL, anio INT NOT NULL, "
                + "PRIMARY KEY (artista, titulo), "
                + "FOREIGN KEY (artista) REFERENCES artista (nombre) ON DELETE CASCADE, "
                + "CHECK (anio BETWEEN 1900 AND 2100))",
            "CREATE TABLE IF NOT EXISTS contenido ("
                + "titulo VARCHAR(100) NOT NULL PRIMARY KEY, tipo VARCHAR(10) NOT NULL, "
                + "duracion INT NOT NULL, reproducciones INT NOT NULL DEFAULT 0, "
                + "genero VARCHAR(10), artista VARCHAR(80), album VARCHAR(100), "
                + "anfitrion VARCHAR(80), episodio INT, "
                + "CHECK (tipo IN ('Cancion', 'Podcast')), CHECK (duracion > 0), "
                + "FOREIGN KEY (artista) REFERENCES artista (nombre), "
                + "FOREIGN KEY (artista, album) REFERENCES album (artista, titulo))",
            "CREATE TABLE IF NOT EXISTS usuario ("
                + "nombre VARCHAR(60) NOT NULL PRIMARY KEY)",
            "CREATE TABLE IF NOT EXISTS playlist ("
                + "usuario VARCHAR(60) NOT NULL, nombre VARCHAR(80) NOT NULL, "
                + "PRIMARY KEY (usuario, nombre), "
                + "FOREIGN KEY (usuario) REFERENCES usuario (nombre) ON DELETE CASCADE)",
            "CREATE TABLE IF NOT EXISTS playlist_contenido ("
                + "usuario VARCHAR(60) NOT NULL, playlist VARCHAR(80) NOT NULL, "
                + "contenido VARCHAR(100) NOT NULL, posicion INT NOT NULL, "
                + "PRIMARY KEY (usuario, playlist, contenido), "
                + "FOREIGN KEY (usuario, playlist) REFERENCES playlist (usuario, nombre) ON DELETE CASCADE, "
                + "FOREIGN KEY (contenido) REFERENCES contenido (titulo) ON DELETE CASCADE)",
            "CREATE TABLE IF NOT EXISTS favorito ("
                + "usuario VARCHAR(60) NOT NULL, contenido VARCHAR(100) NOT NULL, "
                + "PRIMARY KEY (usuario, contenido), "
                + "FOREIGN KEY (usuario) REFERENCES usuario (nombre) ON DELETE CASCADE, "
                + "FOREIGN KEY (contenido) REFERENCES contenido (titulo) ON DELETE CASCADE)"
        };
        Statement st = conexion.createStatement();
        int i = 0;
        while (i < tablas.length) {
            st.executeUpdate(tablas[i]);
            i = i + 1;
        }
        st.close();
    }

    public void cerrar() {
        try {
            conexion.close();
        } catch (SQLException e) {
            // ya estaba cerrada
        }
    }

    public boolean estaVacia() throws SQLException {
        Statement st = conexion.createStatement();
        ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM usuario");
        rs.next();
        int total = rs.getInt(1);
        rs.close();
        st.close();
        return total == 0;
    }

    // Leer todo hacia la Biblioteca
    public void cargar(Biblioteca biblioteca) throws SQLException {
        Statement st = conexion.createStatement();
        HashMap<String, Artista> artistas = new HashMap<String, Artista>();
        HashMap<String, Album> albumes = new HashMap<String, Album>();
        HashMap<String, Contenido> contenidos = new HashMap<String, Contenido>();
        HashMap<String, Usuario> usuarios = new HashMap<String, Usuario>();

        ResultSet rs = st.executeQuery("SELECT nombre FROM artista ORDER BY nombre");
        while (rs.next()) {
            Artista a = new Artista(rs.getString("nombre"));
            artistas.put(a.getNombre(), a);
            biblioteca.agregarArtista(a);
        }
        rs.close();

        rs = st.executeQuery("SELECT artista, titulo, anio FROM album ORDER BY anio, titulo");
        while (rs.next()) {
            Album album = new Album(rs.getString("titulo"), rs.getInt("anio"));
            artistas.get(rs.getString("artista")).agregarAlbum(album);
            albumes.put(rs.getString("artista") + "|" + rs.getString("titulo"), album);
        }
        rs.close();

        rs = st.executeQuery("SELECT titulo, tipo, duracion, reproducciones, genero, artista, album, anfitrion, episodio "
                + "FROM contenido ORDER BY titulo");
        while (rs.next()) {
            Contenido c;
            if (rs.getString("tipo").equals("Cancion")) {
                Artista a = artistas.get(rs.getString("artista"));
                Cancion cancion = new Cancion(rs.getString("titulo"), rs.getInt("duracion"), rs.getString("genero"), a);
                if (rs.getString("album") != null) {
                    albumes.get(rs.getString("artista") + "|" + rs.getString("album")).agregarCancion(cancion);
                }
                c = cancion;
            } else {
                c = new Podcast(rs.getString("titulo"), rs.getInt("duracion"),
                        rs.getString("anfitrion"), rs.getInt("episodio"));
            }
            c.setReproducciones(rs.getInt("reproducciones"));
            contenidos.put(c.getTitulo(), c);
            biblioteca.agregarContenido(c);
        }
        rs.close();

        rs = st.executeQuery("SELECT nombre FROM usuario ORDER BY nombre");
        while (rs.next()) {
            Usuario u = new Usuario(rs.getString("nombre"));
            usuarios.put(u.getNombre(), u);
            biblioteca.agregarUsuario(u);
        }
        rs.close();

        HashMap<String, Playlist> playlists = new HashMap<String, Playlist>();
        rs = st.executeQuery("SELECT usuario, nombre FROM playlist ORDER BY usuario, nombre");
        while (rs.next()) {
            Playlist p = usuarios.get(rs.getString("usuario")).crearPlaylist(rs.getString("nombre"));
            playlists.put(rs.getString("usuario") + "|" + rs.getString("nombre"), p);
        }
        rs.close();

        rs = st.executeQuery("SELECT usuario, playlist, contenido FROM playlist_contenido ORDER BY posicion");
        while (rs.next()) {
            playlists.get(rs.getString("usuario") + "|" + rs.getString("playlist")).agregar(contenidos.get(rs.getString("contenido")));
        }
        rs.close();

        rs = st.executeQuery("SELECT usuario, contenido FROM favorito");
        while (rs.next()) {
            usuarios.get(rs.getString("usuario")).marcarFavorito(contenidos.get(rs.getString("contenido")));
        }
        rs.close();
        st.close();
    }

    // Guarda todo lo que hay en la Biblioteca (se usa la primera vez, con los datos de ejemplo)
    public void guardarTodo(Biblioteca biblioteca) throws SQLException {
        int i = 0;
        while (i < biblioteca.getArtistas().size()) {
            Artista a = biblioteca.getArtistas().get(i);
            guardarArtista(a);
            int j = 0;
            while (j < a.getAlbumes().size()) {
                guardarAlbum(a, a.getAlbumes().get(j));
                j = j + 1;
            }
            i = i + 1;
        }
        i = 0;
        while (i < biblioteca.getContenidos().size()) {
            Contenido c = biblioteca.getContenidos().get(i);
            guardarContenido(c);
            i = i + 1;
        }
        i = 0;
        while (i < biblioteca.getArtistas().size()) {
            Artista a = biblioteca.getArtistas().get(i);
            int j = 0;
            while (j < a.getAlbumes().size()) {
                asignarAlbum(a, a.getAlbumes().get(j));
                j = j + 1;
            }
            i = i + 1;
        }
        i = 0;
        while (i < biblioteca.getUsuarios().size()) {
            Usuario u = biblioteca.getUsuarios().get(i);
            guardarUsuario(u);
            int j = 0;
            while (j < u.getPlaylists().size()) {
                Playlist p = u.getPlaylists().get(j);
                guardarPlaylist(u, p);
                int k = 0;
                while (k < p.getContenidos().size()) {
                    agregarAPlaylist(u, p, p.getContenidos().get(k));
                    k = k + 1;
                }
                j = j + 1;
            }
            j = 0;
            while (j < u.getFavoritos().size()) {
                guardarFavorito(u, u.getFavoritos().get(j), true);
                j = j + 1;
            }
            i = i + 1;
        }
    }

    // ---------- Escrituras sueltas ----------

    public void guardarArtista(Artista artista) throws SQLException {
        PreparedStatement ps = conexion.prepareStatement("INSERT INTO artista (nombre) VALUES (?)");
        ps.setString(1, artista.getNombre());
        ps.executeUpdate();
        ps.close();
    }

    public void guardarAlbum(Artista artista, Album album) throws SQLException {
        PreparedStatement ps = conexion.prepareStatement("INSERT INTO album (artista, titulo, anio) VALUES (?, ?, ?)");
        ps.setString(1, artista.getNombre());
        ps.setString(2, album.getTitulo());
        ps.setInt(3, album.getAnio());
        ps.executeUpdate();
        ps.close();
    }

    // Marca en cada cancion del album a que album pertenece
    public void asignarAlbum(Artista artista, Album album) throws SQLException {
        PreparedStatement ps = conexion.prepareStatement("UPDATE contenido SET album = ? WHERE titulo = ? AND artista = ?");
        int i = 0;
        while (i < album.getCanciones().size()) {
            ps.setString(1, album.getTitulo());
            ps.setString(2, album.getCanciones().get(i).getTitulo());
            ps.setString(3, artista.getNombre());
            ps.executeUpdate();
            i = i + 1;
        }
        ps.close();
    }

    public void guardarContenido(Contenido c) throws SQLException {
        PreparedStatement ps = conexion.prepareStatement("INSERT INTO contenido "
                + "(titulo, tipo, duracion, reproducciones, genero, artista, anfitrion, episodio) VALUES (?, ?, ?, ?, ?, ?, ?, ?)");
        ps.setString(1, c.getTitulo());
        ps.setString(2, c.getTipo());
        ps.setInt(3, c.getDuracionSegundos());
        ps.setInt(4, c.getReproducciones());
        if (c instanceof Cancion) {
            Cancion cancion = (Cancion) c;
            ps.setString(5, cancion.getGenero());
            ps.setString(6, cancion.getArtista().getNombre());
            ps.setNull(7, java.sql.Types.VARCHAR);
            ps.setNull(8, java.sql.Types.INTEGER);
        } else {
            Podcast podcast = (Podcast) c;
            ps.setNull(5, java.sql.Types.VARCHAR);
            ps.setNull(6, java.sql.Types.VARCHAR);
            ps.setString(7, podcast.getAnfitrion());
            ps.setInt(8, podcast.getEpisodio());
        }
        ps.executeUpdate();
        ps.close();
    }

    public void eliminarContenido(Contenido c) throws SQLException {
        PreparedStatement ps = conexion.prepareStatement("DELETE FROM contenido WHERE titulo = ?");
        ps.setString(1, c.getTitulo());
        ps.executeUpdate();
        ps.close();
    }

    public void actualizarReproducciones(Contenido c) throws SQLException {
        PreparedStatement ps = conexion.prepareStatement("UPDATE contenido SET reproducciones = ? WHERE titulo = ?");
        ps.setInt(1, c.getReproducciones());
        ps.setString(2, c.getTitulo());
        ps.executeUpdate();
        ps.close();
    }

    public void guardarUsuario(Usuario u) throws SQLException {
        PreparedStatement ps = conexion.prepareStatement("INSERT INTO usuario (nombre) VALUES (?)");
        ps.setString(1, u.getNombre());
        ps.executeUpdate();
        ps.close();
    }

    public void guardarFavorito(Usuario u, Contenido c, boolean esFavorito) throws SQLException {
        PreparedStatement ps;
        if (esFavorito) {
            ps = conexion.prepareStatement("INSERT INTO favorito (usuario, contenido) VALUES (?, ?)");
        } else {
            ps = conexion.prepareStatement("DELETE FROM favorito WHERE usuario = ? AND contenido = ?");
        }
        ps.setString(1, u.getNombre());
        ps.setString(2, c.getTitulo());
        ps.executeUpdate();
        ps.close();
    }

    public void guardarPlaylist(Usuario u, Playlist p) throws SQLException {
        PreparedStatement ps = conexion.prepareStatement("INSERT INTO playlist (usuario, nombre) VALUES (?, ?)");
        ps.setString(1, u.getNombre());
        ps.setString(2, p.getNombre());
        ps.executeUpdate();
        ps.close();
    }

    public void agregarAPlaylist(Usuario u, Playlist p, Contenido c) throws SQLException {
        PreparedStatement consulta = conexion.prepareStatement("SELECT MAX(posicion) FROM playlist_contenido "
                + "WHERE usuario = ? AND playlist = ?");
        consulta.setString(1, u.getNombre());
        consulta.setString(2, p.getNombre());
        ResultSet rs = consulta.executeQuery();
        rs.next();
        // Si no hay filas, getInt devuelve 0 (MAX es NULL), asi que la primera posicion es 1
        int posicion = rs.getInt(1) + 1;
        rs.close();
        consulta.close();
        PreparedStatement ps = conexion.prepareStatement("INSERT INTO playlist_contenido (usuario, playlist, contenido, posicion) "
                + "VALUES (?, ?, ?, ?)");
        ps.setString(1, u.getNombre());
        ps.setString(2, p.getNombre());
        ps.setString(3, c.getTitulo());
        ps.setInt(4, posicion);
        ps.executeUpdate();
        ps.close();
    }

    public void quitarDePlaylist(Usuario u, Playlist p, Contenido c) throws SQLException {
        PreparedStatement ps = conexion.prepareStatement("DELETE FROM playlist_contenido WHERE usuario = ? AND playlist = ? AND contenido = ?");
        ps.setString(1, u.getNombre());
        ps.setString(2, p.getNombre());
        ps.setString(3, c.getTitulo());
        ps.executeUpdate();
        ps.close();
    }

    // Muestra el error de la base de datos sin cerrar el programa
    public static void error(SQLException e) {
        JOptionPane.showMessageDialog(null, "Error en la base de datos:\n" + e.getMessage(), "Base de datos", JOptionPane.ERROR_MESSAGE);
    }
}
</file>

<file path="Biblioteca.java">
import java.sql.SQLException;
import java.util.ArrayList;

public class Biblioteca {
    private ArrayList<Contenido> contenidos;
    private ArrayList<Artista> artistas;
    private ArrayList<Usuario> usuarios;
    private Usuario usuarioActual;
    private BaseDatos baseDatos; // null = se trabaja solo en memoria

    public Biblioteca() {
        contenidos = new ArrayList<Contenido>();
        artistas = new ArrayList<Artista>();
        usuarios = new ArrayList<Usuario>();
        usuarioActual = null;
    }

    public void setBaseDatos(BaseDatos baseDatos) {
        this.baseDatos = baseDatos;
    }

    public boolean usaBaseDatos() {
        return baseDatos != null;
    }

    public void agregarContenido(Contenido contenido) {
        contenidos.add(contenido);
        if (baseDatos != null) {
            try {
                baseDatos.guardarContenido(contenido);
            } catch (SQLException e) {
                BaseDatos.error(e);
            }
        }
    }

    public void agregarArtista(Artista artista) {
        artistas.add(artista);
        if (baseDatos != null) {
            try {
                baseDatos.guardarArtista(artista);
            } catch (SQLException e) {
                BaseDatos.error(e);
            }
        }
    }

    // El album ya debe traer sus canciones
    public void agregarAlbum(Artista artista, Album album) {
        artista.agregarAlbum(album);
        if (baseDatos != null) {
            try {
                baseDatos.guardarAlbum(artista, album);
                baseDatos.asignarAlbum(artista, album);
            } catch (SQLException e) {
                BaseDatos.error(e);
            }
        }
    }

    public void reproducir(Contenido contenido) {
        usuarioActual.reproducir(contenido);
        if (baseDatos != null) {
            try {
                baseDatos.actualizarReproducciones(contenido);
            } catch (SQLException e) {
                BaseDatos.error(e);
            }
        }
    }

    public void marcarFavorito(Contenido contenido) {
        usuarioActual.marcarFavorito(contenido);
        if (baseDatos != null) {
            try {
                baseDatos.guardarFavorito(usuarioActual, contenido, usuarioActual.esFavorito(contenido));
            } catch (SQLException e) {
                BaseDatos.error(e);
            }
        }
    }

    public Playlist crearPlaylist(String nombre) {
        Playlist playlist = usuarioActual.crearPlaylist(nombre);
        if (baseDatos != null) {
            try {
                baseDatos.guardarPlaylist(usuarioActual, playlist);
            } catch (SQLException e) {
                BaseDatos.error(e);
            }
        }
        return playlist;
    }

    public void agregarAPlaylist(Playlist playlist, Contenido contenido) {
        playlist.agregar(contenido);
        if (baseDatos != null) {
            try {
                baseDatos.agregarAPlaylist(usuarioActual, playlist, contenido);
            } catch (SQLException e) {
                BaseDatos.error(e);
            }
        }
    }

    public void quitarDePlaylist(Playlist playlist, Contenido contenido) {
        playlist.quitar(contenido);
        if (baseDatos != null) {
            try {
                baseDatos.quitarDePlaylist(usuarioActual, playlist, contenido);
            } catch (SQLException e) {
                BaseDatos.error(e);
            }
        }
    }

    public void agregarUsuario(Usuario usuario) {
        usuarios.add(usuario);
        if (usuarioActual == null) {
            usuarioActual = usuario;
        }
    }

    public ArrayList<Contenido> getContenidos() {
        return contenidos;
    }

    public ArrayList<Artista> getArtistas() {
        return artistas;
    }

    public ArrayList<Usuario> getUsuarios() {
        return usuarios;
    }

    public Usuario getUsuarioActual() {
        return usuarioActual;
    }

    public void setUsuarioActual(Usuario usuario) {
        usuarioActual = usuario;
    }

    public ArrayList<Contenido> buscarPorTitulo(String texto) {
        ArrayList<Contenido> resultado = new ArrayList<Contenido>();
        String buscado = texto.toLowerCase();
        int i = 0;
        while (i < contenidos.size()) {
            if (contenidos.get(i).getTitulo().toLowerCase().contains(buscado)) {
                resultado.add(contenidos.get(i));
            }
            i = i + 1;
        }
        return resultado;
    }

    public ArrayList<Cancion> filtrarPorGenero(String genero) {
        ArrayList<Cancion> resultado = new ArrayList<Cancion>();
        int i = 0;
        while (i < contenidos.size()) {
            if (contenidos.get(i) instanceof Cancion) {
                Cancion cancion = (Cancion) contenidos.get(i);
                if (cancion.getGenero().equals(genero)) {
                    resultado.add(cancion);
                }
            }
            i = i + 1;
        }
        return resultado;
    }

    public int contarCanciones() {
        int total = 0;
        int i = 0;
        while (i < contenidos.size()) {
            if (contenidos.get(i) instanceof Cancion) {
                total = total + 1;
            }
            i = i + 1;
        }
        return total;
    }

    public int contarPodcasts() {
        int total = 0;
        int i = 0;
        while (i < contenidos.size()) {
            if (contenidos.get(i) instanceof Podcast) {
                total = total + 1;
            }
            i = i + 1;
        }
        return total;
    }

    public int contarReproduccionesTotales() {
        int total = 0;
        int i = 0;
        while (i < contenidos.size()) {
            total = total + contenidos.get(i).getReproducciones();
            i = i + 1;
        }
        return total;
    }

    public Contenido obtenerMasReproducido() {
        Contenido mejor = null;
        int i = 0;
        while (i < contenidos.size()) {
            Contenido c = contenidos.get(i);
            if (c.getReproducciones() > 0 && (mejor == null || c.getReproducciones() > mejor.getReproducciones())) {
                mejor = c;
            }
            i = i + 1;
        }
        return mejor;
    }

    public boolean existeTitulo(String titulo) {
        int i = 0;
        while (i < contenidos.size()) {
            if (contenidos.get(i).getTitulo().equalsIgnoreCase(titulo.trim())) {
                return true;
            }
            i = i + 1;
        }
        return false;
    }

    public boolean existeArtista(String nombre) {
        int i = 0;
        while (i < artistas.size()) {
            if (artistas.get(i).getNombre().equalsIgnoreCase(nombre.trim())) {
                return true;
            }
            i = i + 1;
        }
        return false;
    }

    public boolean puedeAgregarAPlaylist(Playlist playlist, Contenido contenido) {
        return playlist != null && contenido != null && !playlist.getContenidos().contains(contenido);
    }

    // Elimina el contenido de la biblioteca y de todo lugar donde estuviera (playlists, favoritos, albumes)
    public void eliminarContenido(Contenido contenido) {
        if (baseDatos != null) {
            try {
                baseDatos.eliminarContenido(contenido);
            } catch (SQLException e) {
                BaseDatos.error(e);
                return;
            }
        }
        contenidos.remove(contenido);
        int i = 0;
        while (i < usuarios.size()) {
            Usuario u = usuarios.get(i);
            u.getFavoritos().remove(contenido);
            int j = 0;
            while (j < u.getPlaylists().size()) {
                u.getPlaylists().get(j).quitar(contenido);
                j = j + 1;
            }
            i = i + 1;
        }
        i = 0;
        while (i < artistas.size()) {
            int j = 0;
            while (j < artistas.get(i).getAlbumes().size()) {
                artistas.get(i).getAlbumes().get(j).getCanciones().remove(contenido);
                j = j + 1;
            }
            i = i + 1;
        }
    }
}
</file>

<file path="Cancion.java">
public class Cancion extends Contenido {
    private String genero;
    private Artista artista;

    public Cancion(String titulo, int duracionSegundos, String genero, Artista artista) {
        super(titulo, duracionSegundos);
        this.genero = genero;
        this.artista = artista;
    }

    public String getGenero() {
        return genero;
    }

    public Artista getArtista() {
        return artista;
    }

    public String getTipo() {
        return "Cancion";
    }

    public String getDetalle() {
        return artista.getNombre() + " (" + genero + ")";
    }
}
</file>

<file path="Contenido.java">
public abstract class Contenido implements Reproducible, Favoritable {
    private String titulo;
    private int duracionSegundos;
    private int reproducciones;
    private boolean favorito;

    public Contenido(String titulo, int duracionSegundos) {
        this.titulo = titulo;
        this.duracionSegundos = duracionSegundos;
        reproducciones = 0;
        favorito = false;
    }

    public void reproducir() {
        reproducciones = reproducciones + 1;
    }

    public void marcarFavorito() {
        favorito = !favorito;
    }

    public boolean esFavorito() {
        return favorito;
    }

    public String getTitulo() {
        return titulo;
    }

    public int getDuracionSegundos() {
        return duracionSegundos;
    }

    public void setReproducciones(int reproducciones) {
        this.reproducciones = reproducciones;
    }

    public int getReproducciones() {
        return reproducciones;
    }

    public String getDuracionTexto() {
        int minutos = duracionSegundos / 60;
        int segundos = duracionSegundos % 60;
        if (segundos < 10) {
            return minutos + ":0" + segundos;
        }
        return minutos + ":" + segundos;
    }

    public abstract String getTipo();

    public abstract String getDetalle();

    public String toString() {
        return getTipo() + " - " + titulo;
    }
}
</file>

<file path="DatosDemo.java">
public class DatosDemo {
    public static void cargar(Biblioteca biblioteca) {
        Artista soda = new Artista("Soda Stereo");
        Album dynamo = new Album("Dynamo", 1992);
        Cancion c1 = new Cancion("En la ciudad de la furia", 340, Genero.ROCK, soda);
        Cancion c2 = new Cancion("De musica ligera", 213, Genero.ROCK, soda);
        dynamo.agregarCancion(c1);
        dynamo.agregarCancion(c2);
        soda.agregarAlbum(dynamo);

        Artista gilda = new Artista("Gilda");
        Album mix = new Album("Corazon Valiente", 1996);
        Cancion c3 = new Cancion("No me arrepiento de este amor", 252, Genero.CUMBIA, gilda);
        mix.agregarCancion(c3);
        gilda.agregarAlbum(mix);

        Podcast p1 = new Podcast("Historias de Arequipa", 1800, "Ana Torres", 1);

        biblioteca.agregarArtista(soda);
        biblioteca.agregarArtista(gilda);
        biblioteca.agregarContenido(c1);
        biblioteca.agregarContenido(c2);
        biblioteca.agregarContenido(c3);
        biblioteca.agregarContenido(p1);

    }
}
</file>

<file path="Estilo.java">
import javax.swing.*;
import java.awt.*;

public class Estilo {
    public static final Color FONDO = new Color(18, 18, 18);
    public static final Color PANEL = new Color(30, 30, 30);
    public static final Color TARJETA = new Color(40, 40, 40);
    public static final Color TEXTO = new Color(240, 240, 240);
    public static final Color TEXTO_SUAVE = new Color(170, 170, 170);
    public static final Color ACENTO = new Color(29, 185, 84);
    public static final Color PELIGRO = new Color(200, 60, 60);

    public static final Font NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font NEGRITA = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font TITULO = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font SUBTITULO = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font NUMERO = new Font("Segoe UI", Font.BOLD, 34);

    public static JPanel panel(LayoutManager diseno) {
        return panel(diseno, FONDO);
    }

    public static JPanel panel(LayoutManager diseno, Color fondo) {
        JPanel p = new JPanel(diseno);
        p.setBackground(fondo);
        return p;
    }

    // Envuelve un panel con un margen de espacio vacio (sin usar setBorder)
    public static JPanel margen(JPanel contenido, int horizontal, int vertical) {
        JPanel p = panel(new BorderLayout());
        p.add(espacio(horizontal, 1), BorderLayout.WEST);
        p.add(espacio(horizontal, 1), BorderLayout.EAST);
        p.add(espacio(1, vertical), BorderLayout.NORTH);
        p.add(espacio(1, vertical), BorderLayout.SOUTH);
        p.add(contenido, BorderLayout.CENTER);
        return p;
    }

    private static JPanel espacio(int ancho, int alto) {
        JPanel p = new JPanel();
        p.setBackground(FONDO);
        p.setPreferredSize(new Dimension(ancho, alto));
        return p;
    }

    public static JButton boton(String texto) {
        return crearBoton(texto, ACENTO, Color.BLACK);
    }

    public static JButton botonGris(String texto) {
        return crearBoton(texto, TARJETA, TEXTO);
    }

    public static JButton botonPeligro(String texto) {
        return crearBoton(texto, PELIGRO, Color.WHITE);
    }

    private static JButton crearBoton(String texto, Color fondo, Color letra) {
        JButton b = new JButton(texto);
        b.setBackground(fondo);
        b.setForeground(letra);
        b.setFont(NEGRITA);
        return b;
    }

    public static JLabel etiqueta(String texto, Color color, Font fuente) {
        JLabel l = new JLabel(texto);
        l.setForeground(color);
        l.setFont(fuente);
        return l;
    }

    public static JLabel etiqueta(String texto) {
        return etiqueta(texto, TEXTO, NORMAL);
    }

    public static JTextField campo(int columnas) {
        JTextField campo = new JTextField(columnas);
        campo.setBackground(TARJETA);
        campo.setForeground(TEXTO);
        campo.setCaretColor(TEXTO);
        campo.setFont(NORMAL);
        return campo;
    }

    // Area de texto no editable con ajuste de linea
    public static JTextArea area() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBackground(TARJETA);
        area.setForeground(TEXTO);
        area.setFont(NORMAL);
        return area;
    }

    // Titulo y detalle de la seccion
    public static JPanel encabezado(String titulo, String detalle) {
        JPanel panel = panel(new GridLayout(2, 1, 0, 4));
        panel.add(etiqueta(titulo, TEXTO, TITULO));
        panel.add(etiqueta(detalle, TEXTO_SUAVE, SUBTITULO));
        return margen(panel, 20, 12);
    }
}
</file>

<file path="Favoritable.java">
public interface Favoritable {
    void marcarFavorito();
    boolean esFavorito();
}
</file>

<file path="Genero.java">
public interface Genero {
    String ROCK = "ROCK";
    String POP = "POP";
    String SALSA = "SALSA";
    String CUMBIA = "CUMBIA";
    String JAZZ = "JAZZ";
    String CLASICA = "CLASICA";
    String OTRO = "OTRO";
    String[] GENEROS = {ROCK, POP, SALSA, CUMBIA, JAZZ, CLASICA, OTRO};
}
</file>

<file path="Playlist.java">
import java.util.ArrayList;

public class Playlist {
    private String nombre;
    private ArrayList<Contenido> contenidos;

    public Playlist(String nombre) {
        this.nombre = nombre;
        contenidos = new ArrayList<Contenido>();
    }

    public boolean agregar(Contenido contenido) {
        if (contenidos.contains(contenido)) {
            return false;
        }
        contenidos.add(contenido);
        return true;
    }

    public boolean quitar(Contenido contenido) {
        return contenidos.remove(contenido);
    }

    public String getNombre() {
        return nombre;
    }

    public ArrayList<Contenido> getContenidos() {
        return contenidos;
    }

    public int getDuracionTotal() {
        int total = 0;
        int i = 0;
        while (i < contenidos.size()) {
            total = total + contenidos.get(i).getDuracionSegundos();
            i = i + 1;
        }
        return total;
    }

    public String toString() {
        return nombre + " (" + contenidos.size() + ")";
    }
}
</file>

<file path="Podcast.java">
public class Podcast extends Contenido {
    private String anfitrion;
    private int episodio;

    public Podcast(String titulo, int duracionSegundos, String anfitrion, int episodio) {
        super(titulo, duracionSegundos);
        this.anfitrion = anfitrion;
        this.episodio = episodio;
    }

    public String getAnfitrion() {
        return anfitrion;
    }

    public int getEpisodio() {
        return episodio;
    }

    public String getTipo() {
        return "Podcast";
    }

    public String getDetalle() {
        return anfitrion + " (episodio " + episodio + ")";
    }
}
</file>

<file path="Principal.java">
public class Principal {
    public static void main(String[] args) {
        Biblioteca biblioteca = new Biblioteca();
        DatosDemo.cargar(biblioteca);
        new VentanaAcceso(biblioteca);
    }
}
</file>

<file path="Reproducible.java">
public interface Reproducible {
    void reproducir();
}
</file>

<file path="Usuario.java">
import java.util.ArrayList;

public class Usuario {
    private String nombre;
    private String contrasena;
    private ArrayList<Playlist> playlists;
    private ArrayList<Contenido> favoritos;

    public Usuario(String nombre) {
        this(nombre, "");
    }

    public Usuario(String nombre, String contrasena) {
        this.nombre = nombre;
        this.contrasena = contrasena;
        playlists = new ArrayList<Playlist>();
        favoritos = new ArrayList<Contenido>();
    }

    public Playlist crearPlaylist(String nombrePlaylist) {
        Playlist playlist = new Playlist(nombrePlaylist);
        playlists.add(playlist);
        return playlist;
    }

    public void reproducir(Contenido contenido) {
        contenido.reproducir();
    }

    public void marcarFavorito(Contenido contenido) {
        if (favoritos.contains(contenido)) {
            favoritos.remove(contenido);
        } else {
            favoritos.add(contenido);
        }
    }

    public boolean esFavorito(Contenido contenido) {
        return favoritos.contains(contenido);
    }

    public String getNombre() {
        return nombre;
    }

    public String getContrasena() {
        return contrasena;
    }

    public ArrayList<Playlist> getPlaylists() {
        return playlists;
    }

    public ArrayList<Contenido> getFavoritos() {
        return favoritos;
    }

    public String toString() {
        return nombre;
    }
}
</file>

<file path="Validar.java">
public class Validar {
    public static boolean esEntero(String texto, int maxDigitos) {
        if (texto.length() == 0 || texto.length() > maxDigitos) {
            return false;
        }
        int i = 0;
        while (i < texto.length()) {
            if (!Character.isDigit(texto.charAt(i))) {
                return false;
            }
            i = i + 1;
        }
        return true;
    }
}
</file>

<file path="VentanaAcceso.java">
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
        getContentPane().removeAll();
        getContentPane().add(vista, BorderLayout.CENTER);
        revalidate();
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
        setSize(1050, 680);
        setResizable(true);
        setContentPane(new VentanaPrincipal(biblioteca, this));
        revalidate();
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
</file>

<file path="VentanaArtistas.java">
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
</file>

<file path="VentanaCanciones.java">
import java.util.*;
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
    private JTextField campoAnfitrion;
    private JTextField campoEpisodio;
    private JButton botonGuardar;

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
        JPanel formulario = Estilo.panel(new GridLayout(4, 4, 8, 8));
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
            biblioteca.agregarContenido(new Cancion(nombre, segundos,
                    (String) comboGenero.getSelectedItem(), (Artista) comboArtista.getSelectedItem()));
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
            biblioteca.agregarContenido(new Podcast(nombre, segundos,
                    campoAnfitrion.getText().trim(), Integer.parseInt(textoEpisodio)));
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
        int respuesta = JOptionPane.showConfirmDialog(this, "¿Eliminar \"" + c.getTitulo() + "\"?", "Eliminar", JOptionPane.YES_NO_OPTION);
        if (respuesta == JOptionPane.YES_OPTION) {
            biblioteca.eliminarContenido(c);
            campoBusqueda.setText("");
            detalle.setText("");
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
</file>

<file path="VentanaEstadisticas.java">
import javax.swing.*;
import java.awt.*;

public class VentanaEstadisticas extends JPanel {
    private Biblioteca biblioteca;

    public VentanaEstadisticas(Biblioteca biblioteca) {
        this.biblioteca = biblioteca;
        setLayout(new BorderLayout());
        setBackground(Estilo.FONDO);
        createContents();
    }

    // Una tarjeta con un numero grande y una descripcion
    private JPanel tarjeta(String numero, String descripcion) {
        JPanel panel = Estilo.panel(new GridLayout(2, 1), Estilo.TARJETA);
        JLabel n = Estilo.etiqueta(numero, Estilo.ACENTO, Estilo.NUMERO);
        n.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel d = Estilo.etiqueta(descripcion, Estilo.TEXTO_SUAVE, Estilo.SUBTITULO);
        d.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(n);
        panel.add(d);
        return Estilo.margen(panel, 10, 14);
    }

    private void createContents() {
        add(Estilo.encabezado("Estadísticas", "Resumen de la biblioteca de " + biblioteca.getUsuarioActual()), BorderLayout.NORTH);

        JPanel centro = Estilo.panel(new GridLayout(2, 2, 14, 14));
        centro.add(tarjeta("" + biblioteca.contarCanciones(), "Canciones"));
        centro.add(tarjeta("" + biblioteca.contarPodcasts(), "Podcasts"));
        centro.add(tarjeta("" + biblioteca.contarReproduccionesTotales(), "Reproducciones totales"));
        centro.add(tarjeta("" + biblioteca.getUsuarioActual().getFavoritos().size(), "Tus favoritos"));
        add(Estilo.margen(centro, 20, 8), BorderLayout.CENTER);

        Contenido masReproducido = biblioteca.obtenerMasReproducido();
        String texto = "Aún no hay reproducciones";
        if (masReproducido != null) {
            texto = masReproducido.getTitulo() + " (" + masReproducido.getReproducciones() + " reproducciones)";
        }
        JPanel sur = Estilo.panel(new FlowLayout(FlowLayout.LEFT, 20, 12));
        sur.add(Estilo.etiqueta("Más reproducido:", Estilo.TEXTO_SUAVE, Estilo.NORMAL));
        sur.add(Estilo.etiqueta(texto, Estilo.TEXTO, Estilo.NEGRITA));
        add(sur, BorderLayout.SOUTH);
    }
}
</file>

<file path="VentanaPlaylists.java">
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
</file>

<file path="VentanaPrincipal.java">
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
        contenido.revalidate();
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
        interior.add(Estilo.etiqueta("Toda tu música.\nEn un solo lugar.", Color.WHITE, new Font("Segoe UI", Font.BOLD, 30)), BorderLayout.CENTER);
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
</file>

</files>
