package Dao;

import Entidades.Usuario;

import java.sql.SQLException;
import java.util.List;

public interface UsuarioDAO {

    void saveUsuario(Usuario usuario) throws Exception;
    Usuario getUsuarioByDNI(String dni) throws Exception;
    void updateUsuario(Usuario usuario) throws Exception;

}
