package Dao;

import Entidades.Libro;

import java.sql.SQLException;
import java.util.List;

public interface LibroDAO {

    void saveLibro(Libro libro) throws Exception;
    Libro getLibroByIsbn(String isbn)  throws Exception;
    List<Libro> getAllLibros() throws Exception;

}
