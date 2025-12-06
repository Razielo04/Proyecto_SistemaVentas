package Modelo;
import Vista.LoginVent;
/*import com.formdev.flatlaf.FlatDarkLaf;*/
import javax.swing.UIManager;
/**
 *
 * @author razge
 */
public class Login {
    public static void main(String args[]) {
        // TODO code application logic here
        /* FlatDarkLaf.setup();*/
        LoginVent logvnt= new LoginVent();
        logvnt.setVisible(true);
        logvnt.setLocationRelativeTo(null);
        
    }
    
}
