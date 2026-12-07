import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class VentanaEstadisticas extends JPanel {
    private static final int WIDTH = 560;
    private static final int HEIGHT = 420;
    private Biblioteca biblioteca;

    public VentanaEstadisticas(Biblioteca biblioteca) {
        this.biblioteca = biblioteca;
        setLayout(new BorderLayout());
        createContents();
    }

    // Una tarjeta con un numero grande y una descripcion
    private JPanel tarjeta(String numero, String descripcion) {
        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.setBackground(Estilo.TARJETA);
        panel.setBorder(new EmptyBorder(14, 10, 14, 10));
        JLabel n = Estilo.etiqueta(numero, Estilo.ACENTO, Estilo.NUMERO);
        n.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel d = Estilo.etiqueta(descripcion, Estilo.TEXTO_SUAVE, Estilo.SUBTITULO);
        d.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(n);
        panel.add(d);
        return panel;
    }

    private void createContents() {
        add(Estilo.encabezado("Estadísticas", "Resumen de la biblioteca de " + biblioteca.getUsuarioActual()), BorderLayout.NORTH);

        JPanel centro = new JPanel(new GridLayout(2, 2, 14, 14));
        centro.setBackground(Estilo.FONDO);
        centro.setBorder(new EmptyBorder(8, 20, 8, 20));
        centro.add(tarjeta("" + biblioteca.contarCanciones(), "Canciones"));
        centro.add(tarjeta("" + biblioteca.contarPodcasts(), "Podcasts"));
        centro.add(tarjeta("" + biblioteca.contarReproduccionesTotales(), "Reproducciones totales"));
        centro.add(tarjeta("" + biblioteca.getUsuarioActual().getFavoritos().size(), "Tus favoritos"));
        add(centro, BorderLayout.CENTER);

        Contenido masReproducido = biblioteca.obtenerMasReproducido();
        String texto = "Aun no hay reproducciones";
        if (masReproducido != null) {
            texto = masReproducido.getTitulo() + " (" + masReproducido.getReproducciones() + " reproducciones)";
        }
        JPanel sur = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 12));
        sur.setBackground(Estilo.FONDO);
        sur.add(Estilo.etiqueta("Mas reproducido:", Estilo.TEXTO_SUAVE, Estilo.NORMAL));
        sur.add(Estilo.etiqueta(texto, Estilo.TEXTO, Estilo.NEGRITA));
        add(sur, BorderLayout.SOUTH);
    }
}
