package controlador;

import modelo.usuario;
import modelo.usuarioBD;
import vista.FrmGestionUsuario;
import javax.swing.table.DefaultTableModel;
import javax.swing.JOptionPane;
import java.util.List;

public class GestionUsuarioController {

    private FrmGestionUsuario vista;
    private usuarioBD ubd;
    private int idSeleccionado = -1;

    public GestionUsuarioController(FrmGestionUsuario vista) {
        this.vista = vista;
        this.ubd = new usuarioBD();
        
        cargarTabla();
        
        // Listener de la tabla
        this.vista.getTablaUsuarios().addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                seleccionarFila();
            }
        });
        
        // Listeners de botones
        if (this.vista.getBtnEditar() != null) this.vista.getBtnEditar().addActionListener(e -> editarUsuario());
        if (this.vista.getBtnEliminar() != null) this.vista.getBtnEliminar().addActionListener(e -> eliminarUsuario());
        if (this.vista.getBtnNUsuario2() != null) this.vista.getBtnNUsuario2().addActionListener(e -> agregarUsuario());
        if (this.vista.getBtnAtras() != null) this.vista.getBtnAtras().addActionListener(e -> vista.dispose());
    }

    private void cargarTabla() {
        DefaultTableModel modelo = new DefaultTableModel();
        modelo.addColumn("ID");
        modelo.addColumn("Nombre");
        modelo.addColumn("Apellido");
        modelo.addColumn("Correo");
        modelo.addColumn("Tipo");
        modelo.addColumn("Teléfono");
        modelo.addColumn("Ofertas Realizadas");

        modelo.OfertaBD obd = new modelo.OfertaBD();
        List<usuario> lista = ubd.consultarUsuarios();
        for (usuario u : lista) {
            Object[] fila = new Object[7];
            fila[0] = u.getId();
            fila[1] = u.getNombre();
            fila[2] = u.getApellido();
            fila[3] = u.getCorreo();
            fila[4] = u.getTipo_usuario();
            fila[5] = u.getTelefono();
            fila[6] = obd.contarOfertasPorUsuario(u.getId());
            modelo.addRow(fila);
        }
        vista.getTablaUsuarios().setModel(modelo);
    }

    private void seleccionarFila() {
        int fila = vista.getTablaUsuarios().getSelectedRow();
        if (fila >= 0) {
            idSeleccionado = Integer.parseInt(vista.getTablaUsuarios().getValueAt(fila, 0).toString());
            
            usuario u = ubd.obtenerUsuarioPorId(idSeleccionado);
            if(u != null) {
                vista.setNombre(u.getNombre());
                vista.setApellido(u.getApellido());
                vista.setCorreo(u.getCorreo());
                vista.setTelefono(u.getTelefono());
                vista.setTipoUsuario(u.getTipo_usuario());
            }
        }
    }

    private void editarUsuario() {
        if (idSeleccionado == -1) {
            JOptionPane.showMessageDialog(vista, "Seleccione un usuario de la tabla");
            return;
        }
        
        usuario u = new usuario();
        u.setId(idSeleccionado);
        u.setNombre(vista.getNombre());
        u.setApellido(vista.getApellido());
        u.setCorreo(vista.getCorreo());
        u.setTelefono(vista.getTelefono());
        // Nota: asumiendo que actualizarUsuario no actualiza pass/identificacion
        
        if (ubd.actualizarUsuario(u)) {
            JOptionPane.showMessageDialog(vista, "Usuario actualizado correctamente");
            cargarTabla();
            limpiarCampos();
            idSeleccionado = -1;
        } else {
            JOptionPane.showMessageDialog(vista, "Error al actualizar el usuario");
        }
    }

    private void eliminarUsuario() {
        if (idSeleccionado == -1) {
            JOptionPane.showMessageDialog(vista, "Seleccione un usuario de la tabla");
            return;
        }
        
        int resp = JOptionPane.showConfirmDialog(vista, "¿Seguro que desea eliminar al usuario?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if(resp == JOptionPane.YES_OPTION) {
            if(ubd.eliminarUsuario(idSeleccionado)) {
                JOptionPane.showMessageDialog(vista, "Usuario eliminado");
                cargarTabla();
                limpiarCampos();
                idSeleccionado = -1;
            } else {
                JOptionPane.showMessageDialog(vista, "El usuario tiene viviendas o registros asociados, por lo que no puede eliminarse.");
            }
        }
    }

    private void limpiarCampos() {
        vista.setNombre("");
        vista.setApellido("");
        vista.setCorreo("");
        vista.setTelefono("");
    }

    private void agregarUsuario() {
        if (vista.getNombre().isEmpty() || vista.getCorreo().isEmpty() || vista.getPass().isEmpty()) {
            JOptionPane.showMessageDialog(vista, "Llene los campos obligatorios (Nombre, Correo, Contraseña)");
            return;
        }
        
        usuario nuevo = new usuario();
        nuevo.setNombre(vista.getNombre());
        nuevo.setApellido(vista.getApellido());
        nuevo.setCorreo(vista.getCorreo());
        nuevo.setTelefono(vista.getTelefono());
        nuevo.setContrasenia(vista.getPass());
        nuevo.setTipo_usuario(vista.getTipoUsuario());
        
        if (ubd.insertar(nuevo)) {
            JOptionPane.showMessageDialog(vista, "mensaje de registro exitoso");
            cargarTabla();
            limpiarCampos();
        } else {
            JOptionPane.showMessageDialog(vista, "Error al registrar usuario");
        }
    }
}
