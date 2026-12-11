package org.example.Repository;

import org.example.Models.Mascota;
import org.example.Models.Visita;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

public class VisitaRepository implements Repository<Visita, Long> {
    private SessionFactory sessionFactory;
    public VisitaRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }
    @Override
    public Optional<Visita> findById(Long id) {
        return java.util.Optional.ofNullable(sessionFactory.getCurrentSession().find(Visita.class,id));

    }

    @Override
    public List<Visita> findAll() {
        return sessionFactory.getCurrentSession().createQuery("from Visita")
                .list();
    }

    @Override
    public Visita save(Visita entity) {
        var session = sessionFactory.getCurrentSession();
        Visita existente=null;
        if(entity.getId()!=null){
            existente=session.find(Visita.class,entity.getId());
        }
        if (existente==null && entity.getId()!=null){
            existente=session.createQuery("from Visita where id = :id",Visita.class)
                    .setParameter("id",entity.getId())
                    .uniqueResultOptional()
                    .orElse(null);
        }
        if (existente!=null){
            return existente;
        }
        session.persist(entity);
        return entity;
    }


    @Override
    public void delete(Visita entity) {
        if (entity.getId()==null){
            throw new IllegalArgumentException("No puede ser nulo el ID");
        }
        var session=sessionFactory.getCurrentSession();
        var transaction=session.beginTransaction();
        try {
            Long id=entity.getId();
            Visita visita=session.find(Visita.class,id);
            if (visita!=null){
                session.remove(visita);
            }
            transaction.commit();
        }catch (Exception e){
            transaction.rollback();
            throw e;
        }
    }
}
