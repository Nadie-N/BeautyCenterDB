package DAO;

import Conexion.ConexionDB;
import Modelo.DetalleCita;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DetalleCitaDAO {

    public boolean insertar(DetalleCita d) {
        String sql = "INSERT INTO DetalleCita (IdCita, IdServicio, Precio, Cantidad) VALUES (?,?,?,?)";
        try (Connection cn = ConexionDB.getConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, d.getIdCita());
            ps.setInt(2, d.getIdServicio());
            ps.setBigDecimal(3, d.getPrecio());
            ps.setInt(4, d.getCantidad());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean actualizar(DetalleCita d) {
        String sql = "UPDATE DetalleCita SET IdCita=?, IdServicio=?, Precio=?, Cantidad=? WHERE IdDetalle=?";
        try (Connection cn = ConexionDB.getConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, d.getIdCita());
            ps.setInt(2, d.getIdServicio());
            ps.setBigDecimal(3, d.getPrecio());
            ps.setInt(4, d.getCantidad());
            ps.setInt(5, d.getIdDetalle());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean eliminar(int idDetalle) {
        String sql = "DELETE FROM DetalleCita WHERE IdDetalle=?";
        try (Connection cn = ConexionDB.getConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idDetalle);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<DetalleCita> listarPorCita(int idCita) {
        List<DetalleCita> lista = new ArrayList<>();
        String sql = "SELECT * FROM DetalleCita WHERE IdCita=?";
        try (Connection cn = ConexionDB.getConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idCita);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    private DetalleCita mapear(ResultSet rs) throws SQLException {
        DetalleCita d = new DetalleCita();
        d.setIdDetalle(rs.getInt("IdDetalle"));
        d.setIdCita(rs.getInt("IdCita"));
        d.setIdServicio(rs.getInt("IdServicio"));
        d.setPrecio(rs.getBigDecimal("Precio"));
        d.setCantidad(rs.getInt("Cantidad"));
        return d;
    }
}
