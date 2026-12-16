/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JOptionPane;
import modelo.usuario;
import modelo.usuarioBD;
import vista.FrmRegistroUsuario;
import vista.FrmInicio_sesion;

public class UsuarioController implements ActionListener {

    private FrmRegistroUsuario ventana;
    private usuarioBD usuariodb;

    public UsuarioController(FrmRegistroUsuario ventana, usuarioBD usuariodb){
        this.ventana = ventana;
        this.usuariodb = usuariodb;
        if(this.ventana.getBtnGuardar() != null){
            this.ventana.getBtnGuardar().addActionListener(this);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if(e.getSource() == ventana.getBtnGuardar()){
            guardarUsuario();
        }
    }

    //METODO PARA GUARDAR USUARIO
    private void guardarUsuario(){

        String nombre = ventana.getNombre();
        String apellido = ventana.getApellido();
        String correo = ventana.getCorreo();
        String telefono = ventana.getTelefono();
        String tipoUsuario = ventana.getTipoUsuario();
        String identificacion = ventana.getIdentificacion();
        String pass = ventana.getPass();
        String confPass = ventana.getConfirmPass();

        if(nombre.isEmpty() || apellido.isEmpty() || correo.isEmpty() || pass.isEmpty()){
            JOptionPane.showMessageDialog(ventana, "Completa los campos obligatorios (Nombre, Apellido, Correo, Contraseña)");
            return;
        }
        
        if(!pass.equals(confPass)) {
            JOptionPane.showMessageDialog(ventana, "Las contraseñas no coinciden");
            return;
        }

        // Validación RNF2: mínimo 8 caracteres, al menos una letra mayúscula y un número
        if (pass.length() < 8 || !pass.matches(".*[A-Z].*") || !pass.matches(".*\\d.*")) {
            JOptionPane.showMessageDialog(ventana, "La contraseña debe tener mínimo 8 caracteres, incluir al menos una mayúscula y un número.");
            return;
        }

        usuario nuevoUsuario = new usuario(nombre, apellido, correo, telefono, tipoUsuario, identificacion, pass);

        boolean resultado = usuariodb.insertar(nuevoUsuario);

        if(resultado){
            JOptionPane.showMessageDialog(ventana, "Registro exitoso");
            // Volver al login después del registro
            FrmInicio_sesion login = new FrmInicio_sesion();
            login.setVisible(true);
            ventana.dispose();
        } else {
            JOptionPane.showMessageDialog(ventana, "Error al registrar (quizá el correo ya existe)");
        }
    }
}