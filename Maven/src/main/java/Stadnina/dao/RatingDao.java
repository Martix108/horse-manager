package Stadnina.dao;

import Stadnina.entity.Rating;
import Stadnina.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class RatingDao {

    public void save(Rating rating) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.save(rating);
            tx.commit();
        }
    }

    public Rating get(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Rating.class, id);
        }
    }

    public List<Rating> getAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Rating", Rating.class).list();
        }
    }

    public void update(Rating rating) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.update(rating);
            tx.commit();
        }
    }

    public void delete(Rating rating) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.delete(rating);
            tx.commit();
        }
    }

    public List<Rating> getAllForHorse(Long horseId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "from Rating r where r.horse.id = :id",
                            Rating.class
                    ).setParameter("id", horseId)
                    .list();
        }
    }
}