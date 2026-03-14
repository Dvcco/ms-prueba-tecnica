package com.prueba.tecnica.dto.request;

import com.prueba.tecnica.util.Constantes;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class CrearTarjetaRequest {

    @NotBlank
    @Size(min = 16, max = 19)
    @Pattern(regexp = Constantes.REGEX_PAN, message = Constantes.MSG_VAL_PAN)
    private String pan;

    @NotBlank
    private String titular;

    @NotBlank
    @Size(min = 10, max = 15)
    private String cedula;

    @NotBlank
    @Pattern(regexp = Constantes.REGEX_TIPO_TARJETA, message = Constantes.MSG_VAL_TIPO)
    private String tipo;

    @NotBlank
    @Pattern(regexp = Constantes.REGEX_TELEFONO, message = Constantes.MSG_VAL_TELEFONO)
    private String telefono;
}
