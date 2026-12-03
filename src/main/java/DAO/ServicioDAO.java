package DAO;

import Conexion.ConexionDB;
import Modelo.Servicio;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServicioDAO {

    public boolean insertar(Servicio s) {
        String sql = "INSERT INTO Servicios (NombreServicio, Descripcion, Precio, Duracion, Estado) VALUES (?,?,?,?,?)";
        try (Connection cn = ConexionDB.getConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, s.getNombreServicio());
            ps.setString(2, s.getDescripcion());
            ps.setBigDecimal(3, s.getPrecio());
            ps.setInt(4, s.getDuracion());
            ps.setBoolean(5, s.isEstado());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean actualizar(Servicio s) {
        String sql = "UPDATE Servicios SET NombreServicio=?, Descripcion=?, Precio=?, Duracion=?, Estado=? WHERE IdServicio=?";
        try (Connection cn = ConexionDB.getConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, s.getNombreServicio());
            ps.setString(2, s.getDescripcion());
            ps.setBigDecimal(3, s.getPrecio());
            ps.setInt(4, s.getDuracion());
            ps.setBoolean(5, s.isEstado());
            ps.setInt(6, s.getIdServicio());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean eliminar(int idServicio) {
        String sql = "UPDATE Servicios SET Estado=0 WHERE IdServicio=?";
        try (Connection cn = ConexionDB.getConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idServicio);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Servicio buscar(int idServicio) {
        String sql = "SELECT * FROM Servicios WHERE IdServicio=?";
        try (Connection cn = ConexionDB.getConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idServicio);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapear(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Servicio> listar() {
        List<Servicio> lista = new ArrayList<>();
        String sql = "SELECT * FROM Servicios WHERE Estado=1";
        try (Connection cn = ConexionDB.getConexion(); Statement st = cn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    private Servicio mapear(ResultSet rs) throws SQLException {
        Servicio s = new Servicio();
        s.setIdServicio(rs.getInt("IdServicio"));
        s.setNombreServicio(rs.getString("NombreServicio"));
        s.setDescripcion(rs.getString("Descripcion"));
        s.setPrecio(rs.getBigDecimal("Precio"));
        s.setDuracion(rs.getInt("Duracion"));
        s.setEstado(rs.getBoolean("Estado"));
        return s;
    }
}
