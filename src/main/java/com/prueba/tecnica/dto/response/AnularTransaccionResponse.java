package com.prueba.tecnica.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter @Builder
public class AnularTransaccionResponse {
    private String codigoRespuesta;
    private String mensaje;
    private String numeroReferencia;
}
