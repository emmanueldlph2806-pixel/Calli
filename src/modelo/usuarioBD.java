/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import conexion.conexionDB;
import java.sql.*;
import java.util.List;
import java.util.ArrayList;

public class usuarioBD {
    
    // MÉTODO PARA REGISTRAR EN LA BASE DE DATOS
    public boolean insertar(usuario usuario) {
        String sql_query = "INSERT INTO usuario(nombre, apellido, correo, telefono, rol_usuario, identificacion, contrasenia) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try {
            Connection conn = conexionDB.conexion();
            PreparedStatement stmt = conn.prepareStatement(sql_query);
            
            stmt.setString(1, usuario.getNombre());
            stmt.setString(2, usuario.getApellido());
            stmt.setString(3, usuario.getCorreo());
            stmt.setString(4, usuario.getTelefono());
            stmt.setString(5, usuario.getTipo_usuario());
            stmt.setString(6, usuario.getIdentificacion());
            stmt.setString(7, usuario.getContrasenia());
            
            stmt.executeUpdate();
            
            stmt.close();
            conn.close();
            
            return true;
            
        } catch (SQLException e) {
            System.out.println("Error al insertar: " + e.getMessage());
            return false;
        }
    }
    
    // MÉTODO PARA VALIDAR EL INICIO DE SESIÓN
    public usuario validarLogin(String correo, String contrasenia) {
        usuario user = null;
        String sql_query = "SELECT * FROM usuario WHERE correo = ? AND contrasenia = ?";
        
        try {
            Connection conn = conexionDB.conexion();
            PreparedStatement stmt = conn.prepareStatement(sql_query);
            stmt.setString(1, correo);
            stmt.setString(2, contrasenia);
            
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                user = new usuario(
                    rs.getInt("id_usuario"),
                    rs.getString("nombre"),
                    rs.getString("apellido"),
                    rs.getString("correo"),
                    rs.getString("telefono"),
                    rs.getString("rol_usuario"),
                    rs.getString("identificacion"),
                    rs.getString("contrasenia")
                );
            }
            
            rs.close();
            stmt.close();
            conn.close();
        } catch (SQLException e) {
            System.out.println("Error en login: " + e.getMessage());
        }
        
        return user;
    }
    
    // MÉTODO PARA CONSULTAR TODOS LOS USUARIOS
    public List<usuario> consultarUsuarios() {
        List<usuario> listaUsuarios = new ArrayList<>();
        
        String query_sql = "SELECT * FROM usuario";
        
        try {
            Connection conn = conexionDB.conexion();     
            PreparedStatement stmt = conn.prepareStatement(query_sql);
            ResultSet result = stmt.executeQuery();
            
            while (result.next()) {
                usuario u = new usuario(
                    result.getInt("id_usuario"),
                    result.getString("nombre"),
                    result.getString("apellido"),
                    result.getString("correo"),
                    result.getString("telefono"),
                    result.getString("rol_usuario"),
                    result.getString("identificacion"),
                    result.getString("contrasenia")
                );
                listaUsuarios.add(u);
            }
            
            result.close();
            stmt.close();
            conn.close();
            
        } catch (SQLException e) {
            System.out.println("Error de consulta: " + e.getMessage());
        }
        
        return listaUsuarios;
    }
    
    // MÉTODO PARA ACTUALIZAR DATOS DEL USUARIO
    public boolean actualizarUsuario(usuario u) {
        String sql = "UPDATE usuario SET nombre = ?, apellido = ?, correo = ?, telefono = ? WHERE id_usuario = ?";
        try {
            Connection conn = conexionDB.conexion();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getApellido());
            ps.setString(3, u.getCorreo());
            ps.setString(4, u.getTelefono());
            ps.setInt(5, u.getId());
            
            ps.executeUpdate();
            
            ps.close();
            conn.close();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al actualizar usuario: " + e.getMessage());
            return false;
        }
    }
    
    // MÉTODO PARA ELIMINAR USUARIO
    public boolean eliminarUsuario(int idUsuario) {
        String sql = "DELETE FROM usuario WHERE id_usuario = ?";
        try {
            Connection conn = conexionDB.conexion();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, idUsuario);
            ps.executeUpdate();
            
            ps.close();
            conn.close();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al eliminar usuario: " + e.getMessage());
            return false;
        }
    }
    
    // MÉTODO PARA CONSULTAR UN USUARIO POR SU ID (Para mostrar contacto del arrendador)
    public usuario obtenerUsuarioPorId(int idUsuario) {
        usuario user = null;
        String sql = "SELECT * FROM usuario WHERE id_usuario = ?";
        try {
            Connection conn = conexionDB.conexion();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, idUsuario);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                user = new usuario(
                    rs.getInt("id_usuario"),
                    rs.getString("nombre"),
                    rs.getString("apellido"),
                    rs.getString("correo"),
                    rs.getString("telefono"),
                    rs.getString("rol_usuario"),
                    rs.getString("identificacion"),
                    rs.getString("contrasenia")
                );
            }
            rs.close();
            stmt.close();
            conn.close();
        } catch (SQLException e) {
            System.out.println("Error al obtener usuario: " + e.getMessage());
        }
        return user;
    }
}