package Dao;

import Entidades.Libro;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.sql.SQLException;
import java.util.List;

public class LibroDAOImpl implements LibroDAO {

    private EntityManagerFactory emf = Persistence.createEntityManagerFactory("biblioteca");

    @Override
    public void saveLibro(Libro libro) throws Exception {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(libro);
            em.getTransaction().commit();

        } catch (Exception ex) {
            em.getTransaction().rollback();

        }  finally {
            em.close();
        }
    }

    @Override
    public Libro getLibroByIsbn(String isbn) throws Exception {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Libro libro = em.find(Libro.class, isbn);
            em.getTransaction().commit();
            return libro;

        }   finally {
            em.close();
        }

    }

    @Override
    public List<Libro> getAllLibros() throws Exception {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            List<Libro> libros = em.createQuery("FROM Libro", Libro.class).getResultList();
            return libros;

        }    finally {
            em.close();
        }

    }

}
