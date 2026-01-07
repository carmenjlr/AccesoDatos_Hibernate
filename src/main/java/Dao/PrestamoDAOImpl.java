package Dao;

import Entidades.Prestamo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.List;

public class PrestamoDAOImpl implements PrestamoDAO {

    private EntityManagerFactory emf = Persistence.createEntityManagerFactory("biblioteca");

    @Override
    public void savePrestamo(Prestamo prestamo) throws Exception {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(prestamo);
            em.getTransaction().commit();

        }  catch (Exception ex) {
            em.getTransaction().rollback();

        }  finally {
            em.close();
        }

    }

    public void updatePrestamo(Prestamo prestamo) throws Exception {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(prestamo);
            em.getTransaction().commit();

        } finally {
            em.close();
        }
    }

    @Override
    public List<Prestamo> getPrestamoActivosByUsuario(String dni) throws Exception{
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT p FROM Prestamo p JOIN FETCH p.ejemplar e JOIN FETCH e.libro JOIN p.usuario u WHERE u.dni = :dni AND p.fechaDevolucion IS NULL", //join fetch de Chat
                            Prestamo.class)
                    .setParameter("dni", dni)
                    .getResultList();

        }   finally {
            em.close();
        }

    }

    @Override
    public Prestamo getPrestamoByIdConEjemplar(int idPrestamo) throws Exception {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT p FROM Prestamo p JOIN FETCH p.ejemplar e JOIN FETCH e.libro JOIN FETCH p.usuario WHERE p.id = :id", Prestamo.class) //join fetch de Chat
                    .setParameter("id", idPrestamo)
                    .getSingleResult();

        }  finally {
            em.close();
        }
    }

    @Override
    public List<Prestamo> getAllPrestamo() throws Exception {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("FROM Prestamo", Prestamo.class).getResultList();

        }   finally {
            em.close();
        }

    }
}

