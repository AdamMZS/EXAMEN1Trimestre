package org.example.Services;

import org.example.Models.Mascota;
import org.example.Models.Visita;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.Date;
import java.util.List;
import java.util.Properties;

public class JdbcServices {

    private String url;
    private String user;
    private String password;

    // Constructor por defecto: lee src/main/resources/db.properties
    public JdbcServices() {
        Properties propiedades = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("db.properties")) {
            if (input == null) {
                throw new RuntimeException("No se encontró db.properties en resources");
            }
            propiedades.load(input);
            cargarDatos(propiedades);
        } catch (IOException e) {
            throw new RuntimeException("Error al leer db.properties", e);
        }
    }

    // Constructor alternativo por si pasas la ruta de un .properties externo
    public JdbcServices(String rutaProperties) {
        Properties props = new Properties();
        try (InputStream input = new FileInputStream(rutaProperties)) {
            props.load(input);
            cargarDatos(props);
        } catch (IOException e) {
            throw new RuntimeException("Error al leer el fichero properties: " + rutaProperties, e);
        }
    }

    private void cargarDatos(Properties props) {
        this.url = props.getProperty("db.url");
        this.user = props.getProperty("db.user");
        this.password = props.getProperty("db.password");
    }

    // H3: Importar mascotas sin duplicar (mismo nombre y mismo nombre_dueno)
    public int importarMascotas(List<Mascota> mascotas) {
        if (mascotas == null) {
            throw new IllegalArgumentException("La lista de mascotas no puede ser nula");
        }

        String sqlComprobar = "SELECT COUNT(*) FROM mascota WHERE nombre = ? AND nombre_dueno = ?";
        String sqlInsertar = "INSERT INTO mascota (nombre, especie, fecha_nacimiento, nombre_dueno, telefono_dueno, ultima_visita) VALUES (?, ?, ?, ?, ?, ?)";
        int insertadas = 0;

        Connection conn = null;
        try {
            conn = DriverManager.getConnection(url, user, password);
            conn.setAutoCommit(false);

            try (PreparedStatement psComprobar = conn.prepareStatement(sqlComprobar);
                 PreparedStatement psInsertar = conn.prepareStatement(sqlInsertar)) {

                for (Mascota m : mascotas) {
                    if (m == null) {
                        continue;
                    }
                    psComprobar.setString(1, m.getNombre());
                    psComprobar.setString(2, m.getNombre_dueno());

                    try (ResultSet rs = psComprobar.executeQuery()) {
                        if (rs.next() && rs.getInt(1) == 0) {
                            psInsertar.setString(1, m.getNombre());
                            psInsertar.setString(2, m.getEspecie());
                            psInsertar.setDate(3, m.getFecha_nacimiento() != null
                                    ? new java.sql.Date(m.getFecha_nacimiento().getTime())
                                    : null);
                            psInsertar.setString(4, m.getNombre_dueno());
                            psInsertar.setString(5, m.getTelefono_dueno());
                            psInsertar.setDate(6, m.getUltima_visita() != null
                                    ? new java.sql.Date(m.getUltima_visita().getTime())
                                    : null);

                            insertadas += psInsertar.executeUpdate();
                        }
                    }
                }
            }

            conn.commit();
            return insertadas;
        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    e.addSuppressed(ex);
                }
            }
            throw new RuntimeException("Error al importar mascotas", e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }
    // H4: Registrar visita y actualizar ultima_visita de la mascota en la misma transacción
    public Visita registrarVisita(Long mascotaId, Date fecha, String motivo, double importe) {
        if (mascotaId == null) {
            throw new IllegalArgumentException("El ID de la mascota no puede ser nulo");
        }
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha de la visita no puede ser nula");
        }

        String sqlComprobar = "SELECT id FROM mascota WHERE id = ?";
        String sqlInsertar = "INSERT INTO visita (fecha, motivo, importe, mascota_id) VALUES (?, ?, ?, ?)";
        String sqlActualizarMascota = "UPDATE mascota SET ultima_visita = ? WHERE id = ?";

        Connection conn = null;
        try {
            conn = DriverManager.getConnection(url, user, password);
            conn.setAutoCommit(false);

            try (PreparedStatement psComprobar = conn.prepareStatement(sqlComprobar)) {
                psComprobar.setLong(1, mascotaId);
                try (ResultSet rs = psComprobar.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("No existe mascota con ID: " + mascotaId);
                    }
                }
            }

            Timestamp fechaTs = new Timestamp(fecha.getTime());
            Long visitaId = null;

            try (PreparedStatement psInsertar = conn.prepareStatement(sqlInsertar, Statement.RETURN_GENERATED_KEYS)) {
                psInsertar.setTimestamp(1, fechaTs);
                psInsertar.setString(2, motivo);
                psInsertar.setDouble(3, importe);
                psInsertar.setLong(4, mascotaId);
                psInsertar.executeUpdate();

                try (ResultSet keys = psInsertar.getGeneratedKeys()) {
                    if (keys.next()) {
                        visitaId = keys.getLong(1);
                    }
                }
            }

            try (PreparedStatement psActualizar = conn.prepareStatement(sqlActualizarMascota)) {
                psActualizar.setTimestamp(1, fechaTs);
                psActualizar.setLong(2, mascotaId);
                psActualizar.executeUpdate();
            }

            conn.commit();

            Visita visita = new Visita();
            visita.setId(visitaId);
            visita.setFecha(fecha);
            visita.setMotivo(motivo);
            visita.setImporte(importe);
            return visita;
        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    e.addSuppressed(ex);
                }
            }
            throw new RuntimeException("Error al registrar la visita en JDBC", e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    // H5: Facturación total por mascota
    public double facturacionPorMascota(Long mascotaId) {
        if (mascotaId == null) {
            throw new IllegalArgumentException("El ID de la mascota no puede ser nulo");
        }

        String sqlComprobar = "SELECT id FROM mascota WHERE id = ?";
        String sqlTotal = "SELECT COALESCE(SUM(importe), 0) FROM visita WHERE mascota_id = ?";

        Connection conn = null;
        try {
            conn = DriverManager.getConnection(url, user, password);
            conn.setAutoCommit(false);

            try (PreparedStatement psComprobar = conn.prepareStatement(sqlComprobar)) {
                psComprobar.setLong(1, mascotaId);
                try (ResultSet rs = psComprobar.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("No existe mascota con ID: " + mascotaId);
                    }
                }
            }

            double total = 0.0;
            try (PreparedStatement psTotal = conn.prepareStatement(sqlTotal)) {
                psTotal.setLong(1, mascotaId);
                try (ResultSet rs = psTotal.executeQuery()) {
                    if (rs.next()) {
                        total = rs.getDouble(1);
                    }
                }
            }

            conn.commit();
            return total;
        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    e.addSuppressed(ex);
                }
            }
            throw new RuntimeException("Error al calcular la facturación de la mascota con ID: " + mascotaId, e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

}