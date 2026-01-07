package Dao;

import Entidades.Ejemplar;
import Entidades.Prestamo;
import Entidades.Usuario;

import java.sql.SQLException;
import java.util.List;

public interface PrestamoDAO {

    void savePrestamo(Prestamo prestamo) throws Exception;
    void updatePrestamo(Prestamo prestamo) throws Exception;
    List<Prestamo> getPrestamoActivosByUsuario(String dni) throws Exception;
    Prestamo getPrestamoByIdConEjemplar(int idPrestamo) throws Exception;
    List<Prestamo> getAllPrestamo() throws Exception;

}
