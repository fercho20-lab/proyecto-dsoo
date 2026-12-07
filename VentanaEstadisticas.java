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

        JPanel centro = Estilo.panel(new GridLayout(3, 2, 14, 14));
        centro.add(tarjeta("" + biblioteca.contarCanciones(), "Canciones"));
        centro.add(tarjeta("" + biblioteca.contarPodcasts(), "Podcasts"));
        centro.add(tarjeta("" + biblioteca.contarReproduccionesTotales(), "Reproducciones totales"));
        centro.add(tarjeta("" + biblioteca.getUsuarioActual().getFavoritos().size(), "Tus favoritos"));
        centro.add(tarjeta("" + biblioteca.contarContenidosDelUsuario("Cancion"), "Canciones subidas por ti"));
        centro.add(tarjeta("" + biblioteca.contarContenidosDelUsuario("Podcast"), "Podcasts subidos por ti"));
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