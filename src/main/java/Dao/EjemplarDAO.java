package Dao;

import Entidades.Ejemplar;
import Entidades.Libro;
import Entidades.Prestamo;

import java.util.List;

public interface EjemplarDAO {

    Ejemplar getEjemplarById(int id) throws Exception;
    List<Ejemplar> getEjemplaresDisponiblesByLibro(String isbn);
    void updateEjemplar(Ejemplar ejemplar) throws Exception;
    void saveEjemplar(Ejemplar ejemplar) throws Exception;
    int calcularStockEjemplaresDisponibles (String isbn) throws Exception;

}
