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