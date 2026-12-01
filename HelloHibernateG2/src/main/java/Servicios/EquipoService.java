package Servicios;

import models.Equipo;
import org.example.SessionFactoryProvider;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import repositories.EquipoRepository;

import java.util.List;
import java.util.Optional;

public class EquipoService {
    private final SessionFactory sessionFactory;
    private final EquipoRepository repoEquipo;

    public EquipoService(SessionFactory sf, EquipoRepository repo){
        this.sessionFactory=sf;
        this.repoEquipo=repo;
    }

    public void añadirNewEquipo(String nombreEquipo,String categoriaEq){
        if (nombreEquipo==null||categoriaEq==null) {
            return;
        }
        String name = nombreEquipo.trim();
        String categoria = categoriaEq.trim();
        if (name.isEmpty()||categoria.isEmpty()) {
            return;
        }
        Equipo equipo=new Equipo();
    sessionFactory.getCurrentSession().beginTransaction();
    equipo.setNombre(name);
    equipo.setCategoria(categoria);
    equipo.setDisponible(true);


    repoEquipo.save(equipo);
    sessionFactory.getCurrentSession().getTransaction().commit();
   }
    public Long totalEquipo(String categoria){
        if (categoria==null){
            throw new NullPointerException("");
        }
        if (categoria.isEmpty()){
            throw new IllegalArgumentException();
        }

        Long salida;
        sessionFactory.getCurrentSession().beginTransaction();
       salida=repoEquipo.count(categoria);
       sessionFactory.getCurrentSession().getTransaction().commit();
       return salida;
    }

    public List<Equipo> disponibleCategoria(String categoria) {
        if (categoria == null) {
            throw new IllegalArgumentException("La categoria esta vacia");
        }
        if (categoria.isBlank()) {
            throw new IllegalArgumentException("La categoria esta en blanco");
        }
        Session session = sessionFactory.getCurrentSession();
        session.beginTransaction();
        List<Equipo> equipos = repoEquipo.disponibleCategoria(categoria);
        sessionFactory.getCurrentSession().getTransaction().commit();
        return equipos;
    }
    public List<Equipo> buscadorPorTexto(String texto){
        if (texto==null){
            throw new IllegalArgumentException("El texto esta vacio");

        }
        Session session=sessionFactory.getCurrentSession();
        session.beginTransaction();
        List<Equipo> equipos=repoEquipo.buscadorPorNombre(texto);
        sessionFactory.getCurrentSession().getTransaction().commit();
        return equipos;
    }

}
