import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.UIManager.LookAndFeelInfo;

// Colores, fuentes y componentes comunes para que todas las ventanas se vean igual (tema oscuro)
public class Estilo {
    public static final Color FONDO = new Color(18, 18, 18);
    public static final Color PANEL = new Color(30, 30, 30);
    public static final Color TARJETA = new Color(40, 40, 40);
    public static final Color TARJETA_SOBRE = new Color(55, 55, 55);
    public static final Color LINEA = new Color(60, 60, 60);
    public static final Color TEXTO = new Color(240, 240, 240);
    public static final Color TEXTO_SUAVE = new Color(170, 170, 170);
    public static final Color ACENTO = new Color(29, 185, 84);
    public static final Color ACENTO_SOBRE = new Color(30, 215, 96);
    public static final Color PELIGRO = new Color(200, 60, 60);
    public static final Color PELIGRO_SOBRE = new Color(225, 80, 80);

    public static final Font NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font NEGRITA = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font TITULO = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font SUBTITULO = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font NUMERO = new Font("Segoe UI", Font.BOLD, 34);

    // Se llama una sola vez al iniciar el programa
    public static void instalar() {
        try {
            int i = 0;
            LookAndFeelInfo[] aspectos = UIManager.getInstalledLookAndFeels();
            while (i < aspectos.length) {
                if (aspectos[i].getName().equals("Nimbus")) {
                    UIManager.setLookAndFeel(aspectos[i].getClassName());
                }
                i = i + 1;
            }
        } catch (Exception e) {
            // si falla se usa el aspecto por defecto
        }
        UIManager.put("control", PANEL);
        UIManager.put("info", TARJETA);
        UIManager.put("nimbusBase", new Color(24, 24, 24));
        UIManager.put("nimbusBlueGrey", TARJETA);
        UIManager.put("nimbusLightBackground", TARJETA);
        UIManager.put("nimbusSelectionBackground", ACENTO);
        UIManager.put("nimbusFocus", ACENTO);
        UIManager.put("nimbusOrange", ACENTO);
        UIManager.put("text", TEXTO);
        UIManager.put("textForeground", TEXTO);
        UIManager.put("nimbusDisabledText", TEXTO_SUAVE);
        UIManager.put("Panel.background", PANEL);
        UIManager.put("OptionPane.background", PANEL);
        UIManager.put("OptionPane.messageForeground", TEXTO);
        UIManager.put("OptionPane.messageFont", NORMAL);
        UIManager.put("OptionPane.buttonFont", NORMAL);
        UIManager.put("Label.foreground", TEXTO);
        UIManager.put("Label.font", NORMAL);
        UIManager.put("TextField.font", NORMAL);
        UIManager.put("ComboBox.font", NORMAL);
        UIManager.put("Button.font", NORMAL);
        UIManager.put("List.font", NORMAL);
        UIManager.put("Tree.font", NORMAL);
        UIManager.put("Table.font", NORMAL);
        UIManager.put("ScrollPane.background", PANEL);
        UIManager.put("List.background", TARJETA);
        UIManager.put("List.foreground", TEXTO);
        UIManager.put("List.selectionBackground", ACENTO);
        UIManager.put("List.selectionForeground", Color.BLACK);
        UIManager.put("Tree.background", TARJETA);
        UIManager.put("Tree.textBackground", TARJETA);
        UIManager.put("Tree.textForeground", TEXTO);
        UIManager.put("Tree.selectionBackground", ACENTO);
        UIManager.put("Tree.selectionForeground", Color.BLACK);
        UIManager.put("Tree.selectionBorderColor", ACENTO);
    }

    public static void ventana(JFrame ventana) {
        ventana.getContentPane().setBackground(FONDO);
        ventana.setLocationRelativeTo(null);
    }

    // Franja superior con el titulo de la ventana
    public static JPanel encabezado(String titulo, String detalle) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(FONDO);
        panel.setBorder(new EmptyBorder(16, 20, 8, 20));
        JLabel t = new JLabel(titulo);
        t.setFont(TITULO);
        t.setForeground(TEXTO);
        JLabel d = new JLabel(detalle);
        d.setFont(SUBTITULO);
        d.setForeground(TEXTO_SUAVE);
        panel.add(t, BorderLayout.NORTH);
        panel.add(d, BorderLayout.SOUTH);
        return panel;
    }

    // Panel con margen para los botones de abajo
    public static JPanel barraBotones() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        panel.setBackground(FONDO);
        panel.setBorder(new EmptyBorder(6, 10, 10, 10));
        return panel;
    }

    public static JButton boton(String texto) {
        return new Boton(texto, ACENTO, ACENTO_SOBRE, Color.BLACK);
    }

    public static JButton botonGris(String texto) {
        return new Boton(texto, TARJETA, TARJETA_SOBRE, TEXTO);
    }

    public static JButton botonPeligro(String texto) {
        return new Boton(texto, PELIGRO, PELIGRO_SOBRE, Color.WHITE);
    }

    // Tarjeta grande de la pantalla principal (titulo + descripcion)
    public static JButton tarjeta(String titulo, String descripcion) {
        String html = "<html><div style='text-align:center'><span style='font-size:17px'><b>" + titulo
                + "</b></span><br><span style='font-size:11px;color:#AAAAAA'>" + descripcion + "</span></div></html>";
        Boton b = new Boton(html, TARJETA, TARJETA_SOBRE, TEXTO);
        b.setRadio(18);
        return b;
    }

    public static JTextField campo(int columnas) {
        JTextField campo = new JTextField(columnas);
        campo.setBackground(TARJETA);
        campo.setForeground(TEXTO);
        campo.setCaretColor(TEXTO);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINEA), new EmptyBorder(5, 8, 5, 8)));
        return campo;
    }


    public static void prepararCampo(JPasswordField campo) {
        campo.setBackground(TARJETA);
        campo.setForeground(TEXTO);
        campo.setCaretColor(TEXTO);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINEA), new EmptyBorder(7, 9, 7, 9)));
        campo.setFont(NORMAL);
    }

    // Tabla con fondo oscuro, filas altas y cabecera propia
    public static void tabla(JTable tabla) {
        tabla.setBackground(TARJETA);
        tabla.setForeground(TEXTO);
        tabla.setGridColor(TARJETA);
        tabla.setSelectionBackground(ACENTO);
        tabla.setSelectionForeground(Color.BLACK);
        tabla.setRowHeight(30);
        tabla.setShowVerticalLines(false);
        tabla.setIntercellSpacing(new Dimension(0, 1));
        tabla.setFillsViewportHeight(true);
        tabla.setFocusable(true);
        JTableHeader cabecera = tabla.getTableHeader();
        cabecera.setReorderingAllowed(false);
        cabecera.setDefaultRenderer(new CabeceraTabla());
        cabecera.setPreferredSize(new Dimension(100, 32));
    }

    public static JScrollPane scroll(Component contenido) {
        JScrollPane scroll = new JScrollPane(contenido);
        scroll.setBorder(BorderFactory.createLineBorder(LINEA));
        scroll.getViewport().setBackground(TARJETA);
        return scroll;
    }

    // Etiqueta con margen, para los textos sueltos
    public static JLabel etiqueta(String texto, Color color, Font fuente) {
        JLabel l = new JLabel(texto);
        l.setForeground(color);
        l.setFont(fuente);
        return l;
    }

    // Texto centrado para celdas numericas
    public static DefaultTableCellRenderer centrado() {
        DefaultTableCellRenderer r = new DefaultTableCellRenderer();
        r.setHorizontalAlignment(SwingConstants.CENTER);
        return r;
    }

    private static class CabeceraTabla extends DefaultTableCellRenderer {
        public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel, boolean foco, int fila, int col) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, valor, false, false, fila, col);
            l.setBackground(PANEL);
            l.setForeground(TEXTO_SUAVE);
            l.setFont(NEGRITA);
            l.setBorder(new EmptyBorder(0, 10, 0, 10));
            l.setHorizontalAlignment(SwingConstants.LEFT);
            javax.swing.table.TableCellRenderer celda = t.getColumnModel().getColumn(col).getCellRenderer();
            if (celda instanceof DefaultTableCellRenderer) {
                l.setHorizontalAlignment(((DefaultTableCellRenderer) celda).getHorizontalAlignment());
            }
            l.setOpaque(true);
            return l;
        }
    }

    // Boton redondeado que cambia de color al pasar el mouse
    private static class Boton extends JButton {
        private Color normal;
        private Color sobre;
        private boolean encima;
        private int radio = 10;

        Boton(String texto, Color normal, Color sobre, Color letra) {
            super(texto);
            this.normal = normal;
            this.sobre = sobre;
            setForeground(letra);
            setFont(NEGRITA);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(8, 18, 8, 18));
            setPreferredSize(new Dimension(Math.max(135, getPreferredSize().width + 24), 40));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    encima = true;
                    repaint();
                }

                public void mouseExited(MouseEvent e) {
                    encima = false;
                    repaint();
                }
            });
        }

        void setRadio(int radio) {
            this.radio = radio;
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (encima) {
                g2.setColor(sobre);
            } else {
                g2.setColor(normal);
            }
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radio, radio);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
