package com.tecnoservicio.repository;
import com.tecnoservicio.config.HibernateUtil;
import org.hibernate.query.Query;
import java.util.*;

public class Repository<T> {
    private final Class<T> type;
    public Repository(Class<T> type) { this.type=type; }
    public void create(T entity) { HibernateUtil.tx(s -> { s.persist(entity); return null; }); }
    public void update(T entity) { HibernateUtil.tx(s -> { s.merge(entity); return null; }); }
    public void delete(Long id) {
        HibernateUtil.tx(s -> { T entity=s.find(type,id); if(entity==null) throw new IllegalArgumentException("El registro ya no existe."); s.remove(entity); return null; });
    }
    public List<T> search(String hql, Map<String,Object> params) {
        return HibernateUtil.tx(s -> { Query<T> q=s.createQuery(hql,type); params.forEach((k,v)->q.setParameter(k,v)); return q.getResultList(); });
    }
}
