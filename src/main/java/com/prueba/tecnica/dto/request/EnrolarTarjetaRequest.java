package com.prueba.tecnica.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class EnrolarTarjetaRequest {

    @NotBlank
    private String identificador;

    @NotNull
    private Integer numeroValidacion;
}
