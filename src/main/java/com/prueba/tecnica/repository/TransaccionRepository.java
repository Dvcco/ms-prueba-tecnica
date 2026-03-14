package com.prueba.tecnica.repository;

import com.prueba.tecnica.entity.Transaccion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TransaccionRepository extends JpaRepository<Transaccion, Long> {

    Optional<Transaccion> findByIdTarjetaAndNumeroReferencia(String idTarjeta, String numeroReferencia);
}
