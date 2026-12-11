package org.example.Services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.Models.Mascota;

import java.io.File;

import java.io.IOException;
import java.sql.*;
import java.text.SimpleDateFormat;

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

    }
}