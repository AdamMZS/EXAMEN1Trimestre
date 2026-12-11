package org.example.Services;

import org.example.Models.Mascota;
import org.example.Models.Visita;
import org.example.Repository.Repository;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.Date;
import java.util.List;

public class HibernateServices {

    private final SessionFactory sessionFactory;
    private final Repository<Mascota, Long> mascotaRepository;
    private final Repository<Visita, Long> visitaRepository;

    public HibernateServices(
            SessionFactory sessionFactory,
            Repository<Mascota, Long> mascotaRepository,
            Repository<Visita, Long> visitaRepository
    ) {
        this.sessionFactory = sessionFactory;
        this.mascotaRepository = mascotaRepository;
        this.visitaRepository = visitaRepository;
    }

    //Historia usuario 6
    public List<Visita> GuardarMascotasPorVisita(Long mascotaId) {
        if (mascotaId == null) {
            throw new IllegalArgumentException("El ID de la mascota no puede ser nulo");
        }

        Session session = sessionFactory.getCurrentSession();
        Transaction tx = session.beginTransaction();

        try {
            Mascota mascota = mascotaRepository.findById(mascotaId)
                    .orElseThrow(() -> new IllegalArgumentException("No existe mascota con ID: " + mascotaId));

            List<Visita> visitas = session.createQuery("from Visita where id_mascota = :mascotaId", Visita.class)
                    .setParameter("mascotaId", mascota.getId())
                    .getResultList();

            tx.commit();
            return visitas;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Error al obtener las visitas de la mascota", e);
        }
    }
    public Visita registrarVisita(Long mascotaId, Date Ultimafecha) {
        if (mascotaId == null) {
            throw new IllegalArgumentException("El ID de la mascota no puede ser nulo");
        }
        if (Ultimafecha == null) {
            throw new IllegalArgumentException("La fecha de la visita no puede ser nula");
        }

        Session session = sessionFactory.getCurrentSession();
        Transaction tx = session.beginTransaction();

        try {
            Mascota mascota = mascotaRepository.findById(mascotaId)
                    .orElseThrow(() -> new IllegalArgumentException("No existe mascota con ID: " + mascotaId));//comprobar que hay mascota con ese id

            Visita visita = new Visita();
            visita.setId_mascota(mascota.getId());
            visita.setFecha(Ultimafecha);

            Visita guardada = visitaRepository.save(visita);
            tx.commit();
            return guardada;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Error al registrar la visita", e);
        }
    }
}