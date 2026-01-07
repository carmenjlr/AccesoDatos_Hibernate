package Dao;

import Entidades.Usuario;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.PersistenceContext;

import java.util.List;

public class UsuarioDAOImpl implements UsuarioDAO {
    private EntityManagerFactory emf = Persistence.createEntityManagerFactory("biblioteca");

    @Override
    public void saveUsuario(Usuario usuario) throws Exception{
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(usuario);
            em.getTransaction().commit();

        }  catch (Exception e) {
            em.getTransaction().rollback();

        } finally {
            em.close();
        }
    }

    @Override
    public Usuario getUsuarioByDNI(String dni) throws Exception {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT u FROM Usuario u WHERE u.dni = :dni ", Usuario.class)
                    .setParameter("dni", dni)
                    .getSingleResult();

        } catch (Exception e) {
            return null;

        }finally {
            em.close();
        }
    }

    @Override
    public void updateUsuario(Usuario usuario) throws Exception {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(usuario);
            em.getTransaction().commit();

        }   catch (Exception e) {
            em.getTransaction().rollback();

        }  finally {
            em.close();
        }
    }


}
