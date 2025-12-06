package Servidor;
import java.util.*;
import java.io.*;
import java.net.*;
public class Vendedor {
     private Socket socket;
    private BufferedReader entrada;
    private PrintWriter salida;

    public boolean conectar(String host, int puerto) {
        try {
            socket = new Socket(host, puerto);
            entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            salida = new PrintWriter(socket.getOutputStream(), true);

            System.out.println("[Vendedor] Conectado al servidor.");
            System.out.println("[Vendedor] Servidor: " + entrada.readLine());
            return true;

        } catch (IOException e) {
            System.err.println("[ClienteGUI] Error: " + e.getMessage());
            return false;
        }
    }
    public void enviar(String msg) throws IOException {
        if (salida != null)
            salida.println(msg);
    }

    public void cerrar() {
        try {
            if (socket != null)
                socket.close();
        } catch (IOException ignored) {}
    }
    public void enviarArchivo(java.io.File archivo) throws java.io.IOException {
    if (salida == null) return;

    // 1. Leer todo el archivo de texto primero para contar los CARACTERES reales
    // Arcordeon: (Esto evita el problema de que se trabe por las ñ o acentos)
    StringBuilder contenido = new StringBuilder();
    try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(archivo))) {
        String linea;
        while ((linea = br.readLine()) != null) {
            contenido.append(linea).append("\n"); // Agregamos el salto de línea que readLine quita
        }
    }
    String textoAEnviar = contenido.toString();
    // 2. Avisar al servidor 
    salida.println("ENVIAR_ARCHIVO");
    salida.println(archivo.getName());
    
    // 3. Enviar el tamaño
    salida.println(textoAEnviar.length());
    salida.flush(); 

    // 4. Enviar el contenido como TEXTO
    salida.write(textoAEnviar); 
    salida.flush(); // Empujar los datos por el cable
    
    System.out.println("Archivo enviado: " + archivo.getName() + " (" + textoAEnviar.length() + " chars)");
    }
}

