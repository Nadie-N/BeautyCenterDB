package Controlador;

import DAO.PagoDAO;
import Modelo.Pago;
import java.util.List;

public class PagoController {

    private final PagoDAO dao = new PagoDAO();

    public boolean guardar(Pago p) {
        return dao.insertar(p);
    }

    public boolean actualizar(Pago p) {
        return dao.actualizar(p);
    }

    public boolean eliminar(int id) {
        return dao.eliminar(id);
    }

    public Pago buscar(int id) {
        return dao.buscar(id);
    }

    public List<Pago> listar() {
        return dao.listar();
    }
}
