package controlador;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import modelo.Vivienda;
import modelo.ViviendaBD;
import modelo.usuario;
import vista.FrmCuestionarioVivienda;
import vista.FrmInicio;

public class CuestionarioController implements ActionListener {

    private FrmCuestionarioVivienda vista;
    private ViviendaBD modeloBD;
    private usuario usuarioActual;
    private File archivoImagenSeleccionado;
    private Vivienda viviendaEnEdicion = null; // Para saber si estamos editando

    public CuestionarioController(FrmCuestionarioVivienda vista, ViviendaBD modeloBD, usuario usuarioActual) {
        this.vista = vista;
        this.modeloBD = modeloBD;
        this.usuarioActual = usuarioActual;

        // Añadir los action listeners
        if (this.vista.getBtnRegistrar() != null) {
            this.vista.getBtnRegistrar().addActionListener(this);
        }
        if (this.vista.getBtnSubirFoto() != null) {
            this.vista.getBtnSubirFoto().addActionListener(this);
        }
        if (this.vista.getBtnAtras2() != null) {
            this.vista.getBtnAtras2().addActionListener(this);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (vista.getBtnAtras2() != null && e.getSource() == vista.getBtnAtras2()) {
            volverAlInicio();
        } else if (vista.getBtnSubirFoto() != null && e.getSource() == vista.getBtnSubirFoto()) {
            seleccionarFoto();
        } else if (vista.getBtnRegistrar() != null && e.getSource() == vista.getBtnRegistrar()) {
            registrarVivienda();
        }
    }

    private void volverAlInicio() {
        FrmInicio inicio = new FrmInicio(this.usuarioActual);
        ViviendaController ctrl = new ViviendaController(inicio, new ViviendaBD(), this.usuarioActual);
        inicio.setLocationRelativeTo(null);
        inicio.setVisible(true);
        vista.dispose();
    }

    private void seleccionarFoto() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Seleccionar foto de la vivienda");
        FileNameExtensionFilter filter = new FileNameExtensionFilter("Imágenes (JPG, PNG)", "jpg", "jpeg", "png");
        fileChooser.setFileFilter(filter);

        int seleccion = fileChooser.showOpenDialog(vista);
        if (seleccion == JFileChooser.APPROVE_OPTION) {
            archivoImagenSeleccionado = fileChooser.getSelectedFile();
            
            // Mostrar vista previa en el JLabel
            try {
                ImageIcon icon = new ImageIcon(archivoImagenSeleccionado.getAbsolutePath());
                java.awt.Image img = icon.getImage().getScaledInstance(200, 150, java.awt.Image.SCALE_SMOOTH);
                vista.getLblVistaPrevia().setIcon(new ImageIcon(img));
                vista.getLblVistaPrevia().setText("");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(vista, "No se pudo cargar la vista previa.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void registrarVivienda() {
        // 1. Validaciones básicas
        if (archivoImagenSeleccionado == null) {
            JOptionPane.showMessageDialog(vista, "Por favor seleccione una foto de la vivienda.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String calle = vista.getCalle();
        String colonia = vista.getColonia();
        String cpostal = vista.getCPostal();
        String superficie = vista.getSuperficie();
        String precioStr = vista.getPrecio();
        String descripcion = vista.getDescripcion();

        if (calle.isEmpty() || colonia.isEmpty() || cpostal.isEmpty() || superficie.isEmpty() || precioStr.isEmpty()) {
            JOptionPane.showMessageDialog(vista, "Por favor llene todos los campos de texto obligatorios.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double precioVal;
        double superficieVal;
        try {
            precioVal = Double.parseDouble(precioStr);
            superficieVal = Double.parseDouble(superficie);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(vista, "Precio y Superficie deben ser números válidos (Ej. 1500.50).", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 2. Construir el objeto Vivienda
        Vivienda v = (viviendaEnEdicion != null) ? viviendaEnEdicion : new Vivienda();
        v.setDireccion(calle);
        v.setColonia(colonia);
        v.setCodigoPostal(cpostal);
        v.setPrecio(precioVal);
        v.setMetrosCuadrados(superficieVal);
        v.setDescripcion(descripcion);
        v.setHabitaciones(vista.getHabitaciones());
        v.setBanios(vista.getBanos());
        
        int idTipo = vista.getOferta().equalsIgnoreCase("Venta") ? 1 : 2;
        v.setIdTipoPublicacion(idTipo);
        v.setIdUsuario(this.usuarioActual.getId());
        v.setTipoPropiedad(vista.getTipoPropiedad());

        // 3. Insertar o Actualizar en BD
        boolean operacionExitosa = false;
        int idViviendaFinal = -1;

        if (viviendaEnEdicion != null) {
            // Modo Edición
            operacionExitosa = modeloBD.actualizarVivienda(v);
            idViviendaFinal = v.getIdVivienda();
        } else {
            // Modo Registro Nuevo
            int idGenerado = modeloBD.insertarVivienda(v);
            if (idGenerado > 0) {
                operacionExitosa = true;
                idViviendaFinal = idGenerado;
            }
        }

        if (operacionExitosa) {
            // 4. Copiar imagen local
            try {
                String directorioImagenes = System.getProperty("user.dir") + "/src/imagenes";
                File dir = new File(directorioImagenes);
                if (!dir.exists()) dir.mkdirs();
                
                File destino = new File(dir, "casa" + idViviendaFinal + ".jpg");
                Files.copy(archivoImagenSeleccionado.toPath(), destino.toPath(), StandardCopyOption.REPLACE_EXISTING);
                
                String mensaje = (viviendaEnEdicion != null) ? "¡Vivienda actualizada exitosamente!" : "¡Vivienda registrada exitosamente!";
                JOptionPane.showMessageDialog(vista, mensaje, "Éxito", JOptionPane.INFORMATION_MESSAGE);
                volverAlInicio();
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(vista, "Guardada, pero falló la imagen: " + ex.getMessage(), "Error", JOptionPane.WARNING_MESSAGE);
                volverAlInicio();
            }
        } else {
            JOptionPane.showMessageDialog(vista, "Error al guardar en BD.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public void cargarDatosParaEdicion(Vivienda v) {
        this.viviendaEnEdicion = v;
        vista.getBtnRegistrar().setText("Guardar Cambios"); // Cambiar texto del botón
        
        vista.setCalle(v.getDireccion());
        vista.setColonia(v.getColonia());
        vista.setCPostal(v.getCodigoPostal());
        
        vista.setPrecio(String.valueOf(v.getPrecio()));
        vista.setSuperficie(String.valueOf(v.getMetrosCuadrados()));
        vista.setDescripcion(v.getDescripcion());
        vista.setOferta(v.getTipoPublicacionDesc());
        vista.setTipoPropiedad(v.getTipoPropiedad());
        vista.setHabitaciones(String.valueOf(v.getHabitaciones()));
        vista.setBanos(String.valueOf(v.getBanos()));
        
        // Cargar vista previa de imagen si existe
        try {
            String rutaImagen = "/imagenes/casa" + v.getIdVivienda() + ".jpg";
            java.net.URL imgURL = vista.getClass().getResource(rutaImagen);
            if (imgURL != null) {
                // Necesitamos el File local para que no truene si no cambian la foto
                archivoImagenSeleccionado = new File(imgURL.toURI());
                ImageIcon icon = new ImageIcon(imgURL);
                java.awt.Image img = icon.getImage().getScaledInstance(200, 150, java.awt.Image.SCALE_SMOOTH);
                vista.getLblVistaPrevia().setIcon(new ImageIcon(img));
                vista.getLblVistaPrevia().setText("");
            }
        } catch (Exception e) {
            System.out.println("Sin imagen previa local");
        }
    }
}
