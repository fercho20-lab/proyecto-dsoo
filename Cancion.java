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