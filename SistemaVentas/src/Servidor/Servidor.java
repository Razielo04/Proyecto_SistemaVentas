package Servidor;
import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class Servidor {
    private final int puerto;
    private final ExecutorService pool;
    //NOTA IMPORTANTE ¿QUE ES EXCUTORSERVICE
    /* 3. ExecutorService:
Es una interfaz en Java que proporciona un marco para ejecutar tareas asincrónicas (en paralelo).
Un ExecutorService se encarga de manejar un conjunto de hilos para que las tareas se puedan ejecutar
de manera concurrente. Es una manera fácil y eficiente de manejar tareas en segundo plano sin tener
que crear y manejar hilos manualmente. En pocas palabras, ExecutorService te permite ejecutar tareas en
segundo plano sin bloquear el hilo principal de la aplicación.*/

    public Servidor(int puerto, int maxHilos) {
        this.puerto = puerto;
        this.pool = Executors.newFixedThreadPool(maxHilos);
    }

    public void iniciar() throws IOException {
        ServerSocket servidor = new ServerSocket(1500);
        System.out.println("[Servidor] Escuchando en el puerto " +puerto);

        File carpeta = new File("Reportes");
        carpeta.mkdir();

        try {
            while (true) {
                Socket cliente = servidor.accept();
                System.out.println("[Servidor] Cliente conectado: " + cliente.getRemoteSocketAddress());
                pool.execute(new ManejadorCliente(cliente));
            }
        } finally {
            pool.shutdown();
            servidor.close();
        }
    }

    private static class ManejadorCliente implements Runnable {

        private final Socket socket;

        ManejadorCliente(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {

            try {
                BufferedReader entrada = new BufferedReader(
                        new InputStreamReader(socket.getInputStream())
                );

                PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);

                salida.println("SERVIDOR: Conexión establecida. Esperando instrucciones...");

                String comando;

                while ((comando = entrada.readLine()) != null) {

                    if (comando.equals("ENVIAR_ARCHIVO")) {
                        recibirArchivo(entrada, salida);
                    } else {
                        System.out.println("[Servidor] Texto recibido: " + comando);
                        salida.println("RECIBIDO: " + comando);
                    }
                }

            } catch (IOException e) {
                System.err.println("[Servidor] Error: " + e.getMessage());
            } finally {
                try { socket.close(); } catch (IOException ignored) {}
                System.out.println("[Servidor] Cliente desconectado.");
            }
        }

        private void recibirArchivo(BufferedReader entrada, PrintWriter salida)
                throws IOException {

            String nombre = entrada.readLine();
            int tamaño = Integer.parseInt(entrada.readLine());

            System.out.println("[Servidor] Recibiendo archivo: " + nombre + " (" + tamaño + " bytes)");

            char[] buffer = new char[tamaño];
            entrada.read(buffer, 0, tamaño);

            File archivo = new File("Reportes/" + nombre);
            FileWriter fw = new FileWriter(archivo);
            fw.write(buffer);
            fw.close();

            salida.println("ARCHIVO_RECIBIDO");
            System.out.println("[Servidor] Archivo guardado correctamente.");
        }
    }

    public static void main(String[] args) {

        int puerto;

        if (args.length > 0)
            puerto = Integer.parseInt(args[0]);
        else
            puerto = 1500;

        try {
            Servidor srv = new Servidor(puerto, 10);
            srv.iniciar();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}