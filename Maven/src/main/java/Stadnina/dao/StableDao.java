package Stadnina.dao;

import Stadnina.entity.Stable;
import Stadnina.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class StableDao {
    public void save(Stable stable) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.save(stable);
            tx.commit();
        }
    }

    public Stable get(long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Stable.class, id);
        }
    }

    public List<Stable> getAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Stable", Stable.class).list();
        }
    }

    public void update(Stable stable) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.update(stable);
            tx.commit();
        }
    }

    public void delete(Stable stable) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.delete(stable);
            tx.commit();
        }
    }

    public List<Stable> getAllSortedByHorseCountDesc() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select s from Stable s left join s.horseList h group by s.id order by count(h) desc",
                    Stable.class
            ).list();
        }
    }

    public Stable getStableWithHorses(long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "select distinct s from Stable s left join fetch s.horseList where s.id = :id",
                            Stable.class
                    )
                    .setParameter("id", id)
                    .uniqueResult();
        }
    }
}
