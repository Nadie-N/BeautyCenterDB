package Controlador;

import DAO.UsuarioDAO;
import Modelo.Usuario;

public class LoginController {

    private final UsuarioDAO dao = new UsuarioDAO();

    public Usuario iniciarSesion(String usuario, String contrasena) {
        if (usuario == null || usuario.trim().isEmpty()
                || contrasena == null || contrasena.isEmpty()) {
            return null;
        }
        return dao.validarLogin(usuario.trim(), contrasena);
    }
}
