package com.prueba.tecnica.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter @Builder
public class ListarTarjetasResponse {
    private String identificador;
    private String panEnmascarado;
    private String titular;
    private String cedula;
    private String telefono;
    private String tipo;
    private String estado;
}
