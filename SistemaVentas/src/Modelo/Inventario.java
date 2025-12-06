package Modelo;
//Uso de array list
import java.util.ArrayList;

public class Inventario {
    //Uso del arrayList de Producto
    private ArrayList<Producto> lista;
    //Constructor
    public Inventario() {
        //Creación del arrayList para la lista
        lista = new ArrayList<>();
    }
    //Metodo agregarProducto
    public void agregarProducto(Producto p) {
        //Se agrega a la arrayList de lista el producto(p)
        lista.add(p);
    }
    //Clase Producto metodo buscar producto
    public Producto buscarPorId(String id) {
        for (Producto p : lista) { //For each de productos en la lista
            if (p.getId().equalsIgnoreCase(id)) {
                return p;
            }
        }
        return null;
    }
    //Lista de productos
    public ArrayList<Producto> getLista() {
        return lista;
    }
}
