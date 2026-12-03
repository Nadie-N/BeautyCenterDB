package Controlador;

import DAO.CitaDAO;
import DAO.DetalleCitaDAO;
import Modelo.Cita;
import Modelo.DetalleCita;
import java.util.List;

public class CitaController {

    private final CitaDAO citaDAO = new CitaDAO();
    private final DetalleCitaDAO detalleDAO = new DetalleCitaDAO();

    public boolean guardar(Cita c) {
        return citaDAO.insertar(c);
    }

    public boolean actualizar(Cita c) {
        return citaDAO.actualizar(c);
    }

    public boolean eliminar(int id) {
        return citaDAO.eliminar(id);
    }

    public Cita buscar(int id) {
        return citaDAO.buscar(id);
    }

    public List<Cita> listar() {
        return citaDAO.listar();
    }

    public boolean agregarDetalle(DetalleCita d) {
        return detalleDAO.insertar(d);
    }

    public boolean actualizarDetalle(DetalleCita d) {
        return detalleDAO.actualizar(d);
    }

    public boolean eliminarDetalle(int idDetalle) {
        return detalleDAO.eliminar(idDetalle);
    }

    public List<DetalleCita> listarDetalles(int idCita) {
        return detalleDAO.listarPorCita(idCita);
    }
}
