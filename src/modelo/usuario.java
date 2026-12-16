/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

public class usuario {
    
    private int id;
    private String nombre;
    private String apellido;
    private String correo;
    private String telefono;
    private String tipo_usuario;
    private String identificacion;
    private String contrasenia;
    
    // 1. CONSTRUCTOR PARA INICIALIZAR UN OBJETO VACIO
    public usuario(){
        
    }
    
    // 2. CONSTRUCTOR PARA CREAR UN OBJETO DENTRO DEL SISTEMA (REGISTRO SIN ID AUN)
    public usuario(String nombre, String apellido, String correo, String telefono, String tipo_usuario, String identificacion, String contrasenia) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.correo = correo;
        this.telefono = telefono;
        this.tipo_usuario = tipo_usuario;
        this.identificacion = identificacion;
        this.contrasenia = contrasenia;
    }
    
    //3. CONSTRUCTOR PARA CREAR UN OBJETO QUE OCUPE LA BD CON ID
    public usuario(int id, String nombre, String apellido, String correo, String telefono, String tipo_usuario, String identificacion, String contrasenia) {
        this.id = id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.correo = correo;
        this.telefono = telefono;
        this.tipo_usuario = tipo_usuario;
        this.identificacion = identificacion;
        this.contrasenia = contrasenia;
    }
    
     //USAR GETTERS Y SETTERS PARA LAS OTRAS CLASES DEL SISTEMA

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    
    public String getApellido() {
        return apellido;
    }
    
    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }
    
    public String getTelefono() {
        return telefono;
    }
    
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getTipo_usuario() {
        return tipo_usuario;
    }

    public void setTipo_usuario(String tipo_usuario) {
        this.tipo_usuario = tipo_usuario;
    }
    
    public String getIdentificacion() {
        return identificacion;
    }
    
    public void setIdentificacion(String identificacion) {
        this.identificacion = identificacion;
    }
    
    public String getContrasenia() {
        return contrasenia;
    }
    
    public void setContrasenia(String contrasenia) {
        this.contrasenia = contrasenia;
    }
}
