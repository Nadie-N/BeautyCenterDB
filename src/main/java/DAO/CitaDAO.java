package DAO;

import Conexion.ConexionDB;
import Modelo.Cita;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CitaDAO {

    public boolean insertar(Cita c) {
        String sql = "INSERT INTO Citas (IdCliente, IdEmpleado, FechaCita, HoraCita, Estado, Observaciones) VALUES (?,?,?,?,?,?)";
        try (Connection cn = ConexionDB.getConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, c.getIdCliente());
            ps.setInt(2, c.getIdEmpleado());
            ps.setDate(3, new java.sql.Date(c.getFechaCita().getTime()));
            ps.setTime(4, Time.valueOf(c.getHoraCita()));
            ps.setString(5, c.getEstado());
            ps.setString(6, c.getObservaciones());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean actualizar(Cita c) {
        String sql = "UPDATE Citas SET IdCliente=?, IdEmpleado=?, FechaCita=?, HoraCita=?, Estado=?, Observaciones=? WHERE IdCita=?";
        try (Connection cn = ConexionDB.getConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, c.getIdCliente());
            ps.setInt(2, c.getIdEmpleado());
            ps.setDate(3, new java.sql.Date(c.getFechaCita().getTime()));
            ps.setTime(4, Time.valueOf(c.getHoraCita()));
            ps.setString(5, c.getEstado());
            ps.setString(6, c.getObservaciones());
            ps.setInt(7, c.getIdCita());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean eliminar(int idCita) {
        String sql = "DELETE FROM Citas WHERE IdCita=?";
        try (Connection cn = ConexionDB.getConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idCita);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Cita buscar(int idCita) {
        String sql = "SELECT * FROM Citas WHERE IdCita=?";
        try (Connection cn = ConexionDB.getConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idCita);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapear(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Cita> listar() {
        List<Cita> lista = new ArrayList<>();
        String sql = "SELECT * FROM Citas";
        try (Connection cn = ConexionDB.getConexion(); Statement st = cn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    private Cita mapear(ResultSet rs) throws SQLException {
        Cita c = new Cita();
        c.setIdCita(rs.getInt("IdCita"));
        c.setIdCliente(rs.getInt("IdCliente"));
        c.setIdEmpleado(rs.getInt("IdEmpleado"));
        c.setFechaCita(rs.getDate("FechaCita"));
        c.setHoraCita(rs.getTime("HoraCita").toString());
        c.setEstado(rs.getString("Estado"));
        c.setObservaciones(rs.getString("Observaciones"));
        return c;
    }
}
