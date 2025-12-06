package Control;
import Modelo.*;
import java.util.ArrayList;

public class GestorPedidos {

    private ArrayList<Pedidos> listaPedidos;

    public GestorPedidos() {
        listaPedidos = new ArrayList<>();
    }
    
    public void agregarPedido(Pedidos pedido) {
        listaPedidos.add(pedido);
    }

    public ArrayList<Pedidos> getPedidos() {
        return listaPedidos;
    }

    public boolean procesarPedido(Pedidos p, Inventario inventario) {
        return p.procesar(inventario);
    }
}