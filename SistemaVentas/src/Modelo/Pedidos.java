package Modelo;

public class Pedidos {
    //Variables
    private String idProducto;
    private int cantidad;
    //Constructor
    public Pedidos(String idProducto, int cantidad){
        this.idProducto= idProducto;
        this.cantidad=cantidad;
    }
    // Getters  
    public String getIdProdcucto() { return idProducto; }
    public int getCantidad() { return cantidad; }
    
    public boolean procesar(Inventario inventario){
        Producto p = inventario.buscarPorId(idProducto);
        if(p == null) return false;
        //if(cantidad > p.getStock()) return false; // evita negativos En caso de pregunta
        //Mantener stock
        p.setStock(p.getStock()+cantidad); //Aumento en el stock p.getStock()+
        return true;
    }

} 
   

