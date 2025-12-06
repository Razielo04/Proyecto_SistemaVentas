package Modelo;
public class Cliente{
    private String id;
    private String alias;
    private String nombre;
    private String direccion;
    private String telefono;
    //Construcor
    public Cliente(String id,String alias,String nombre,String direccion,String telefono){
        this.id=id;
        this.alias=alias;
        this.nombre=nombre;
        this.direccion=direccion;
        this.telefono=telefono;
    }
    //Getters
    public String getId(){return id; }
    public String getAlias(){return alias; }
    public String getNombre(){return nombre; }
    public String getDireccion(){return direccion; }
    public String getTelefono(){return telefono; }
    
    public String formatoArchivo(){
        return id + "," + alias + "," + nombre + "," + direccion + "," + telefono;
    }
}
