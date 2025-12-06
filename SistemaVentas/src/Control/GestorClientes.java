package Control;
import Modelo.*;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public class GestorClientes {
    private String nombreArchivo= "Clientes.txt";
    public void registrarClientes(Cliente cliente){
        try{
            FileWriter fw = new FileWriter(nombreArchivo, true);
            BufferedWriter bf = new BufferedWriter(fw);
            bf.write(cliente.formatoArchivo());
            bf.newLine();
            bf.close();
            fw.close();
        }catch(IOException e){
            System.out.println("Error al guardar el cliente :c");
        }
    }
    public void limpiarArchivo() {
    try {
        FileWriter fw = new FileWriter(nombreArchivo, false); // false = BORRA TODO
        fw.close();
        System.out.println("Archivo de clientes limpiado correctamente.");
    } catch (IOException e) {
        System.out.println("Error al limpiar archivo de clientes");
    }
}   
}
