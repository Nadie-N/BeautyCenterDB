package Controlador;

import DAO.ServicioDAO;
import Modelo.Servicio;
import java.util.List;

public class ServicioController {

    private final ServicioDAO dao = new ServicioDAO();

    public boolean guardar(Servicio s) {
        return dao.insertar(s);
    }

    public boolean actualizar(Servicio s) {
        return dao.actualizar(s);
    }

    public boolean eliminar(int id) {
        return dao.eliminar(id);
    }

    public Servicio buscar(int id) {
        return dao.buscar(id);
    }

    public List<Servicio> listar() {
        return dao.listar();
    }
}
