public class Validar {
    public static boolean esEntero(String texto, int maxDigitos) {
        if (texto.length() == 0 || texto.length() > maxDigitos) {
            return false;
        }
        int i = 0;
        while (i < texto.length()) {
            if (!Character.isDigit(texto.charAt(i))) {
                return false;
            }
            i = i + 1;
        }
        return true;
    }
}