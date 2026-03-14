package com.prueba.tecnica.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "TRANSACCION", schema = "PRUEBA")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaccion {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_transaccion")
    @SequenceGenerator(name = "seq_transaccion", sequenceName = "PRUEBA.SEQ_TRANSACCION", allocationSize = 1)
    @Column(name = "ID")
    private Long id;

    @Column(name = "ID_TARJETA", length = 64, nullable = false)
    private String idTarjeta;

    @Column(name = "NUMERO_REFERENCIA", length = 6, nullable = false)
    private String numeroReferencia;

    @Column(name = "TOTAL_COMPRA", nullable = false)
    private BigDecimal totalCompra;

    @Column(name = "DIRECCION_COMPRA", length = 200, nullable = false)
    private String direccionCompra;

    @Column(name = "ESTADO", length = 10, nullable = false)
    private String estado;

    @Column(name = "FECHA_TRANSACCION", nullable = false)
    private LocalDateTime fechaTransaccion;
}
