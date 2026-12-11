package org.example.Main;

import org.example.Models.Mascota;
import org.example.Models.Visita;
import org.example.Repository.MascotaRepository;
import org.example.Repository.VisitaRepository;
import org.example.Services.HibernateServices;
import org.example.Services.JdbcServices;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.util.Date;
import java.util.List;

public class
Main {

    public static void main(String[] args) {
        JdbcServices jdbcServices = new JdbcServices();
        SessionFactory sessionFactory = obtenerSessionFactory();

        MascotaRepository mascotaRepository = null;
        VisitaRepository visitaRepository = null;

        HibernateServices hibernateServices = new HibernateServices(
                sessionFactory,
                visitaRepository,
                mascotaRepository
        );

        try {
            // H3: Importar mascotas sin duplicar (mismo nombre y mismo nombre_dueno)
            Mascota m1 = new Mascota();
            m1.setNombre("Luna");
            m1.setEspecie("Perro");
            m1.setFecha_nacimiento(new Date());
            m1.setNombre_dueno("Carlos Pérez");
            m1.setTelefono_dueno("600111222");

            Mascota m2 = new Mascota();
            m2.setNombre("Milo");
            m2.setEspecie("Gato");
            m2.setFecha_nacimiento(new Date());
            m2.setNombre_dueno("Ana López");
            m2.setTelefono_dueno("600333444");

            int insertadas = jdbcServices.importarMascotas(List.of(m1, m2));
            System.out.println("H3 OK - Mascotas insertadas: " + insertadas);

            // ID de una mascota existente en la BD (ajusta si en tu BD tiene otro ID)
            Long mascotaBaseId = 1L;

            // H4: Registrar visita y actualizar ultima_visita en la misma transacción
            Visita visitaJdbc = jdbcServices.registrarVisita(
                    mascotaBaseId,
                    new Date(),
                    "Revisión general JDBC",
                    30.0
            );
            System.out.println("H4 OK - Visita registrada con ID: " + visitaJdbc.getId());

            // H5: Facturación total por mascota
            double totalFacturado = jdbcServices.facturacionPorMascota(mascotaBaseId);
            System.out.println("H5 OK - Facturación mascota " + mascotaBaseId + ": " + totalFacturado + " €");

            // ================= HIBERNATE (H6, H7, H8, H9) =================

            // H6: Guardar una mascota nueva junto con sus visitas en una sola operación
            Mascota nuevaMascota = new Mascota();
            nuevaMascota.setNombre("Thor");
            nuevaMascota.setEspecie("Perro");
            nuevaMascota.setNombre_dueno("Laura Gómez");
            nuevaMascota.setTelefono_dueno("600555666");

            Visita v1 = new Visita();
            v1.setFecha(new Date());
            v1.setMotivo("Vacuna anual");
            v1.setImporte(45.0);

            Visita v2 = new Visita();
            v2.setFecha(new Date());
            v2.setMotivo("Limpieza dental");
            v2.setImporte(90.0);

            hibernateServices.guardarMascotaConVisitas(nuevaMascota, List.of(v1, v2));
            System.out.println("H6 OK - Mascota guardada con ID: " + nuevaMascota.getId());

            // H8: Mover una visita a otra mascota conservando fecha, motivo e importe
            hibernateServices.moverVisita(v1.getId(), mascotaBaseId);
            System.out.println("H8 OK - Visita " + v1.getId() + " movida a mascota " + mascotaBaseId);

            // H9: Listar visitas cuyo importe supere un mínimo dado, ordenadas de mayor a menor
            double importeMinimo = 40.0;
            List<Visita> caras = hibernateServices.visitasCaras(importeMinimo);
            System.out.println("H9 OK - Visitas > " + importeMinimo + " €: " + caras.size());
            for (Visita v : caras) {
                System.out.println("  - Visita ID " + v.getId()
                        + " | Motivo: " + v.getMotivo()
                        + " | Importe: " + v.getImporte());
            }

        } finally {
            if (sessionFactory != null && !sessionFactory.isClosed()) {
                sessionFactory.close();
            }
        }
    }

    private static SessionFactory obtenerSessionFactory() {
        return new Configuration().configure().buildSessionFactory();
    }
}