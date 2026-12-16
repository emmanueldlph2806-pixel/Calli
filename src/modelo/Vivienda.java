/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

public class Vivienda {
    
private int idVivienda;
    private String direccion;
    private double precio;
    private double metrosCuadrados;
    private int habitaciones;
    private int banios;
    private String descripcion;
    private int idUsuario;
    private int idTipoPublicacion;
    private String tipoPublicacionDesc; // Almacena 'Venta' o 'Renta'
    private String tipoPropiedad; // Almacena 'Casa' o 'Departamento'
    private String colonia;
    private String codigoPostal;

    public Vivienda() {
    }

    public Vivienda(int idVivienda, String direccion, String colonia, String codigoPostal, double precio, double metrosCuadrados, int habitaciones, int banios, String descripcion, int idUsuario, int idTipoPublicacion, String tipoPublicacionDesc) {
        this.idVivienda = idVivienda;
        this.direccion = direccion;
        this.colonia = colonia;
        this.codigoPostal = codigoPostal;
        this.precio = precio;
        this.metrosCuadrados = metrosCuadrados;
        this.habitaciones = habitaciones;
        this.banios = banios;
        this.descripcion = descripcion;
        this.idUsuario = idUsuario;
        this.idTipoPublicacion = idTipoPublicacion;
        this.tipoPublicacionDesc = tipoPublicacionDesc;
    }

    // Getters y Setters
    public int getIdVivienda() { return idVivienda; }
    public void setIdVivienda(int idVivienda) { this.idVivienda = idVivienda; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    public double getMetrosCuadrados() { return metrosCuadrados; }
    public void setMetrosCuadrados(double metrosCuadrados) { this.metrosCuadrados = metrosCuadrados; }

    public int getHabitaciones() { return habitaciones; }
    public void setHabitaciones(int habitaciones) { this.habitaciones = habitaciones; }

    public int getBanios() { return banios; }
    public void setBanios(int banios) { this.banios = banios; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public int getIdTipoPublicacion() { return idTipoPublicacion; }
    public void setIdTipoPublicacion(int idTipoPublicacion) { this.idTipoPublicacion = idTipoPublicacion; }

    public String getTipoPublicacionDesc() { return tipoPublicacionDesc; }
    public void setTipoPublicacionDesc(String tipoPublicacionDesc) { this.tipoPublicacionDesc = tipoPublicacionDesc; }

    public int getBanos() {
        return banios;
    }

    public String getTipoPropiedad() { return tipoPropiedad; }
    public void setTipoPropiedad(String tipoPropiedad) { this.tipoPropiedad = tipoPropiedad; }
    
    public String getColonia() { return colonia; }
    public void setColonia(String colonia) { this.colonia = colonia; }
    
    public String getCodigoPostal() { return codigoPostal; }
    public void setCodigoPostal(String codigoPostal) { this.codigoPostal = codigoPostal; }
}

