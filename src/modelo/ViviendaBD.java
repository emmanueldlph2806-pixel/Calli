/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;
import conexion.conexionDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
public class ViviendaBD {
    
    public List<Vivienda> listarViviendas(String filtroTipo) {
        return listarViviendas(filtroTipo, -1, "");
    }

    public List<Vivienda> listarViviendas(String filtroTipo, int idUsuarioFiltro) {
        return listarViviendas(filtroTipo, idUsuarioFiltro, "");
    }

    public List<Vivienda> listarViviendas(String filtroTipo, int idUsuarioFiltro, String terminoBusqueda) {
        List<Vivienda> lista = new ArrayList<>();
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        String sql = "SELECT v.id_vivienda, v.direccion, v.colonia, v.codigo_postal, v.precio, v.metros_cuadrados, "
                   + "v.habitaciones, v.banios, v.descripcion, v.id_usuario, "
                   + "v.id_tipo_publicacion, t.descripcion AS tipo_desc, v.tipo_propiedad "
                   + "FROM vivienda v "
                   + "INNER JOIN tipo_publicacion t ON v.id_tipo_publicacion = t.id_tipo_publicacion ";

        boolean hasWhere = false;
        if (!filtroTipo.equalsIgnoreCase("Todas")) {
            sql += "WHERE t.descripcion = ? ";
            hasWhere = true;
        }

        if (idUsuarioFiltro > 0) {
            sql += (hasWhere ? "AND " : "WHERE ") + "v.id_usuario = ? ";
            hasWhere = true;
        }
        
        if (terminoBusqueda != null && !terminoBusqueda.trim().isEmpty()) {
            sql += (hasWhere ? "AND " : "WHERE ") + "v.direccion LIKE ? ";
        }

        try {
            con = conexionDB.conexion();
            ps = con.prepareStatement(sql);

            int paramIndex = 1;
            if (!filtroTipo.equalsIgnoreCase("Todas")) {
                ps.setString(paramIndex++, filtroTipo);
            }
            
            if (idUsuarioFiltro > 0) {
                ps.setInt(paramIndex++, idUsuarioFiltro);
            }
            
            if (terminoBusqueda != null && !terminoBusqueda.trim().isEmpty()) {
                ps.setString(paramIndex++, "%" + terminoBusqueda.trim() + "%");
            }

            rs = ps.executeQuery();

            while (rs.next()) {
                Vivienda v = new Vivienda();
                v.setIdVivienda(rs.getInt("id_vivienda"));
                v.setDireccion(rs.getString("direccion"));
                v.setColonia(rs.getString("colonia"));
                v.setCodigoPostal(rs.getString("codigo_postal"));
                v.setPrecio(rs.getDouble("precio"));
                v.setMetrosCuadrados(rs.getDouble("metros_cuadrados"));
                v.setHabitaciones(rs.getInt("habitaciones"));
                v.setBanios(rs.getInt("banios"));
                v.setDescripcion(rs.getString("descripcion"));
                v.setIdUsuario(rs.getInt("id_usuario"));
                v.setIdTipoPublicacion(rs.getInt("id_tipo_publicacion"));
                v.setTipoPublicacionDesc(rs.getString("tipo_desc"));
                v.setTipoPropiedad(rs.getString("tipo_propiedad"));

                lista.add(v);
            }
        } catch (SQLException e) {
            System.err.println("Error en listarViviendas: " + e.getMessage());
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
                if (con != null) con.close();
            } catch (SQLException e) {
                System.err.println("Error al cerrar conexiones: " + e.getMessage());
            }
        }
        return lista;
    }

    public int insertarVivienda(Vivienda v) {
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        int idGenerado = -1;

        String sql = "INSERT INTO vivienda (direccion, colonia, codigo_postal, precio, metros_cuadrados, habitaciones, banios, descripcion, id_usuario, id_tipo_publicacion, tipo_propiedad) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try {
            con = conexionDB.conexion();
            ps = con.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, v.getDireccion());
            ps.setString(2, v.getColonia());
            ps.setString(3, v.getCodigoPostal());
            ps.setDouble(4, v.getPrecio());
            ps.setDouble(5, v.getMetrosCuadrados());
            ps.setInt(6, v.getHabitaciones());
            ps.setInt(7, v.getBanios());
            ps.setString(8, v.getDescripcion());
            ps.setInt(9, v.getIdUsuario());
            ps.setInt(10, v.getIdTipoPublicacion());
            ps.setString(11, v.getTipoPropiedad());

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas > 0) {
                rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    idGenerado = rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar vivienda: " + e.getMessage());
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
                if (con != null) con.close();
            } catch (SQLException e) {
                System.err.println("Error al cerrar conexiones: " + e.getMessage());
            }
        }
        return idGenerado;
    }

    public boolean actualizarVivienda(Vivienda v) {
        Connection con = null;
        PreparedStatement ps = null;
        String sql = "UPDATE vivienda SET direccion=?, colonia=?, codigo_postal=?, precio=?, metros_cuadrados=?, habitaciones=?, banios=?, descripcion=?, tipo_propiedad=? WHERE id_vivienda=?";
        try {
            con = conexionDB.conexion();
            ps = con.prepareStatement(sql);
            ps.setString(1, v.getDireccion());
            ps.setString(2, v.getColonia());
            ps.setString(3, v.getCodigoPostal());
            ps.setDouble(4, v.getPrecio());
            ps.setDouble(5, v.getMetrosCuadrados());
            ps.setInt(6, v.getHabitaciones());
            ps.setInt(7, v.getBanios());
            ps.setString(8, v.getDescripcion());
            ps.setString(9, v.getTipoPropiedad());
            ps.setInt(10, v.getIdVivienda());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al actualizar vivienda: " + e.getMessage());
            return false;
        } finally {
            try {
                if (ps != null) ps.close();
                if (con != null) con.close();
            } catch (SQLException e) {
                System.err.println("Error al cerrar: " + e.getMessage());
            }
        }
    }

    public boolean eliminarVivienda(int idVivienda) {
        Connection con = null;
        PreparedStatement ps = null;
        String sql = "DELETE FROM vivienda WHERE id_vivienda=?";
        try {
            con = conexionDB.conexion();
            ps = con.prepareStatement(sql);
            ps.setInt(1, idVivienda);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al eliminar vivienda: " + e.getMessage());
            return false;
        } finally {
            try {
                if (ps != null) ps.close();
                if (con != null) con.close();
            } catch (SQLException e) {
                System.err.println("Error al cerrar: " + e.getMessage());
            }
        }
    }
}
