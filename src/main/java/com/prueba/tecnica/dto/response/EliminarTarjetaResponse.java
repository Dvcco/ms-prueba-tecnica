package com.prueba.tecnica.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter @Builder
public class EliminarTarjetaResponse {
    private String codigoRespuesta;
    private String mensaje;
}
