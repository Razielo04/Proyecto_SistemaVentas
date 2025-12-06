package Modelo;
//Clase de denifición del productos
public class Producto {
    //Variables
    private String id;
    private String nombre;
    private double precio;
    private int stock;
    private String sucursal;
    //Constructor
    public Producto(String id, String nombre, double precio, int stock, String sucursal) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.stock = stock;
        this.sucursal = sucursal;
    }
    

    // Getters  
    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public double getPrecio() { return precio; }
    public int getStock() { return stock; }
    public String getSucursal() { return sucursal;}

    // Setters
    public void setStock(int stock) { this.stock = stock; }

    @Override
    public String toString() {
        return id + " - " + nombre + " - $" + precio + " - Stock: " + stock +" - Sucursal: " + sucursal;
    }
}
/*Esto es de Gestor
Esto es de Pedidos.java
Hay una clase que se llama Pedidos que es de tipo public y se encarga de....*/
