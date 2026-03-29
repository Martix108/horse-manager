package Stadnina.dao;

import Stadnina.HorseCondition;
import Stadnina.entity.Horse;
import Stadnina.entity.Rating;
import Stadnina.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import javax.persistence.criteria.*;
import java.util.List;

public class HorseDao {
    public void save(Horse horse) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.save(horse);
            tx.commit();
        }
    }

    public Horse get(long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Horse.class, id);
        }
    }

    public List<Horse> getAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Horse", Horse.class).list();
        }
    }

    public void update(Horse horse) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.update(horse);
            tx.commit();
        }
    }

    public void delete(Horse horse) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.delete(horse);
            tx.commit();
        }
    }

    public List<Horse> getAllForStable(long stableId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "from Horse h where h.stable.id = :id", Horse.class
            ).setParameter("id", stableId).list();
        }
    }

    public List<Horse> search(Long stableId, String fragment, HorseCondition cond) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "from Horse h where h.stable.id = :sid";

            if (fragment != null && !fragment.isEmpty()) {
                hql += " and (lower(h.name) like :frag or lower(h.breed) like :frag)";
            }
            if (cond != null) {
                hql += " and h.condition = :cond";
            }

            var q = session.createQuery(hql, Horse.class);
            q.setParameter("sid", stableId);

            if (fragment != null && !fragment.isEmpty()) {
                q.setParameter("frag", "%" + fragment.toLowerCase() + "%");
            }
            if (cond != null) {
                q.setParameter("cond", cond);
            }
            return q.list();
        }
    }

    public List<Object[]> getRatingStatsForStable(long stableId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<Object[]> cq = cb.createQuery(Object[].class);
            Root<Horse> horse = cq.from(Horse.class);
            Join<Horse, Rating> ratings = horse.join("ratings", JoinType.LEFT);

            cq.multiselect(
                            horse.get("id"),
                            horse.get("name"),
                            cb.count(ratings.get("score")),
                            cb.coalesce(cb.avg(ratings.get("score")), 0.0)
                    )
                    .where(cb.equal(horse.get("stable").get("id"), stableId))
                    .groupBy(horse.get("name"), horse.get("id"));

            return session.createQuery(cq).getResultList();
        }
    }

    public List<Horse> getAllForStableWithRatings(long stableId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "select distinct h from Horse h left join fetch h.ratings where h.stable.id = :id",
                            Horse.class)
                    .setParameter("id", stableId)
                    .list();
        }
    }
}
