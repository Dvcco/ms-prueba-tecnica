package com.prueba.tecnica.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter @Builder
public class CrearTransaccionResponse {
    private String codigoRespuesta;
    private String mensaje;
    private String estadoTransaccion;
    private String numeroReferencia;
}
