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


}