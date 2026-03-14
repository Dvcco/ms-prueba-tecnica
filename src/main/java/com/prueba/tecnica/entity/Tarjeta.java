package com.prueba.tecnica.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "TARJETA", schema = "PRUEBA")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tarjeta {

    @Id
    @Column(name = "ID", length = 64)
    private String id;

    @Column(name = "PAN", length = 19, nullable = false)
    private String pan;

    @Column(name = "TITULAR", length = 100, nullable = false)
    private String titular;

    @Column(name = "CEDULA", length = 15, nullable = false)
    private String cedula;

    @Column(name = "TIPO", length = 10, nullable = false)
    private String tipo;

    @Column(name = "TELEFONO", length = 10, nullable = false)
    private String telefono;

    @Column(name = "ESTADO", length = 10, nullable = false)
    private String estado;

    @Column(name = "NUMERO_VALIDACION", nullable = false)
    private Integer numeroValidacion;

    @Column(name = "FECHA_CREACION", nullable = false)
    private LocalDateTime fechaCreacion;
}
