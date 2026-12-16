package controlador;

import modelo.Vivienda;
import modelo.ViviendaBD;
import vista.FrmGestionVivienda;
import javax.swing.table.DefaultTableModel;
import javax.swing.JOptionPane;
import java.util.List;

public class GestionViviendaController {

    private FrmGestionVivienda vista;
    private ViviendaBD vbd;
    private int idSeleccionado = -1;

    public GestionViviendaController(FrmGestionVivienda vista) {
        this.vista = vista;
        this.vbd = new ViviendaBD();
        
        cargarTabla();
        
        // Listener de la tabla
        this.vista.getTablaViviendas().addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                seleccionarFila();
            }
        });
        
        // Listeners de botones
        if (this.vista.getBtnEditar() != null) this.vista.getBtnEditar().addActionListener(e -> editarVivienda());
        if (this.vista.getBtnEliminar() != null) this.vista.getBtnEliminar().addActionListener(e -> eliminarVivienda());
        if (this.vista.getBtnNVivienda2() != null) this.vista.getBtnNVivienda2().addActionListener(e -> nuevaVivienda());
        if (this.vista.getBtnAtras2() != null) this.vista.getBtnAtras2().addActionListener(e -> vista.dispose());
    }

    private void nuevaVivienda() {
        // Reutilizamos FrmCuestionarioVivienda
        vista.FrmCuestionarioVivienda frmCuestionario = new vista.FrmCuestionarioVivienda(this.vista.getUsuarioActual()); 
        CuestionarioController cc = new CuestionarioController(frmCuestionario, vbd, this.vista.getUsuarioActual());
        frmCuestionario.setLocationRelativeTo(null);
        frmCuestionario.setVisible(true);
        // Opcional: recargar tabla al cerrar o dejar que el admin la cierre manualmente
    }

    private void cargarTabla() {
        DefaultTableModel modelo = new DefaultTableModel();
        modelo.addColumn("ID");
        modelo.addColumn("Colonia");
        modelo.addColumn("Tipo");
        modelo.addColumn("Oferta");
        modelo.addColumn("Precio");
        modelo.addColumn("Dueño ID");

        List<Vivienda> lista = vbd.listarViviendas("Todas");
        for (Vivienda v : lista) {
            Object[] fila = new Object[6];
            fila[0] = v.getIdVivienda();
            fila[1] = v.getColonia();
            fila[2] = v.getTipoPropiedad();
            fila[3] = v.getTipoPublicacionDesc();
            fila[4] = v.getPrecio();
            fila[5] = v.getIdUsuario();
            modelo.addRow(fila);
        }
        vista.getTablaViviendas().setModel(modelo);
    }

    private void seleccionarFila() {
        int fila = vista.getTablaViviendas().getSelectedRow();
        if (fila >= 0) {
            idSeleccionado = Integer.parseInt(vista.getTablaViviendas().getValueAt(fila, 0).toString());
            
            // Buscar la vivienda en la BD o en la lista
            List<Vivienda> lista = vbd.listarViviendas("Todas");
            for(Vivienda v : lista) {
                if(v.getIdVivienda() == idSeleccionado) {
                    vista.setCalle(v.getDireccion());
                    vista.setColonia(v.getColonia());
                    vista.setCPostal(v.getCodigoPostal());
                    vista.setSuperficie(String.valueOf(v.getMetrosCuadrados()));
                    vista.setPrecio(String.valueOf(v.getPrecio()));
                    vista.setDescripcion(v.getDescripcion());
                    
                    vista.setOferta(v.getTipoPublicacionDesc());
                    vista.setHabitaciones(String.valueOf(v.getHabitaciones()));
                    vista.setBanos(String.valueOf(v.getBanios()));
                    vista.setTipoPropiedad(v.getTipoPropiedad());
                    break;
                }
            }
        }
    }

    private void editarVivienda() {
        if (idSeleccionado == -1) {
            JOptionPane.showMessageDialog(vista, "Seleccione una vivienda de la tabla");
            return;
        }
        
        Vivienda v = new Vivienda();
        v.setIdVivienda(idSeleccionado);
        v.setDireccion(vista.getCalle());
        v.setColonia(vista.getColonia());
        v.setCodigoPostal(vista.getCPostal());
        try {
            v.setPrecio(Double.parseDouble(vista.getPrecio()));
            v.setMetrosCuadrados(Double.parseDouble(vista.getSuperficie()));
            v.setHabitaciones(vista.getHabitaciones());
            v.setBanios(vista.getBanos());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(vista, "Ingrese números válidos para precio, superficie, habitaciones y baños.");
            return;
        }
        v.setDescripcion(vista.getDescripcion());
        v.setTipoPropiedad(vista.getTipoPropiedad());
        
        if (vbd.actualizarVivienda(v)) {
            JOptionPane.showMessageDialog(vista, "Vivienda actualizada correctamente");
            cargarTabla();
        } else {
            JOptionPane.showMessageDialog(vista, "Error al actualizar la vivienda");
        }
    }

    private void eliminarVivienda() {
        if (idSeleccionado == -1) {
            JOptionPane.showMessageDialog(vista, "Seleccione una vivienda de la tabla");
            return;
        }
        
        int resp = JOptionPane.showConfirmDialog(vista, "¿Seguro que desea eliminar esta vivienda?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if(resp == JOptionPane.YES_OPTION) {
            if (vbd.eliminarVivienda(idSeleccionado)) {
                JOptionPane.showMessageDialog(vista, "Vivienda eliminada correctamente.");
                cargarTabla();
                idSeleccionado = -1;
            } else {
                JOptionPane.showMessageDialog(vista, "Error al eliminar la vivienda.");
            }
        }
    }
}
