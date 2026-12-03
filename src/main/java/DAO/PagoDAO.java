package DAO;

import Conexion.ConexionDB;
import Modelo.Pago;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PagoDAO {

    public boolean insertar(Pago p) {
        String sql = "INSERT INTO Pagos (IdCita, Total, MetodoPago, Estado) VALUES (?,?,?,?)";
        try (Connection cn = ConexionDB.getConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, p.getIdCita());
            ps.setBigDecimal(2, p.getTotal());
            ps.setString(3, p.getMetodoPago());
            ps.setString(4, p.getEstado());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean actualizar(Pago p) {
        String sql = "UPDATE Pagos SET IdCita=?, Total=?, MetodoPago=?, Estado=? WHERE IdPago=?";
        try (Connection cn = ConexionDB.getConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, p.getIdCita());
            ps.setBigDecimal(2, p.getTotal());
            ps.setString(3, p.getMetodoPago());
            ps.setString(4, p.getEstado());
            ps.setInt(5, p.getIdPago());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean eliminar(int idPago) {
        String sql = "DELETE FROM Pagos WHERE IdPago=?";
        try (Connection cn = ConexionDB.getConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idPago);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Pago buscar(int idPago) {
        String sql = "SELECT * FROM Pagos WHERE IdPago=?";
        try (Connection cn = ConexionDB.getConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idPago);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapear(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Pago> listar() {
        List<Pago> lista = new ArrayList<>();
        String sql = "SELECT * FROM Pagos";
        try (Connection cn = ConexionDB.getConexion(); Statement st = cn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    private Pago mapear(ResultSet rs) throws SQLException {
        Pago p = new Pago();
        p.setIdPago(rs.getInt("IdPago"));
        p.setIdCita(rs.getInt("IdCita"));
        p.setFechaPago(rs.getTimestamp("FechaPago"));
        p.setTotal(rs.getBigDecimal("Total"));
        p.setMetodoPago(rs.getString("MetodoPago"));
        p.setEstado(rs.getString("Estado"));
        return p;
    }
}
