package Control;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import Modelo.Producto;
public class GestorVentas {
private int contadorID = 1;  // ID exclusivo de ventas

    //   Guardado en ventas.txt
    public void guardarVenta(Producto p, String nombreCliente) {
         try (java.io.BufferedWriter bw = new java.io.BufferedWriter(new java.io.FileWriter("ventas.txt", true))) {
        
        // Escribimos id, nombre, stock, precio, predio, cliente
        bw.write(generarIdVenta() + "," +
                 p.getId() + "," +
                 p.getNombre() + "," +
                 p.getStock() + "," +
                 p.getPrecio() + "," +
                 (p.getPrecio() * p.getStock()) + "," + 
                 nombreCliente); //Guardar Cliente
        
        bw.newLine();
    } catch (Exception e) {
        System.out.println("Error guardando venta: " + e.getMessage());
    }
    }

    private String generarIdVenta() {
        return "V" + (contadorID++);
    }

    //   LEE TODO EL ARCHIVO ventas.txt
    public List<String[]> cargarArchivo() {
        List<String[]> lista = new ArrayList<>();

        File archivo = new File("ventas.txt");
        if (!archivo.exists()) return lista;

        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;

            while ((linea = br.readLine()) != null) {
                lista.add(linea.split(","));  
            }

        } catch (Exception e) {
            System.out.println("Error al leer: " + e.getMessage());
        }

        return lista;
    }
    //Metodo limpiar archivo
    public void reiniciarHistorialVentas() {
    try {
        // false indica que NO queremos agregar (append), sino SOBREESCRIBIR con nada
        java.io.FileWriter fw = new java.io.FileWriter("ventas.txt", false);
        fw.close(); // Al abrir y cerrar sin escribir nada, el archivo queda vacío (0 bytes)
        System.out.println("Historial de ventas reiniciado.");
    } catch (java.io.IOException e) {
        System.out.println("Error limpiando ventas: " + e.getMessage());
    }
}
}
