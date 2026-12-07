import javax.swing.SwingUtilities;

public class Principal {
    public static void main(String[] args) {
        Estilo.instalar();
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                Biblioteca biblioteca = new Biblioteca();
                DatosDemo.cargar(biblioteca);
                new VentanaAcceso(biblioteca);
            }
        });
    }
}
