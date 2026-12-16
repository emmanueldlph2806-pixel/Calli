package modelo;

import java.sql.Date;

public class Oferta {
    private int idOferta;
    private String mensajeOferta;
    private Date fechaOferta;
    private String estadoOferta;
    private int idUsuario;
    private int idVivienda;
    
    // Campo extra para mostrar en la tabla (no está en la tabla de BD directamente)
    private String nombreUsuario;

    public Oferta() {
    }

    public Oferta(int idOferta, String mensajeOferta, Date fechaOferta, String estadoOferta, int idUsuario, int idVivienda) {
        this.idOferta = idOferta;
        this.mensajeOferta = mensajeOferta;
        this.fechaOferta = fechaOferta;
        this.estadoOferta = estadoOferta;
        this.idUsuario = idUsuario;
        this.idVivienda = idVivienda;
    }

    public int getIdOferta() {
        return idOferta;
    }

    public void setIdOferta(int idOferta) {
        this.idOferta = idOferta;
    }

    public String getMensajeOferta() {
        return mensajeOferta;
    }

    public void setMensajeOferta(String mensajeOferta) {
        this.mensajeOferta = mensajeOferta;
    }

    public Date getFechaOferta() {
        return fechaOferta;
    }

    public void setFechaOferta(Date fechaOferta) {
        this.fechaOferta = fechaOferta;
    }

    public String getEstadoOferta() {
        return estadoOferta;
    }

    public void setEstadoOferta(String estadoOferta) {
        this.estadoOferta = estadoOferta;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public int getIdVivienda() {
        return idVivienda;
    }

    public void setIdVivienda(int idVivienda) {
        this.idVivienda = idVivienda;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }
}
