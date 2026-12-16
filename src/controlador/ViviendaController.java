/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import modelo.Vivienda;
import modelo.ViviendaBD;
import vista.FrmInicio;
import vista.PanelCardVivienda;
import vista.FrmDetalleVivienda;
import modelo.usuarioBD;
import modelo.usuario;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

// 1. AGREGA "implements ActionListener" AQUÍ:
public class ViviendaController implements ActionListener {
    
    private FrmInicio vista;
    private ViviendaBD modeloBD;
    private modelo.usuario usuarioActual;

    private String filtroPubActivo = "Todas";
    private String filtroPropActivo = "Todas";

    public ViviendaController(FrmInicio vista, ViviendaBD modeloBD, modelo.usuario usuarioActual) {
        this.vista = vista;
        this.modeloBD = modeloBD;
        this.usuarioActual = usuarioActual;

        if (this.vista.btnTodas != null) this.vista.btnTodas.addActionListener(this);
        if (this.vista.btnEnVenta != null) this.vista.btnEnVenta.addActionListener(this);
        if (this.vista.btnEnRenta != null) this.vista.btnEnRenta.addActionListener(this);
        if (this.vista.btnCasa != null) this.vista.btnCasa.addActionListener(this);
        if (this.vista.btnDepartamento != null) this.vista.btnDepartamento.addActionListener(this);
        
        // Agregar listener si existe el boton de mi perfil
        try {
            java.lang.reflect.Field field = this.vista.getClass().getDeclaredField("btnMiPerfil");
            field.setAccessible(true);
            javax.swing.JButton btnPerfil = (javax.swing.JButton) field.get(this.vista);
            if (btnPerfil != null) {
                btnPerfil.addActionListener(e -> {
                    vista.dispose();
                    if (usuarioActual != null && usuarioActual.getTipo_usuario().equalsIgnoreCase("Administrador")) {
                        vista.FrmPerfilAdmin frmAdmin = new vista.FrmPerfilAdmin(usuarioActual);
                        PerfilAdminController ctrl = new PerfilAdminController(frmAdmin, usuarioActual);
                        frmAdmin.setLocationRelativeTo(null);
                        frmAdmin.setVisible(true);
                    } else {
                        vista.FrmMiPerfil frmPerfil = new vista.FrmMiPerfil(usuarioActual);
                        PerfilController pc = new PerfilController(frmPerfil, usuarioActual);
                        frmPerfil.setLocationRelativeTo(null);
                        frmPerfil.setVisible(true);
                    }
                });
            }
        } catch (Exception ex) {
            System.out.println("No se pudo enlazar btnMiPerfil");
        }

        // Búsqueda por texto (Zonas/Dirección)
        if (this.vista.getTxtBuscar() != null) {
            // Quitar texto por defecto al dar clic
            this.vista.getTxtBuscar().addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    if (vista.getTxtBuscar().getText().equals("Buscar Viviendas")) {
                        vista.getTxtBuscar().setText("");
                    }
                }
            });

            // Escuchar cambios de texto
            this.vista.getTxtBuscar().getDocument().addDocumentListener(new DocumentListener() {
                public void insertUpdate(DocumentEvent e) { cargarTarjetas(); }
                public void removeUpdate(DocumentEvent e) { cargarTarjetas(); }
                public void changedUpdate(DocumentEvent e) { cargarTarjetas(); }
            });
        }

        cargarTarjetas();
    }

    private void cargarTarjetas() {
        if (vista.panelContenedor != null) {
            vista.panelContenedor.removeAll();
            // Arreglar el layout para que salgan todas las tarjetas en 2 columnas y scroll infinito hacia abajo
            vista.panelContenedor.setLayout(new java.awt.GridLayout(0, 2, 25, 25));
        }
        
        String termino = "";
        if (vista.getTxtBuscar() != null && !vista.getTxtBuscar().getText().equals("Buscar Viviendas")) {
            termino = vista.getTxtBuscar().getText();
        }

        List<Vivienda> lista = modeloBD.listarViviendas(filtroPubActivo, -1, termino);

        for (Vivienda v : lista) {
            // Filtro secundario (Casa o Departamento)
            if (!filtroPropActivo.equals("Todas")) {
                if (v.getTipoPropiedad() == null || !v.getTipoPropiedad().equalsIgnoreCase(filtroPropActivo)) {
                    continue; // Saltar si no coincide
                }
            }

            PanelCardVivienda tarjeta = new PanelCardVivienda();
            tarjeta.setDatos(v);
            
            // Logica del boton ofertar directo en la tarjeta
            if (tarjeta.getBtnOfertar() != null) {
                tarjeta.getBtnOfertar().addActionListener(ev -> {
                    if (usuarioActual != null && usuarioActual.getTipo_usuario().equalsIgnoreCase("Administrador")) {
                        javax.swing.JOptionPane.showMessageDialog(vista, "No puede ofertar ya que es administrador.");
                    } else if (usuarioActual != null && usuarioActual.getTipo_usuario().equalsIgnoreCase("Arrendador")) {
                        javax.swing.JOptionPane.showMessageDialog(vista, "Los arrendadores no pueden ofertar viviendas.");
                    } else {
                        // Es Arrendatario
                        vista.FrmCrearOferta dialogOferta = new vista.FrmCrearOferta();
                        dialogOferta.setLocationRelativeTo(vista);
                        dialogOferta.btnGuardar.addActionListener(e_btn -> {
                            if(dialogOferta.txtMensaje.getText().trim().isEmpty()) {
                                javax.swing.JOptionPane.showMessageDialog(dialogOferta, "El mensaje no puede estar vacío.");
                                return;
                            }
                            modelo.Oferta nuevaOferta = new modelo.Oferta();
                            nuevaOferta.setMensajeOferta(dialogOferta.txtMensaje.getText());
                            nuevaOferta.setIdUsuario(usuarioActual.getId());
                            nuevaOferta.setIdVivienda(v.getIdVivienda());
                            
                            modelo.OfertaBD obd = new modelo.OfertaBD();
                            if(obd.insertar(nuevaOferta)) {
                                javax.swing.JOptionPane.showMessageDialog(dialogOferta, "Oferta enviada correctamente.");
                                dialogOferta.dispose();
                            } else {
                                javax.swing.JOptionPane.showMessageDialog(dialogOferta, "Error al enviar la oferta.");
                            }
                        });
                        dialogOferta.setVisible(true);
                    }
                });
            }
            
            // Agregar evento de clic a toda la tarjeta para ver detalles
            tarjeta.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    usuarioBD ubd = new usuarioBD();
                    usuario dueño = ubd.obtenerUsuarioPorId(v.getIdUsuario());
                    
                    FrmDetalleVivienda frmDetalle = new FrmDetalleVivienda(v, dueño);
                    
                    // Si el usuario es Arrendatario, puede ofertar
                    if(usuarioActual != null && !usuarioActual.getTipo_usuario().equals("Arrendatario")) {
                        if (frmDetalle.btnOfertar != null) {
                            frmDetalle.btnOfertar.setText("Generar Reporte de Ofertas");
                            // Limpiar listeners anteriores de ofertar (si hubiera)
                            for(java.awt.event.ActionListener al : frmDetalle.btnOfertar.getActionListeners()) {
                                frmDetalle.btnOfertar.removeActionListener(al);
                            }
                            frmDetalle.btnOfertar.addActionListener(ev -> {
                                modelo.OfertaBD obd = new modelo.OfertaBD();
                                java.util.List<modelo.Oferta> listaOfertas = obd.obtenerOfertasPorVivienda(v.getIdVivienda());
                                
                                if (listaOfertas.isEmpty()) {
                                    javax.swing.JOptionPane.showMessageDialog(frmDetalle, "No existe ofertas recientes");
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
                    } else {
                        // Accion para Arrendatario (Ofertar)
                        if (frmDetalle.btnOfertar != null) {
                            frmDetalle.btnOfertar.addActionListener(ev -> {
                                vista.FrmCrearOferta dialogOferta = new vista.FrmCrearOferta();
                                dialogOferta.setLocationRelativeTo(frmDetalle);
                                dialogOferta.btnGuardar.addActionListener(e_btn -> {
                                    if(dialogOferta.txtMensaje.getText().trim().isEmpty()) {
                                        javax.swing.JOptionPane.showMessageDialog(dialogOferta, "El mensaje no puede estar vacío.");
                                        return;
                                    }
                                    modelo.Oferta nuevaOferta = new modelo.Oferta();
                                    nuevaOferta.setMensajeOferta(dialogOferta.txtMensaje.getText());
                                    nuevaOferta.setIdUsuario(usuarioActual.getId());
                                    nuevaOferta.setIdVivienda(v.getIdVivienda());
                                    
                                    modelo.OfertaBD obd = new modelo.OfertaBD();
                                    if(obd.insertar(nuevaOferta)) {
                                        javax.swing.JOptionPane.showMessageDialog(dialogOferta, "Oferta enviada correctamente.");
                                        dialogOferta.dispose();
                                    } else {
                                        javax.swing.JOptionPane.showMessageDialog(dialogOferta, "Error al enviar la oferta.");
                                    }
                                });
                                dialogOferta.setVisible(true);
                            });
                        }
                    }
                    
                    // Accion boton cerrar
                    if (frmDetalle.btnCerrar != null) frmDetalle.btnCerrar.addActionListener(ev -> frmDetalle.dispose());
                    
                    frmDetalle.setVisible(true);
                }
            });
            
            vista.panelContenedor.add(tarjeta);
        }

        if (vista.panelContenedor.getComponentCount() == 0) {
            if (!termino.isEmpty()) {
                javax.swing.JOptionPane.showMessageDialog(vista, "No se encontraron viviendas relacionadas con la búsqueda");
            } else {
                javax.swing.JOptionPane.showMessageDialog(vista, "No hay viviendas que coincidan con el filtro seleccionado");
            }
        }

        vista.panelContenedor.revalidate();
        vista.panelContenedor.repaint();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.btnTodas) {
            filtroPubActivo = "Todas";
            filtroPropActivo = "Todas";
        } else if (e.getSource() == vista.btnEnVenta) {
            filtroPubActivo = "Venta";
        } else if (e.getSource() == vista.btnEnRenta) {
            filtroPubActivo = "Renta";
        } else if (e.getSource() == vista.btnCasa) {
            filtroPropActivo = "Casa";
        } else if (e.getSource() == vista.btnDepartamento) {
            filtroPropActivo = "Departamento";
        }
        cargarTarjetas();
    }
}