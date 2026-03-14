package com.prueba.tecnica.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter @Builder
public class CrearTarjetaResponse {
    private String codigoRespuesta;
    private String mensaje;
    private Integer numeroValidacion;
    private String panEnmascarado;
    private String identificador;
}
