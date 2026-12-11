package org.example.Services;

import org.example.Models.Mascota;
import org.example.Models.Visita;
import org.example.Repository.MascotaRepository;
import org.example.Repository.VisitaRepository;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.Date;
import java.util.List;

public class HibernateServices {

    private final SessionFactory sessionFactory;
    private final VisitaRepository visitaRepository;
    private final MascotaRepository mascotaRepository;

    public HibernateServices(SessionFactory sessionFactory, VisitaRepository visitaRepository, MascotaRepository mascotaRepository) {
        this.sessionFactory = sessionFactory;
        this.visitaRepository = visitaRepository;
        this.mascotaRepository = mascotaRepository;
    }

    // H6: Guardar una mascota nueva junto con sus visitas en una sola operación
    public void guardarMascotaConVisitas(Mascota mascota, List<Visita> visitas) {
        if (mascota == null) {
            throw new IllegalArgumentException("La mascota no puede ser nula");
        }
        var session = sessionFactory.getCurrentSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();

            session.persist(mascota);

            if (visitas != null) {
                for (Visita v : visitas) {
                    v.setMascota(mascota);
                    session.persist(v);
                }
            }

            transaction.commit();
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Error al guardar la mascota con sus visitas", e);
        }
    }

    // H8: Mover una visita a otra mascota conservando fecha, motivo e importe
    public void moverVisita(Long visitaId, Long mascotaDestinoId) {
        if (visitaId == null || mascotaDestinoId == null) {
            throw new IllegalArgumentException("Los IDs no pueden ser nulos");
        }
        var session = sessionFactory.getCurrentSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();

            Visita visita = session.find(Visita.class, visitaId);
            Mascota destino = session.find(Mascota.class, mascotaDestinoId);

            if (visita == null) {
                throw new IllegalArgumentException("No existe visita con ID: " + visitaId);
            }
            if (destino == null) {
                throw new IllegalArgumentException("No existe mascota destino con ID: " + mascotaDestinoId);
            }

            Mascota origen = visita.getMascota();
            visita.setMascota(destino);
            session.flush();

            if (destino.getUltima_visita() == null
                    || (visita.getFecha() != null && visita.getFecha().after(destino.getUltima_visita()))) {
                destino.setUltima_visita(visita.getFecha());
            }

            if (origen != null && origen.getId() != null) {
                //maximo de fecha de visita para la mascota
                Date ultimaOrigen = session.createQuery(
                                "SELECT MAX(v.fecha) FROM Visita v WHERE v.mascota.id = :origenId", Date.class)
                        .setParameter("origenId", origen.getId())
                        .uniqueResult();
                origen.setUltima_visita(ultimaOrigen);
            }

            transaction.commit();
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Error al mover la visita", e);
        }
    }

    // H9: Listar visitas cuyo importe supere un mínimo dado, ordenadas de mayor a menor
    public List<Visita> visitasCaras(double importeMinimo) {
        var session = sessionFactory.getCurrentSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            //consulta de que el importe de la visita sea mayor al importe minimo y ordenado de mayor a menor
            List<Visita> visitas = session.createQuery(
                            "FROM Visita v WHERE v.importe > :minimo ORDER BY v.importe DESC",
                            Visita.class)
                    .setParameter("minimo", importeMinimo)
                    .list();

            transaction.commit();
            return visitas;
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Error al listar las visitas caras", e);
        }
    }
}