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
