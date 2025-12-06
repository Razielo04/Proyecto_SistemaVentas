package Vista;
import java.util.*;
import java.text.*;//Por si las dudas 
import Modelo.*;
import Control.*;
import Servidor.*;
import java.io.*;
import java.net.*;
import java.util.concurrent.*;
import javax.swing.JOptionPane;
public class LoginVent extends javax.swing.JFrame {
    public LoginVent() {
        initComponents();
    }
    private Vendedor vendedorConectado;
    private Socket socket;
    private BufferedReader entrada;
    private PrintWriter salida;
    public String getServidor() {
    return txtserv.getText();
    }
      public String getPuerto() {
        return txtport.getText();
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        server = new javax.swing.JLabel();
        txtserv = new javax.swing.JTextField();
        puerto = new javax.swing.JLabel();
        txtport = new javax.swing.JTextField();
        login = new javax.swing.JLabel();
        txtlogin = new javax.swing.JTextField();
        password = new javax.swing.JLabel();
        btnconec = new javax.swing.JButton();
        btnregis = new javax.swing.JButton();
        txtpass = new javax.swing.JPasswordField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Login");

        server.setFont(new java.awt.Font("Dialog", 0, 12)); // NOI18N
        server.setText("Sever:");

        txtserv.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtservActionPerformed(evt);
            }
        });

        puerto.setFont(new java.awt.Font("Dialog", 0, 12)); // NOI18N
        puerto.setText("Port:");

        txtport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtportActionPerformed(evt);
            }
        });

        login.setFont(new java.awt.Font("Dialog", 0, 12)); // NOI18N
        login.setText("Login:");

        txtlogin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtloginActionPerformed(evt);
            }
        });

        password.setFont(new java.awt.Font("Dialog", 0, 12)); // NOI18N
        password.setText("Password:");

        btnconec.setText("Conectar");
        btnconec.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnconecActionPerformed(evt);
            }
        });

        btnregis.setText("Registrar");
        btnregis.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnregisActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(54, 54, 54)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(server, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtserv, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(26, 26, 26)
                                .addComponent(puerto, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(txtport, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(login, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(password, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(34, 34, 34)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtlogin, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtpass, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(74, 74, 74)
                        .addComponent(btnconec, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnregis)))
                .addContainerGap(37, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(server)
                    .addComponent(txtserv, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(puerto)
                    .addComponent(txtport, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(48, 48, 48)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtlogin, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(login))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtpass, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(password))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnconec)
                    .addComponent(btnregis))
                .addContainerGap(40, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtservActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtservActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtservActionPerformed

    private void txtloginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtloginActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtloginActionPerformed

    private void txtportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtportActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtportActionPerformed

    private void btnregisActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnregisActionPerformed
        // TODO add your handling code here:
    String usuario = txtlogin.getText().trim();
    String pass = new String(txtpass.getPassword()).trim();
    String ip = txtserv.getText();
    String port = txtport.getText();

    if (usuario.isEmpty() || pass.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Por favor ingrese usuario y contraseña.");
        return;
    }
    // Verificar autenticación
    Autentica sistema= new Autentica();
    if (sistema.autenticar(usuario, pass)) {
        JOptionPane.showMessageDialog(this, "¡Bienvenido " + usuario + " :b esperemos no seas robot!");
        // Aquí puedes hacer que se muestre la siguiente ventana (VentasPOO)
        VentasPOO vntP = new VentasPOO(usuario, ip, port, this);
        vntP.setVisible(true);
        this.dispose(); // Cerrar la ventana de login
    } else {
        JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos.");
    }
    }//GEN-LAST:event_btnregisActionPerformed

    private void btnconecActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnconecActionPerformed
        // TODO add your handling code here:
    String host = txtserv.getText().trim(); // Dirección del servidor
    String portText = txtport.getText().trim(); // Puerto

    if (host.isEmpty() || portText.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Debe ingresar servidor y puerto.");
        return;
    }
    try {
        int puerto = Integer.parseInt(portText); // Convertir puerto a número

        socket = new Socket(host, puerto); // Conectar al servidor
        entrada = new BufferedReader(new InputStreamReader(socket.getInputStream())); 
        salida = new PrintWriter(socket.getOutputStream(), true); // Crear flujo de salida

        JOptionPane.showMessageDialog(this, "Conectado al servidor");

        // Leer mensaje de bienvenida del servidor
        String respuesta = entrada.readLine(); 
        System.out.println("Servidor>> " + respuesta);

    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this, "El puerto debe ser un número válido.");
    } catch (IOException e) {
        
    }//GEN-LAST:event_btnconecActionPerformed
    }
    /**
     * @param args the command line arguments
     */
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnconec;
    private javax.swing.JButton btnregis;
    private javax.swing.JLabel login;
    private javax.swing.JLabel password;
    private javax.swing.JLabel puerto;
    private javax.swing.JLabel server;
    private javax.swing.JTextField txtlogin;
    private javax.swing.JPasswordField txtpass;
    private javax.swing.JTextField txtport;
    private javax.swing.JTextField txtserv;
    // End of variables declaration//GEN-END:variables
}
