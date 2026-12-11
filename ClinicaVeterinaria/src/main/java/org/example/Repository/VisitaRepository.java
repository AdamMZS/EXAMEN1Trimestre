package org.example.Repository;

import org.example.Models.Visita;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

public class VisitaRepository implements Repository<Visita, Long> {

    private final SessionFactory sessionFactory;

    public VisitaRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public Optional<Visita> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        Session session = sessionFactory.getCurrentSession();
        return Optional.ofNullable(session.find(Visita.class, id));
    }

    @Override
    public List<Visita> findAll() {
        Session session = sessionFactory.getCurrentSession();
        return session.createQuery("from Visita", Visita.class).getResultList();
    }

    @Override
    public Visita save(Visita entity) {
        var session=sessionFactory.getCurrentSession();
        Visita existente=null;
        if(entity.getId()!=null){
            existente=session.find(Visita.class,entity.getId());
        }
        if (existente==null && entity.getMotivo()!=null){
            existente=session.createQuery("from Visita where motivo = :motivo",Visita.class)
                    .setParameter("motivo",entity.getMotivo())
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
        if (entity == null || entity.getId() == null) {
            throw new IllegalArgumentException("La entidad o su ID no pueden ser nulos");
        }
        Session session = sessionFactory.getCurrentSession();
        Visita visita = session.find(Visita.class, entity.getId());
        if (visita != null) {
            session.remove(visita);
        }
    }
}