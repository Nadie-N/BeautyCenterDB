package DAO;

import Conexion.ConexionDB;
import Modelo.Empleado;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmpleadoDAO {

    public boolean insertar(Empleado e) {
        String sql = "INSERT INTO Empleados (Nombre, Apellido, Telefono, Correo, Cargo, Salario, FechaContratacio, Estado) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection cn = ConexionDB.getConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, e.getNombre());
            ps.setString(2, e.getApellido());
            ps.setString(3, e.getTelefono());
            ps.setString(4, e.getCorreo());
            ps.setString(5, e.getCargo());
            ps.setBigDecimal(6, e.getSalario());
            ps.setDate(7, new java.sql.Date(e.getFechaContratacion().getTime()));
            ps.setBoolean(8, e.isEstado());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public boolean actualizar(Empleado e) {
        String sql = "UPDATE Empleados SET Nombre=?, Apellido=?, Telefono=?, Correo=?, Cargo=?, Salario=?, FechaContratacio=?, Estado=? WHERE IdEmpleado=?";
        try (Connection cn = ConexionDB.getConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, e.getNombre());
            ps.setString(2, e.getApellido());
            ps.setString(3, e.getTelefono());
            ps.setString(4, e.getCorreo());
            ps.setString(5, e.getCargo());
            ps.setBigDecimal(6, e.getSalario());
            ps.setDate(7, new java.sql.Date(e.getFechaContratacion().getTime()));
            ps.setBoolean(8, e.isEstado());
            ps.setInt(9, e.getIdEmpleado());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public boolean eliminar(int idEmpleado) {
        String sql = "UPDATE Empleados SET Estado=0 WHERE IdEmpleado=?";
        try (Connection cn = ConexionDB.getConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idEmpleado);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public Empleado buscar(int idEmpleado) {
        String sql = "SELECT * FROM Empleados WHERE IdEmpleado=?";
        try (Connection cn = ConexionDB.getConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idEmpleado);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapear(rs);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return null;
    }

    public List<Empleado> listar() {
        List<Empleado> lista = new ArrayList<>();
        String sql = "SELECT * FROM Empleados WHERE Estado=1";
        try (Connection cn = ConexionDB.getConexion(); Statement st = cn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return lista;
    }

    private Empleado mapear(ResultSet rs) throws SQLException {
        Empleado e = new Empleado();
        e.setIdEmpleado(rs.getInt("IdEmpleado"));
        e.setNombre(rs.getString("Nombre"));
        e.setApellido(rs.getString("Apellido"));
        e.setTelefono(rs.getString("Telefono"));
        e.setCorreo(rs.getString("Correo"));
        e.setCargo(rs.getString("Cargo"));
        e.setSalario(rs.getBigDecimal("Salario"));
        e.setFechaContratacion(rs.getDate("FechaContratacio"));
        e.setEstado(rs.getBoolean("Estado"));
        return e;
    }
}
