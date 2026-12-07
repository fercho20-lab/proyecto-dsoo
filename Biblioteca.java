import java.sql.SQLException;
import java.util.ArrayList;

public class Biblioteca {
    private ArrayList<Contenido> contenidos;
    private ArrayList<Artista> artistas;
    private ArrayList<Usuario> usuarios;
    private Usuario usuarioActual;
    private BaseDatos baseDatos;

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
        if (baseDatos != null) {
            try {
                baseDatos.guardarUsuario(usuario);
            } catch (SQLException e) {
                BaseDatos.error(e);
            }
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

    public int contarContenidosDelUsuario(String tipo) {
        int total = 0;
        int i = 0;
        while (i < contenidos.size()) {
            Contenido contenido = contenidos.get(i);
            if (contenido.getCreador().equals(usuarioActual.getNombre()) && contenido.getTipo().equals(tipo)) {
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
