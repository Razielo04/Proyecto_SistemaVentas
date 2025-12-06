package Modelo;
//Uso arraylist
import java.util.ArrayList;
import java.util.List;
//Clase Ventas
public class Ventas {
    //Variables 
    private ArrayList<Producto> carrito;
    private double total;
    //Constructor
    public Ventas() {
        //Array para el carrito
        carrito = new ArrayList<>();
        total = 0;
    }
    //Metodo agregarProducto en tipo booleano
    public boolean agregarProducto(Producto p, int cantidad) {
        //Si no existe regra un false
        if (p == null) return false;
        //Si la cantidad es mayor que el producto en getSoct
        if (cantidad > p.getStock()) {
            return false; // No hay suficiente stock
        }

        // Reducir stock
        p.setStock(p.getStock() - cantidad);//Modificar para Pedidos.java

        // Añadir al carrito (crea una copia del producto con la cantidad comprada)
        Producto comprado = new Producto(
                p.getId(),
                p.getNombre(),
                p.getPrecio(),
                cantidad,
                p.getSucursal()
        );

        carrito.add(comprado);

        // Sumar al total
        total += p.getPrecio() * cantidad;

        return true;
    }

    public double getTotal() {
        return total;
    }

    public ArrayList<Producto> getCarrito() {
        return carrito;
    }
     public List<String> construirReporte() {
        List<String> listaVentas = new ArrayList<>();

        // Recorremos el carrito y construimos las ventas
        for (Producto producto : carrito) {
            String venta = "Producto: " + producto.getNombre() + 
                           ", Cantidad: " + producto.getStock() + 
                           ", Precio: " + producto.getPrecio() + 
                           ", Total: " + (producto.getPrecio() * producto.getStock());
            listaVentas.add(venta);
        }

        return listaVentas;  // Retorna la lista de ventas
    }

    public void limpiarVenta() {
        carrito.clear();
        total = 0;
    }
}