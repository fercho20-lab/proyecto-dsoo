public class Principal {
    public static void main(String[] args) {
        Biblioteca biblioteca = new Biblioteca();
        DatosDemo.cargar(biblioteca);
        new VentanaAcceso(biblioteca);
    }
}