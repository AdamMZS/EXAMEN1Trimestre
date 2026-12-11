package org.example.Services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.Models.Mascota;

import java.io.BufferedWriter;
import java.io.File;

import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;
import java.text.SimpleDateFormat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

public class FicherosService {

    private String url;
    private String user;
    private String password;

    public FicherosService(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    // H1: Cargar mascotas.json en memoria (sin campo visitas en el JSON)
    public List<Mascota> leerMascotas(String rutaJson) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        mapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));
        return mapper.readValue(new File(rutaJson), new TypeReference<List<Mascota>>() {});


    } // H2: Generar agenda de un día concreto desde las visitas de la BD, ordenada por nombre de mascota
    public void generarAgenda(Date fechaBuscada, String rutaSalida) throws IOException, SQLException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String fechaTexto = sdf.format(fechaBuscada);

        String sql = "SELECT m.nombre, v.motivo " +
                "FROM visita v " +
                "JOIN mascota m ON v.mascota_id = m.id " +
                "WHERE v.fecha = ?";

        // Cada elemento guarda {nombreMascota, motivo}
        List<String[]> visitasDia = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, new java.sql.Date(fechaBuscada.getTime()));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String nombreMascota = rs.getString("nombre");
                    String motivo = rs.getString("motivo");
                    visitasDia.add(new String[]{nombreMascota, motivo});
                    //guardar motivo y nombre de la mascota en el arrayList VisitasDia
                }
            }
        }

        // Ordena por nombre de mascota cn sort
        visitasDia.sort(Comparator.comparing(fila -> fila[0], String.CASE_INSENSITIVE_ORDER));

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(rutaSalida))) {
            bw.write("AGENDA - " + fechaTexto);
            bw.newLine();

            if (visitasDia.isEmpty()) {
                bw.write("No hay visitas para esta fecha.");
                bw.newLine();
            } else {
                for (String[] fila : visitasDia) {
                    bw.write("Mascota: " + fila[0] + " | Motivo: " + fila[1]);
                    bw.newLine();
                }
            }
        }
    }
}