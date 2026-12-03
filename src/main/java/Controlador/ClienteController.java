package Controlador;

import DAO.ClienteDAO;
import Modelo.Cliente;
import java.util.List;

public class ClienteController {

    private final ClienteDAO dao = new ClienteDAO();

    public boolean guardar(Cliente c) {
        return dao.insertar(c);
    }

    public boolean actualizar(Cliente c) {
        return dao.actualizar(c);
    }

    public boolean eliminar(int id) {
        return dao.eliminar(id);
    }

    public Cliente buscar(int id) {
        return dao.buscar(id);
    }

    public List<Cliente> listar() {
        return dao.listar();
    }
}
