package com.ewallet.service;

import com.ewallet.model.Compte;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.NoResultException;
import javax.persistence.Persistence;
import javax.persistence.TypedQuery;
import java.util.List;

/**
 * Couche SERVICE : logique metier du portefeuille.
 * Utilise JPA/Hibernate pour persister les comptes en base H2.
 * Operations : lister, consulter, creer, crediter (recharge), debiter (paiement),
 * virement (transfert), supprimer.
 */
public class CompteService {

    private static final String PU = "ewallet-pu"; // nom de l'unite de persistence dans persistence.xml
    private EntityManagerFactory emf;

    public CompteService() {
        emf = Persistence.createEntityManagerFactory(PU);
    }

    private EntityManager em() {
        return emf.createEntityManager();
    }

    /** Liste tous les comptes */
    public List<Compte> listAll() {
        EntityManager em = em();
        try {
            TypedQuery<Compte> q = em.createQuery("SELECT c FROM Compte c", Compte.class);
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    /** Cherche un compte par son id */
    public Compte find(Long id) {
        EntityManager em = em();
        try {
            return em.find(Compte.class, id);
        } finally {
            em.close();
        }
    }

    /** Cree un nouveau compte */
    public Compte create(Compte compte) {
        EntityManager em = em();
        try {
            em.getTransaction().begin();
            em.persist(compte);
            em.getTransaction().commit();
            return compte;
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    /** Credite un compte (rechargement) */
    public Compte crediter(Long id, double montant) {
        EntityManager em = em();
        try {
            Compte c = em.find(Compte.class, id);
            if (c == null) {
                return null;
            }
            em.getTransaction().begin();
            c.setSolde(c.getSolde() + montant);
            em.getTransaction().commit();
            return c;
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    /** Debite un compte (paiement) - refuse si solde insuffisant */
    public Compte debiter(Long id, double montant) {
        EntityManager em = em();
        try {
            Compte c = em.find(Compte.class, id);
            if (c == null || c.getSolde() < montant) {
                return null;
            }
            em.getTransaction().begin();
            c.setSolde(c.getSolde() - montant);
            em.getTransaction().commit();
            return c;
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    /** Virement d'un compte vers un autre (transfert entre utilisateurs) */
    public boolean virement(Long sourceId, Long destId, double montant) {
        if (sourceId.equals(destId) || montant <= 0) {
            return false;
        }
        EntityManager em = em();
        try {
            Compte source = em.find(Compte.class, sourceId);
            Compte dest = em.find(Compte.class, destId);
            if (source == null || dest == null || source.getSolde() < montant) {
                return false;
            }
            em.getTransaction().begin();
            source.setSolde(source.getSolde() - montant);
            dest.setSolde(dest.getSolde() + montant);
            em.getTransaction().commit();
            return true;
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    /** Supprime un compte */
    public boolean delete(Long id) {
        EntityManager em = em();
        try {
            Compte c = em.find(Compte.class, id);
            if (c == null) {
                return false;
            }
            em.getTransaction().begin();
            em.remove(c);
            em.getTransaction().commit();
            return true;
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void close() {
        if (emf != null) {
            emf.close();
        }
    }
}
