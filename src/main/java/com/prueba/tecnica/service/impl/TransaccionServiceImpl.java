package com.prueba.tecnica.service.impl;

import com.prueba.tecnica.dto.request.*;
import com.prueba.tecnica.dto.response.*;
import com.prueba.tecnica.entity.Tarjeta;
import java.util.List;
import com.prueba.tecnica.entity.Transaccion;
import com.prueba.tecnica.exception.ApiException;
import com.prueba.tecnica.repository.TarjetaRepository;
import com.prueba.tecnica.repository.TransaccionRepository;
import com.prueba.tecnica.service.TransaccionService;
import com.prueba.tecnica.util.Constantes;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TransaccionServiceImpl implements TransaccionService {

    private final TarjetaRepository tarjetaRepository;
    private final TransaccionRepository transaccionRepository;

    @Override
    @Transactional
    public CrearTransaccionResponse crearTransaccion(CrearTransaccionRequest request) {
        Tarjeta tarjeta = tarjetaRepository.findById(request.getIdentificador())
                .orElseThrow(() -> new ApiException(Constantes.COD_ERROR, Constantes.MSG_TARJETA_NO_EXISTE, HttpStatus.NOT_FOUND));

        if (!Constantes.ESTADO_TARJETA_ENROLADA.equals(tarjeta.getEstado())) {
            throw new ApiException(Constantes.COD_INVALIDO, Constantes.MSG_TARJETA_NO_ENROLADA, HttpStatus.UNPROCESSABLE_ENTITY);
        }

        Transaccion transaccion = Transaccion.builder()
                .idTarjeta(request.getIdentificador())
                .numeroReferencia(request.getNumeroReferencia())
                .totalCompra(request.getTotalCompra())
                .direccionCompra(request.getDireccionCompra())
                .estado(Constantes.ESTADO_TX_APROBADA)
                .fechaTransaccion(LocalDateTime.now())
                .build();

        transaccionRepository.save(transaccion);

        return CrearTransaccionResponse.builder()
                .codigoRespuesta(Constantes.COD_EXITO)
                .mensaje(Constantes.MSG_COMPRA_EXITOSA)
                .estadoTransaccion(Constantes.ESTADO_TX_APROBADA_LABEL)
                .numeroReferencia(request.getNumeroReferencia())
                .build();
    }

    @Override
    @Transactional
    public AnularTransaccionResponse anularTransaccion(AnularTransaccionRequest request) {
        Transaccion transaccion = transaccionRepository
                .findByIdTarjetaAndNumeroReferencia(request.getIdentificador(), request.getNumeroReferencia())
                .orElseThrow(() -> new ApiException(Constantes.COD_ERROR, Constantes.MSG_REFERENCIA_INVALIDA, HttpStatus.NOT_FOUND));

        if (LocalDateTime.now().isAfter(transaccion.getFechaTransaccion().plusMinutes(Constantes.MINUTOS_LIMITE_ANULACION))) {
            throw new ApiException(Constantes.COD_INVALIDO, Constantes.MSG_NO_SE_PUEDE_ANULAR, HttpStatus.UNPROCESSABLE_ENTITY);
        }

        transaccion.setEstado(Constantes.ESTADO_TX_ANULADA);
        transaccionRepository.save(transaccion);

        return AnularTransaccionResponse.builder()
                .codigoRespuesta(Constantes.COD_EXITO)
                .mensaje(Constantes.MSG_COMPRA_ANULADA)
                .numeroReferencia(request.getNumeroReferencia())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Transaccion> listarTransacciones() {
        return transaccionRepository.findAll();
    }
}
