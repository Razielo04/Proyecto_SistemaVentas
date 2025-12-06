package Servidor;

public class CifradoCesar {
    public static String cifrar(String texto, int clave) {
        StringBuilder sb = new StringBuilder();

        for (char c : texto.toCharArray()) {
            sb.append((char)(c + clave));
        }
        return sb.toString();
    }

    public static String descifrar(String texto, int clave) {
        StringBuilder sb = new StringBuilder();

        for (char c : texto.toCharArray()) {
            sb.append((char)(c - clave));
        }
        return sb.toString();
    }
}
