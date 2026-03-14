package com.prueba.tecnica.dto.request;

import com.prueba.tecnica.util.Constantes;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter @Setter
public class AnularTransaccionRequest {

    @NotBlank
    private String identificador;

    @NotBlank
    @Pattern(regexp = Constantes.REGEX_REFERENCIA, message = Constantes.MSG_VAL_REFERENCIA)
    private String numeroReferencia;

    @NotNull
    @DecimalMin(value = "0.01", message = Constantes.MSG_VAL_TOTAL)
    private BigDecimal totalCompra;
}
