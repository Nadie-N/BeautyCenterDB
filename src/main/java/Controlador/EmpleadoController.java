package Controlador;

import DAO.EmpleadoDAO;
import Modelo.Empleado;
import java.util.List;

public class EmpleadoController {

    private final EmpleadoDAO dao = new EmpleadoDAO();

    public boolean guardar(Empleado e) {
        return dao.insertar(e);
    }

    public boolean actualizar(Empleado e) {
        return dao.actualizar(e);
    }

    public boolean eliminar(int id) {
        return dao.eliminar(id);
    }

    public Empleado buscar(int id) {
        return dao.buscar(id);
    }

    public List<Empleado> listar() {
        return dao.listar();
    }
}
