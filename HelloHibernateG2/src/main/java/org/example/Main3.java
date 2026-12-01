package org.example;

import Servicios.EquipoService;
import repositories.EquipoRepository;

public class Main3 {
    static void main() {
        EquipoRepository repo=new EquipoRepository(
                SessionFactoryProvider.getSessionFactory()
        );
        EquipoService service=new EquipoService(
                SessionFactoryProvider.getSessionFactory(),
                repo
        );
        System.out.println(service.disponibleCategoria("Portátil"));
        System.out.println(service.buscadorPorTexto("ASUS"));
    }
}
