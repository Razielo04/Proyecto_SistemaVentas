
package Servidor;
import java.io.*;
import java.util.*;

public class Autentica {
    private ArrayList<Usuario> usuarios = new ArrayList<>();
    private final String archivoUsuarios = "usuarios.txt";
    private final int CLAVE = 5; // Clave para cifrar y descifrar
    //Constructor
    public Autentica() {
        cargarUsuarios();
    }
    //Metodo que carga los archivos creados por defecto en el archivo
    private void cargarUsuarios() {
        try {
            File archivo = new File(archivoUsuarios);

            if (!archivo.exists()) {
                crearUsuariosPorDefecto();
            }

            BufferedReader br = new BufferedReader(new FileReader(archivo));
            String linea;

            while ((linea = br.readLine()) != null) {
                // Descifrar
                String descifrado = CifradoCesar.descifrar(linea, CLAVE);
                // username,password
                String[] datos = descifrado.split(",");
                usuarios.add(new Usuario(datos[0], datos[1]));
            }
            br.close();
        } catch (Exception e) {
            System.out.println("Error cargando usuarios: " + e.getMessage());
        }
    }
    //Creacion de usarios fijos
    private void crearUsuariosPorDefecto() {
        try {
            PrintWriter pw = new PrintWriter(new FileWriter(archivoUsuarios));

            String u1 = "razzo,2910";
            String u2 = "acum,1219";
            String u3 = "golosa,1220";
            String u4 = "mapa,2004";
            String u5 = "gerentivi,3256";

            pw.println(CifradoCesar.cifrar(u1, CLAVE));
            pw.println(CifradoCesar.cifrar(u2, CLAVE));
            pw.println(CifradoCesar.cifrar(u3, CLAVE));
            pw.println(CifradoCesar.cifrar(u4, CLAVE));
            pw.println(CifradoCesar.cifrar(u5, CLAVE));

            pw.close();

        } catch (Exception e) {
            System.out.println("No se pudo crear usuarios por defecto.");
        }
    }
    //Metodo que veifica 
    public boolean autenticar(String user, String pass) {
        for (Usuario u : usuarios) {
            if (u.getName().equals(user) &&
                u.getPassword().equals(pass)) {
                return true;
            }
        }
        return false;
    }
}
