package org.example.Repository;

import org.example.Models.Mascota;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

public class MascotaRepository implements Repository<Mascota, Long> {
    private SessionFactory sessionFactory;
    public MascotaRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public Optional <Mascota> findById(Long id) {
        return Optional.ofNullable(sessionFactory.getCurrentSession().find(Mascota.class,id));
    }

    @Override
    public List <Mascota> findAll() {
        return sessionFactory.getCurrentSession().createQuery("from Mascota",Mascota.class)
                .list();
    }

    @Override
    public Mascota save(Mascota entity) {
        var session = sessionFactory.getCurrentSession();
        Mascota existente=null;
        if(entity.getId()!=null){
            existente=session.find(Mascota.class,entity.getId());
        }
        if (existente==null && entity.getNombre()!=null){
            existente=session.createQuery("from Mascota where nombre = :nombre",Mascota.class)
                    .setParameter("nombre",entity.getNombre())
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
    public void delete(Mascota entity) {
        if (entity.getId()==null){
            throw new IllegalArgumentException("No puede ser nulo el ID");
        }
    var session=sessionFactory.getCurrentSession();
    var transaction=session.beginTransaction();
    try {
        Long id=entity.getId();
        Mascota mascota=session.find(Mascota.class,id);
        if (mascota!=null){
            session.remove(mascota);
        }
        transaction.commit();
    }catch (Exception e){
        if (transaction!=null && transaction.isActive()){
            transaction.rollback();
        }
        throw new RuntimeException("Error al eliminar la mascota",e);
    }
    }
}


