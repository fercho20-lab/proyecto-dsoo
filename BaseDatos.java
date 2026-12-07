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

    // ---------- Leer todo hacia la Biblioteca ----------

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
                Cancion cancion = new Cancion(rs.getString("titulo"), rs.getInt("duracion"),
                        Genero.valueOf(rs.getString("genero")), a);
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
            ps.setString(5, cancion.getGenero().toString());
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
        PreparedStatement consulta = conexion.prepareStatement("SELECT COALESCE(MAX(posicion), 0) + 1 FROM playlist_contenido "
                + "WHERE usuario = ? AND playlist = ?");
        consulta.setString(1, u.getNombre());
        consulta.setString(2, p.getNombre());
        ResultSet rs = consulta.executeQuery();
        rs.next();
        int posicion = rs.getInt(1);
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
