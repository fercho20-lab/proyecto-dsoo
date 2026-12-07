import java.sql.SQLException;
import javax.swing.JOptionPane;

public class Principal {
    public static void main(String[] args) {
        Biblioteca biblioteca = new Biblioteca();
        BaseDatos baseDatos = conectar();
        if (baseDatos == null) {
            DatosDemo.cargar(biblioteca);
        } else {
            try {
                if (baseDatos.estaVacia()) {
                    DatosDemo.cargar(biblioteca);
                    baseDatos.guardarTodo(biblioteca);
                } else {
                    baseDatos.cargar(biblioteca);
                }
                biblioteca.setBaseDatos(baseDatos);
            } catch (SQLException e) {
                BaseDatos.error(e);
                biblioteca = new Biblioteca();
                DatosDemo.cargar(biblioteca);
            }
        }
        new VentanaAcceso(biblioteca);
    }

    private static BaseDatos conectar() {
        BaseDatos baseDatos = new BaseDatos();
        try {
            baseDatos.conectar();
            return baseDatos;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "No se pudo abrir la base de datos:\n" + e.getMessage() + "\n\nEl programa continuara sin base de datos.", "Base de datos", JOptionPane.WARNING_MESSAGE);
            return null;
        }
    }
}
