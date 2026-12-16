package controlador;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.JOptionPane;
import modelo.Vivienda;
import modelo.ViviendaBD;
import modelo.usuarioBD;
import vista.FrmMiPerfil;
import vista.FrmInicio;
import vista.FrmInicio_sesion;
import vista.FrmCuestionarioVivienda;
import vista.PanelCardVivienda;

public class PerfilController implements ActionListener {
    
    private FrmMiPerfil vista;
    private modelo.usuario usuarioActual;
    private ViviendaBD viviendaBD;
    private usuarioBD usuarioBD;
    
    public PerfilController(FrmMiPerfil vista, modelo.usuario usuarioActual) {
        this.vista = vista;
        this.usuarioActual = usuarioActual;
        this.viviendaBD = new ViviendaBD();
        this.usuarioBD = new usuarioBD();
        
        // Asignar los ActionListeners
        if (this.vista.getBtnEditar() != null) this.vista.getBtnEditar().addActionListener(this);
        if (this.vista.getBtnGuardar() != null) this.vista.getBtnGuardar().addActionListener(this);
        if (this.vista.getBtnInicio() != null) this.vista.getBtnInicio().addActionListener(this);
        if (this.vista.getBtnCerrarSesion() != null) this.vista.getBtnCerrarSesion().addActionListener(this);
        if (this.vista.getBtnNueva() != null) this.vista.getBtnNueva().addActionListener(this);
        
        // Inicializar la interfaz
        inicializarPerfil();
    }
    
    private void inicializarPerfil() {
        // 1. Mostrar info en el encabezado
        vista.getLblNombreMiPerfil().setText(usuarioActual.getNombre() + " " + usuarioActual.getApellido());
        vista.getLblCorreoMiPerfil().setText(usuarioActual.getCorreo());
        vista.getLblTelefono().setText("Telefono:" + usuarioActual.getTelefono());
        
        // 2. Llenar los campos de texto
        vista.getTxtNombre1().setText(usuarioActual.getNombre());
        vista.getTxtApellido().setText(usuarioActual.getApellido());
        vista.getTxtCorreo().setText(usuarioActual.getCorreo());
        vista.getTxtTelefono().setText(usuarioActual.getTelefono());
        
        // 3. Bloquear edición por defecto
        bloquearCampos(true);
        vista.getBtnGuardar().setEnabled(false);
        
        // 4. Lógica por Rol
        if (usuarioActual.getTipo_usuario().equals("Arrendatario")) {
            // El arrendatario no publica, así que ocultamos el botón "+ Nueva"
            vista.getBtnNueva().setVisible(false);
            cargarOfertasRealizadas();
        } else if (usuarioActual.getTipo_usuario().equals("Arrendador")) {
            // Es arrendador, cargar sus viviendas publicadas
            cargarViviendasPropias();
        }
    }
    
    private void bloquearCampos(boolean bloqueado) {
        // Bloquear = false enable, Bloquear = true no editables
        vista.getTxtNombre1().setEditable(!bloqueado);
        vista.getTxtApellido().setEditable(!bloqueado);
        vista.getTxtCorreo().setEditable(!bloqueado);
        vista.getTxtTelefono().setEditable(!bloqueado);
    }
    
    private void cargarViviendasPropias() {
        javax.swing.JPanel panelCards = vista.getPanelMisViviendasInner();
        if (panelCards != null) {
            panelCards.removeAll();
            // GridLayout para poner las tarjetas: 0 filas, 2 columnas, espacios 25
            panelCards.setLayout(new java.awt.GridLayout(0, 2, 25, 25));
            
            // Traer las viviendas solo del usuario actual
            List<Vivienda> lista = viviendaBD.listarViviendas("Todas", usuarioActual.getId());
            
            for (Vivienda v : lista) {
                vista.PanelCardMisViviendas tarjeta = new vista.PanelCardMisViviendas();
                tarjeta.setDatos(v);
                
                // Acción para Eliminar
                tarjeta.btnEliminarVivienda.addActionListener(e -> {
                    int confirm = JOptionPane.showConfirmDialog(vista, 
                            "¿Estás seguro de que deseas eliminar esta vivienda permanentemente?", 
                            "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        boolean exito = viviendaBD.eliminarVivienda(v.getIdVivienda());
                        if (exito) {
                            JOptionPane.showMessageDialog(vista, "Vivienda eliminada correctamente.");
                            cargarViviendasPropias(); // Recargar el muro de mis viviendas
                        } else {
                            JOptionPane.showMessageDialog(vista, "Error al eliminar la vivienda.", "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                });

                // Acción para Editar
                tarjeta.btnEditarVivienda.addActionListener(e -> {
                    FrmCuestionarioVivienda frmEdit = new FrmCuestionarioVivienda(this.usuarioActual);
                    CuestionarioController cc = new CuestionarioController(frmEdit, viviendaBD, usuarioActual);
                    // Cargar los datos actuales al formulario (Necesitaremos un método en CuestionarioController para esto)
                    cc.cargarDatosParaEdicion(v); 
                    frmEdit.setLocationRelativeTo(null);
                    frmEdit.setVisible(true);
                    vista.dispose(); // Cerrar perfil mientras edita
                });

                // Acción al dar clic en la tarjeta (Abrir detalles)
                tarjeta.addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseClicked(java.awt.event.MouseEvent e) {
                        vista.FrmDetalleVivienda frmDetalle = new vista.FrmDetalleVivienda(v, usuarioActual);
                        
                        // Configurar el botón como Consultar Ofertas
                        if (frmDetalle.btnOfertar != null) {
                            frmDetalle.btnOfertar.setText("Consultar Ofertas");
                            for(java.awt.event.ActionListener al : frmDetalle.btnOfertar.getActionListeners()) {
                                frmDetalle.btnOfertar.removeActionListener(al);
                            }
                            frmDetalle.btnOfertar.addActionListener(ev -> {
                                modelo.OfertaBD obd = new modelo.OfertaBD();
                                java.util.List<modelo.Oferta> listaOfertas = obd.obtenerOfertasPorVivienda(v.getIdVivienda());
                                
                                if (listaOfertas.isEmpty()) {
                                    JOptionPane.showMessageDialog(frmDetalle, "No existe ofertas recientes");
                                    return;
                                }
                                
                                vista.FrmVerOfertas frmOfertas = new vista.FrmVerOfertas();
                                javax.swing.table.DefaultTableModel tModel = new javax.swing.table.DefaultTableModel() {
                                    @Override
                                    public boolean isCellEditable(int row, int column) { return false; }
                                };
                                tModel.addColumn("ID");
                                tModel.addColumn("Usuario");
                                tModel.addColumn("Fecha");
                                tModel.addColumn("Estado");
                                tModel.addColumn("Mensaje");
                                
                                for (modelo.Oferta o : listaOfertas) {
                                    tModel.addRow(new Object[]{
                                        o.getIdOferta(),
                                        o.getNombreUsuario(),
                                        o.getFechaOferta(),
                                        o.getEstadoOferta(),
                                        o.getMensajeOferta()
                                    });
                                }
                                frmOfertas.tablaOfertas.setModel(tModel);
                                frmOfertas.setLocationRelativeTo(frmDetalle);
                                frmOfertas.setVisible(true);
                            });
                        }
                        
                        if (frmDetalle.btnCerrar != null) frmDetalle.btnCerrar.addActionListener(ev -> frmDetalle.dispose());
                        
                        frmDetalle.setLocationRelativeTo(vista);
                        frmDetalle.setVisible(true);
                    }
                });

                panelCards.add(tarjeta);
            }
            
            panelCards.revalidate();
            panelCards.repaint();
        }
    }

    private void cargarOfertasRealizadas() {
        javax.swing.JPanel panelCards = vista.getPanelMisViviendasInner();
        if (panelCards != null) {
            panelCards.removeAll();
            panelCards.setLayout(new java.awt.BorderLayout());
            
            List<modelo.Oferta> lista = new modelo.OfertaBD().obtenerOfertasRealizadas(usuarioActual.getId());
            
            String[] columnas = {"ID", "Mensaje", "Fecha", "Estado", "ID Vivienda"};
            javax.swing.table.DefaultTableModel modeloTabla = new javax.swing.table.DefaultTableModel(columnas, 0) {
                @Override
                public boolean isCellEditable(int row, int column) { return false; }
            };
            
            for (modelo.Oferta o : lista) {
                modeloTabla.addRow(new Object[]{
                    o.getIdOferta(),
                    o.getMensajeOferta(),
                    o.getFechaOferta(),
                    o.getEstadoOferta(),
                    o.getIdVivienda()
                });
            }
            
            javax.swing.JTable tabla = new javax.swing.JTable(modeloTabla);
            javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(tabla);
            panelCards.add(scroll, java.awt.BorderLayout.CENTER);
            
            panelCards.revalidate();
            panelCards.repaint();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.getBtnEditar()) {
            bloquearCampos(false);
            vista.getBtnGuardar().setEnabled(true);
            vista.getBtnEditar().setEnabled(false); // Ocultar o deshabilitar botón editar
            JOptionPane.showMessageDialog(vista, "Modo edición activado. Modifica tus datos y presiona Guardar Cambios.");
            
        } else if (e.getSource() == vista.getBtnGuardar()) {
            // Tomar nuevos datos
            usuarioActual.setNombre(vista.getTxtNombre1().getText());
            usuarioActual.setApellido(vista.getTxtApellido().getText());
            usuarioActual.setCorreo(vista.getTxtCorreo().getText());
            usuarioActual.setTelefono(vista.getTxtTelefono().getText());
            
            // Actualizar en BD (Necesitamos el método actualizarUsuario en UsuarioBD)
            boolean exito = usuarioBD.actualizarUsuario(usuarioActual);
            
            if (exito) {
                JOptionPane.showMessageDialog(vista, "¡Perfil actualizado exitosamente!");
                // Actualizar encabezado visual
                vista.getLblNombreMiPerfil().setText(usuarioActual.getNombre() + " " + usuarioActual.getApellido());
                vista.getLblCorreoMiPerfil().setText(usuarioActual.getCorreo());
                vista.getLblTelefono().setText("Telefono:" + usuarioActual.getTelefono());
                
                bloquearCampos(true);
                vista.getBtnGuardar().setEnabled(false);
                vista.getBtnEditar().setEnabled(true);
            } else {
                JOptionPane.showMessageDialog(vista, "Error al actualizar el perfil en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
            }
            
        } else if (e.getSource() == vista.getBtnInicio()) {
            // Volver al muro
            FrmInicio muro = new FrmInicio(usuarioActual);
            ViviendaController vc = new ViviendaController(muro, new ViviendaBD(), usuarioActual);
            muro.setLocationRelativeTo(null);
            muro.setVisible(true);
            vista.dispose();
            
        } else if (e.getSource() == vista.getBtnCerrarSesion()) {
            JOptionPane.showMessageDialog(vista, "Sesión cerrada correctamente.", "Cerrar Sesión", JOptionPane.INFORMATION_MESSAGE);
            vista.dispose();
            FrmInicio_sesion login = new FrmInicio_sesion();
            login.setLocationRelativeTo(null);
            login.setVisible(true);
            
        } else if (e.getSource() == vista.getBtnNueva()) {
            // Abrir formulario de vivienda nueva
            FrmCuestionarioVivienda frmCuestionario = new FrmCuestionarioVivienda(this.usuarioActual); 
            // Podríamos inyectarle su controlador aquí si es necesario, o el constructor de FrmCuestionario lo hace
            CuestionarioController cc = new CuestionarioController(frmCuestionario, new ViviendaBD(), usuarioActual);
            frmCuestionario.setLocationRelativeTo(null);
            frmCuestionario.setVisible(true);
            vista.dispose(); // O mantenerlo abierto
        }
    }
}
