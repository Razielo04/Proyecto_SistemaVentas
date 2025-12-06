package Control;
import java.io.*;
import java.time.*;
import java.util.*;
import java.text.*;

public class GestorReporte {
    /**
     * Genera un archivo de texto con el contenido suministrado en 'reporteGeneral'.
     * Devuelve el nombre del archivo creado o null si hubo un error.
     */
    public String generarReporte(List<String> reporteGeneral) {
        if (reporteGeneral == null || reporteGeneral.isEmpty()) {
            System.out.println("No hay contenido para generar el reporte.");
            return null;
        }

        Date fechaActual = new Date();
        SimpleDateFormat formatoFecha = new SimpleDateFormat("dd-MM-yyyy_HH-mm-ss");
        String fechaTexto = formatoFecha.format(fechaActual);

        // Carpeta para reportes (si no existe, crear)
        File carpeta = new File("Reportes");
        if (!carpeta.exists()) {
            carpeta.mkdir();
        }

        // Nombre del archivo (puedes usar .txt o .csv; aquí usamos .txt)
        String nombreArchivoReporte = "Reportegeneral_" + fechaTexto + ".txt";
        File archivoSalida = new File(carpeta, nombreArchivoReporte);

        try (BufferedWriter buffer = new BufferedWriter(new FileWriter(archivoSalida))) {

            // Cabecera
            buffer.write("==== REPORTE GENERAL DEL SISTEMA ====");
            buffer.newLine();
            buffer.write("Generado: " + fechaTexto);
            buffer.newLine();
            buffer.write("------------------------------------");
            buffer.newLine();

            // Contenido: cada línea de la lista es escrita tal cual
            for (String linea : reporteGeneral) {
                buffer.write(linea);
                buffer.newLine();
            }

            buffer.write("------------------------------------");
            buffer.newLine();
            buffer.write("FIN DEL REPORTE");
            buffer.newLine();

            System.out.println("Reporte creado: " + archivoSalida.getAbsolutePath());
            return archivoSalida.getName();

        } catch (IOException e) {
            System.out.println("Error al crear el reporte: " + e.getMessage());
            return null;
        }
    }
}
