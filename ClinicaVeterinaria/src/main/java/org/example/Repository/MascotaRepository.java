package org.example.Repository;

import org.example.Models.Mascota;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

public class MascotaRepository implements Repository {
    private SessionFactory sessionFactory;
    @Override
    public Optional findById(Object o) {
        return Optional.ofNullable(sessionFactory.getCurrentSession().find(Mascota.class,o));
    }

    @Override
    public List findAll() {
        return List.of();
    }

    @Override
    public Object save(Object entity) {
        return null;
    }

    @Override
    public void delete(Object entity) {

    }
}
