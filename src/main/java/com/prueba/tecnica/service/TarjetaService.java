package com.prueba.tecnica.service;

import com.prueba.tecnica.dto.request.*;
import com.prueba.tecnica.dto.response.*;
import java.util.List;

public interface TarjetaService {
    CrearTarjetaResponse crearTarjeta(CrearTarjetaRequest request);
    EnrolarTarjetaResponse enrolarTarjeta(EnrolarTarjetaRequest request);
    ConsultarTarjetaResponse consultarTarjeta(String identificador);
    EliminarTarjetaResponse eliminarTarjeta(EliminarTarjetaRequest request);
    List<ListarTarjetasResponse> listarTarjetas();
}
