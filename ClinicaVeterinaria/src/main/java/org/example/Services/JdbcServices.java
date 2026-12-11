package org.example.Services;

import java.util.List;
import java.util.Optional;

public class JdbcServices implements CrudDao{
    private String url="jdbc:mysql://localhost:3307";
    private String user="user";
    private String password="pwd";
    private static final String INSERT_SQL = "INSERT INTO equipo (nombre) VALUES (?)";
    private static final String SELECT_BY_ID_SQL = "SELECT id, nombre FROM equipo WHERE id = ?";
    private static final String SELECT_ALL_SQL = "SELECT id, nombre FROM equipo";
    private static final String DELETE_BY_ID_SQL = "DELETE FROM equipo WHERE id = ?";

    @Override
    public Object save(Object entity) {
        return null;
    }

    @Override
    public Optional findById(Object o) {
        return Optional.empty();
    }

    @Override
    public List findAll() {
        return List.of();
    }

    @Override
    public void delete(Object entity) {

    }

    @Override
    public List saveAll(Iterable entities) {
        return List.of();
    }
}
