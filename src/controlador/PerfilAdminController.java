package controlador;

import modelo.usuario;
import vista.FrmPerfilAdmin;
import vista.FrmGestionUsuario;
import vista.FrmGestionVivienda;
import vista.FrmInicio;

public class PerfilAdminController {

    private FrmPerfilAdmin vista;
    private usuario usuarioActual;

    public PerfilAdminController(FrmPerfilAdmin vista, usuario u) {
        this.vista = vista;
        this.usuarioActual = u;

        // Listeners
        this.vista.getBtnGestUsuarios().addActionListener(e -> abrirGestUsuarios());
        this.vista.getBtnGestViviendas().addActionListener(e -> abrirGestViviendas());
        
        this.vista.getBtnInicio().addActionListener(e -> volverAInicio());
        this.vista.getBtnCerrarSesion().addActionListener(e -> cerrarSesion());
    }

    private void abrirGestUsuarios() {
        FrmGestionUsuario frmGest = new FrmGestionUsuario();
        GestionUsuarioController ctrl = new GestionUsuarioController(frmGest);
        frmGest.setVisible(true);
        // Opcionalmente this.vista.dispose(); si se desea cerrar el perfil
    }

    private void abrirGestViviendas() {
        FrmGestionVivienda frmGest = new FrmGestionVivienda(usuarioActual);
        GestionViviendaController ctrl = new GestionViviendaController(frmGest);
        frmGest.setVisible(true);
        // Opcionalmente this.vista.dispose(); si se desea cerrar el perfil
    }

    private void volverAInicio() {
        FrmInicio inicio = new FrmInicio(usuarioActual);
        ViviendaController ctrl = new ViviendaController(inicio, new modelo.ViviendaBD(), usuarioActual);
        inicio.setVisible(true);
        this.vista.dispose();
    }

    private void cerrarSesion() {
        FrmInicio inicio = new FrmInicio();
        ViviendaController ctrl = new ViviendaController(inicio, new modelo.ViviendaBD(), null);
        inicio.setVisible(true);
        this.vista.dispose();
    }
}
