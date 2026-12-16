package modelo;

import conexion.conexionDB;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OfertaBD {

    // MÉTODO PARA CREAR UNA OFERTA
    public boolean insertar(Oferta oferta) {
        String sql = "INSERT INTO oferta(mensaje_oferta, fecha_oferta, estado_oferta, id_usuario, id_vivienda) VALUES (?, ?, ?, ?, ?)";
        
        try {
            Connection conn = conexionDB.conexion();
            PreparedStatement stmt = conn.prepareStatement(sql);
            
            stmt.setString(1, oferta.getMensajeOferta());
            stmt.setDate(2, new java.sql.Date(System.currentTimeMillis())); // Fecha actual
            stmt.setString(3, "Pendiente"); // Por defecto
            stmt.setInt(4, oferta.getIdUsuario());
            stmt.setInt(5, oferta.getIdVivienda());
            
            int filasAfectadas = stmt.executeUpdate();
            
            stmt.close();
            conn.close();
            
            return filasAfectadas > 0;
            
        } catch (SQLException e) {
            System.out.println("Error al insertar oferta: " + e.getMessage());
            return false;
        }
    }

    // MÉTODO PARA OBTENER LAS OFERTAS DE UNA VIVIENDA (PARA EL DUEÑO O ADMIN)
    public List<Oferta> obtenerOfertasPorVivienda(int idVivienda) {
        List<Oferta> lista = new ArrayList<>();
        // Hacemos JOIN con usuario para traer el nombre de quien oferta
        String sql = "SELECT o.id_oferta, o.mensaje_oferta, o.fecha_oferta, o.estado_oferta, o.id_usuario, o.id_vivienda, "
                   + "u.nombre, u.apellido "
                   + "FROM oferta o "
                   + "JOIN usuario u ON o.id_usuario = u.id_usuario "
                   + "WHERE o.id_vivienda = ? AND o.fecha_oferta >= DATE_SUB(CURDATE(), INTERVAL 30 DAY) "
                   + "ORDER BY o.fecha_oferta DESC";
        
        try {
            Connection conn = conexionDB.conexion();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, idVivienda);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Oferta of = new Oferta();
                of.setIdOferta(rs.getInt("id_oferta"));
                of.setMensajeOferta(rs.getString("mensaje_oferta"));
                of.setFechaOferta(rs.getDate("fecha_oferta"));
                of.setEstadoOferta(rs.getString("estado_oferta"));
                of.setIdUsuario(rs.getInt("id_usuario"));
                of.setIdVivienda(rs.getInt("id_vivienda"));
                
                String nombreCompleto = rs.getString("nombre") + " " + rs.getString("apellido");
                of.setNombreUsuario(nombreCompleto);
                
                lista.add(of);
            }
            
            rs.close();
            stmt.close();
            conn.close();
            
        } catch (SQLException e) {
            System.out.println("Error al listar ofertas de la vivienda: " + e.getMessage());
        }
        
        return lista;
    }

    // MÉTODO PARA CONTAR LAS OFERTAS DE UN USUARIO (Para Admin)
    public int contarOfertasPorUsuario(int idUsuario) {
        String sql = "SELECT COUNT(*) AS total FROM oferta WHERE id_usuario = ?";
        int total = 0;
        try {
            Connection conn = conexionDB.conexion();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, idUsuario);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                total = rs.getInt("total");
            }
            
            rs.close();
            stmt.close();
            conn.close();
        } catch (SQLException e) {
            System.out.println("Error al contar ofertas del usuario: " + e.getMessage());
        }
        return total;
    }

    // MÉTODO PARA OBTENER LAS OFERTAS REALIZADAS POR UN USUARIO (Arrendatario)
    public List<Oferta> obtenerOfertasRealizadas(int idUsuario) {
        List<Oferta> lista = new ArrayList<>();
        String sql = "SELECT * FROM oferta WHERE id_usuario = ? ORDER BY fecha_oferta DESC";
        try {
            Connection conn = conexionDB.conexion();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, idUsuario);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Oferta of = new Oferta();
                of.setIdOferta(rs.getInt("id_oferta"));
                of.setMensajeOferta(rs.getString("mensaje_oferta"));
                of.setFechaOferta(rs.getDate("fecha_oferta"));
                of.setEstadoOferta(rs.getString("estado_oferta"));
                of.setIdUsuario(rs.getInt("id_usuario"));
                of.setIdVivienda(rs.getInt("id_vivienda"));
                lista.add(of);
            }
            rs.close(); 
            stmt.close(); 
            conn.close();
        } catch (SQLException e) { 
            System.out.println("Error al obtener ofertas del arrendatario: " + e.getMessage());
        }
        return lista;
    }
}
