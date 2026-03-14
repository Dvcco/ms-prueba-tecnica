package com.prueba.tecnica.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class EliminarTarjetaRequest {

    @NotBlank
    private String identificador;
}
