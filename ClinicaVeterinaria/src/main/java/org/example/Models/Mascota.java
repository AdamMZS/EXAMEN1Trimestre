package org.example.Models;


import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Data
@Table(name = "mascota")
public class Mascota {
 @Id
 @GeneratedValue(strategy = GenerationType.IDENTITY)
 private Long id;
 private String motivo;
 private Date fecha;
 private double importe;

 @ManyToOne(
         fetch = FetchType.EAGER,
         optional = false,
         cascade = CascadeType.PERSIST
 )
 @Column(name = "mascota_id")
 private int mascota_id;

}
