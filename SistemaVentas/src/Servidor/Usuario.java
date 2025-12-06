package Servidor;

public class Usuario {
    private String username;
    private String password;
    //Constructoc
    public Usuario(String username, String password){
        this.username=username;
        this.password=password;
    }
    //Getters
    public String getName(){return username;}
    public String getPassword(){return password;}
    
    public String formatoArchivo(){
        return username + ","+ password;
    }
}
