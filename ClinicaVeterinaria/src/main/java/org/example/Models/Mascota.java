package org.example.Models;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Data
@Entity
@Table(name = "mascota")
public class Mascota {

 @Id
 @GeneratedValue(strategy = GenerationType.IDENTITY)
 private Long id;

 private String nombre;
 private String especie;


 private Date fecha_nacimiento;

 private String nombre_dueno;
 private String telefono_dueno;
 private Date ultima_visita;
}