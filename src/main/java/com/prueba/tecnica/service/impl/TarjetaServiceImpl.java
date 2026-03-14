package com.prueba.tecnica.service.impl;

import com.prueba.tecnica.dto.request.*;
import com.prueba.tecnica.dto.response.*;
import com.prueba.tecnica.entity.Tarjeta;
import java.util.List;
import com.prueba.tecnica.exception.ApiException;
import com.prueba.tecnica.repository.TarjetaRepository;
import com.prueba.tecnica.service.TarjetaService;
import com.prueba.tecnica.util.Constantes;
import com.prueba.tecnica.util.PruebaTecnicaUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TarjetaServiceImpl implements TarjetaService {

    private final TarjetaRepository tarjetaRepository;

    @Override
    @Transactional
    public CrearTarjetaResponse crearTarjeta(CrearTarjetaRequest request) {
        String identificador = PruebaTecnicaUtils.generateHash(request.getPan(), LocalDate.now());
        int numeroValidacion = PruebaTecnicaUtils.generateValidationNumber();

        Tarjeta tarjeta = Tarjeta.builder()
                .id(identificador)
                .pan(request.getPan())
                .titular(request.getTitular())
                .cedula(request.getCedula())
                .tipo(request.getTipo())
                .telefono(request.getTelefono())
                .estado(Constantes.ESTADO_TARJETA_CREADA)
                .numeroValidacion(numeroValidacion)
                .fechaCreacion(LocalDateTime.now())
                .build();

        tarjetaRepository.save(tarjeta);

        return CrearTarjetaResponse.builder()
                .codigoRespuesta(Constantes.COD_EXITO)
                .mensaje(Constantes.MSG_EXITO)
                .numeroValidacion(numeroValidacion)
                .panEnmascarado(PruebaTecnicaUtils.maskPan(request.getPan()))
                .identificador(identificador)
                .build();
    }

    @Override
    @Transactional
    public EnrolarTarjetaResponse enrolarTarjeta(EnrolarTarjetaRequest request) {
        Tarjeta tarjeta = tarjetaRepository.findById(request.getIdentificador())
                .orElseThrow(() -> new ApiException(Constantes.COD_ERROR, Constantes.MSG_TARJETA_NO_EXISTE, HttpStatus.NOT_FOUND));

        if (!tarjeta.getNumeroValidacion().equals(request.getNumeroValidacion())) {
            throw new ApiException(Constantes.COD_INVALIDO, Constantes.MSG_VALIDACION_INVALIDA, HttpStatus.BAD_REQUEST);
        }

        tarjeta.setEstado(Constantes.ESTADO_TARJETA_ENROLADA);
        tarjetaRepository.save(tarjeta);

        return EnrolarTarjetaResponse.builder()
                .codigoRespuesta(Constantes.COD_EXITO)
                .mensaje(Constantes.MSG_EXITO)
                .panEnmascarado(PruebaTecnicaUtils.maskPan(tarjeta.getPan()))
                .build();
    }

    @Override
    @Transactional()
    public ConsultarTarjetaResponse consultarTarjeta(String identificador) {
        Tarjeta tarjeta = tarjetaRepository.findById(identificador)
                .orElseThrow(() -> new ApiException(Constantes.COD_ERROR, Constantes.MSG_TARJETA_NO_EXISTE, HttpStatus.NOT_FOUND));

        return ConsultarTarjetaResponse.builder()
                .panEnmascarado(PruebaTecnicaUtils.maskPan(tarjeta.getPan()))
                .titular(tarjeta.getTitular())
                .cedula(tarjeta.getCedula())
                .telefono(tarjeta.getTelefono())
                .estado(tarjeta.getEstado())
                .build();
    }

    @Override
    @Transactional
    public EliminarTarjetaResponse eliminarTarjeta(EliminarTarjetaRequest request) {
        Tarjeta tarjeta = tarjetaRepository.findById(request.getIdentificador())
                .orElseThrow(() -> new ApiException(Constantes.COD_ERROR, Constantes.MSG_TARJETA_NO_ELIMINADA, HttpStatus.NOT_FOUND));

        tarjeta.setEstado(Constantes.ESTADO_TARJETA_INACTIVA);
        tarjetaRepository.save(tarjeta);

        return EliminarTarjetaResponse.builder()
                .codigoRespuesta(Constantes.COD_EXITO)
                .mensaje(Constantes.MSG_TARJETA_ELIMINADA)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ListarTarjetasResponse> listarTarjetas() {
        return tarjetaRepository.findAll().stream()
                .map(t -> ListarTarjetasResponse.builder()
                        .identificador(t.getId())
                        .panEnmascarado(PruebaTecnicaUtils.maskPan(t.getPan()))
                        .titular(t.getTitular())
                        .cedula(t.getCedula())
                        .telefono(t.getTelefono())
                        .tipo(t.getTipo())
                        .estado(t.getEstado())
                        .build())
                .toList();
    }
}
