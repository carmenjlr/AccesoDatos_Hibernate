package Dao;

import Entidades.Ejemplar;
import Entidades.EstadoEjemplar;
import Entidades.Libro;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.List;

public class EjemplarDAOImpl implements EjemplarDAO {
    private EntityManagerFactory emf = Persistence.createEntityManagerFactory("biblioteca");

    @Override
    public Ejemplar getEjemplarById(int id) throws Exception{
        EntityManager em = emf.createEntityManager();
        try {
            return em.find(Ejemplar.class, id);

        } finally {
            em.close();
        }
    }

    @Override
    public List<Ejemplar> getEjemplaresDisponiblesByLibro(String isbn) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT e FROM Ejemplar e WHERE e.libro.isbn = :isbn AND e.estado = :estado",
                            Ejemplar.class)
                    .setParameter("isbn", isbn)
                    .setParameter("estado", EstadoEjemplar.Disponible)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public void updateEjemplar(Ejemplar ejemplar) throws Exception{
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(ejemplar);
            em.getTransaction().commit();

        }  finally {
            em.close();
        }
    }

    @Override
    public void saveEjemplar(Ejemplar ejemplar) throws Exception{
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(ejemplar);
            em.getTransaction().commit();

        }   finally {
            em.close();
        }
    }

    @Override
    public int calcularStockEjemplaresDisponibles (String isbn) throws Exception{
        EntityManager em = emf.createEntityManager();
        try {
            Long total = em.createQuery("SELECT COUNT (e) FROM Ejemplar e WHERE e.libro.isbn = :isbn AND e.estado = :estado",
                            Long.class) //Long porque COUNT siempre devuelve un LONG en vez de int
                    .setParameter("isbn", isbn)
                    .setParameter("estado", EstadoEjemplar.Disponible)
                    .getSingleResult();
            return total.intValue();

        }   finally {
            em.close();
        }

    }
}
