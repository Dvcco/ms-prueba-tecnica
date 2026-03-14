package com.prueba.tecnica.controller;

import com.prueba.tecnica.dto.request.AnularTransaccionRequest;
import com.prueba.tecnica.dto.request.CrearTransaccionRequest;
import com.prueba.tecnica.dto.response.AnularTransaccionResponse;
import com.prueba.tecnica.dto.response.CrearTransaccionResponse;
import com.prueba.tecnica.entity.Transaccion;
import com.prueba.tecnica.exception.ApiException;
import com.prueba.tecnica.service.TransaccionService;
import com.prueba.tecnica.util.Constantes;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransaccionControllerTest {

    @Mock
    private TransaccionService transaccionService;

    @InjectMocks
    private TransaccionController transaccionController;

    @Test
    void crearTransaccion_debeRetornar200() {
        CrearTransaccionResponse response = CrearTransaccionResponse.builder()
                .codigoRespuesta(Constantes.COD_EXITO)
                .mensaje(Constantes.MSG_COMPRA_EXITOSA)
                .estadoTransaccion(Constantes.ESTADO_TX_APROBADA_LABEL)
                .numeroReferencia("123456")
                .build();

        when(transaccionService.crearTransaccion(any())).thenReturn(response);

        CrearTransaccionRequest request = new CrearTransaccionRequest();
        request.setIdentificador("abc123");
        request.setNumeroReferencia("123456");
        request.setTotalCompra(new BigDecimal("100.00"));
        request.setDireccionCompra("Calle 123");

        ResponseEntity<CrearTransaccionResponse> result = transaccionController.crearTransaccion(request);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isNotNull();
        assertThat(result.getBody().getCodigoRespuesta()).isEqualTo(Constantes.COD_EXITO);
        assertThat(result.getBody().getMensaje()).isEqualTo(Constantes.MSG_COMPRA_EXITOSA);
    }

    @Test
    void crearTransaccion_debeLanzarExcepcionCuandoTarjetaNoExiste() {
        when(transaccionService.crearTransaccion(any()))
                .thenThrow(new ApiException(Constantes.COD_ERROR, Constantes.MSG_TARJETA_NO_EXISTE, HttpStatus.NOT_FOUND));

        CrearTransaccionRequest request = new CrearTransaccionRequest();
        request.setIdentificador("noexiste");
        request.setNumeroReferencia("123456");
        request.setTotalCompra(new BigDecimal("100.00"));
        request.setDireccionCompra("Calle 123");

        assertThatThrownBy(() -> transaccionController.crearTransaccion(request))
                .isInstanceOf(ApiException.class)
                .hasMessage(Constantes.MSG_TARJETA_NO_EXISTE);
    }

    @Test
    void crearTransaccion_debeLanzarExcepcionCuandoTarjetaNoEnrolada() {
        when(transaccionService.crearTransaccion(any()))
                .thenThrow(new ApiException(Constantes.COD_ERROR, Constantes.MSG_TARJETA_NO_ENROLADA, HttpStatus.UNPROCESSABLE_ENTITY));

        CrearTransaccionRequest request = new CrearTransaccionRequest();
        request.setIdentificador("abc123");
        request.setNumeroReferencia("123456");
        request.setTotalCompra(new BigDecimal("100.00"));
        request.setDireccionCompra("Calle 123");

        assertThatThrownBy(() -> transaccionController.crearTransaccion(request))
                .isInstanceOf(ApiException.class)
                .hasMessage(Constantes.MSG_TARJETA_NO_ENROLADA);
    }

    @Test
    void anularTransaccion_debeRetornar200() {
        AnularTransaccionResponse response = AnularTransaccionResponse.builder()
                .codigoRespuesta(Constantes.COD_EXITO)
                .mensaje(Constantes.MSG_COMPRA_ANULADA)
                .numeroReferencia("123456")
                .build();

        when(transaccionService.anularTransaccion(any())).thenReturn(response);

        AnularTransaccionRequest request = new AnularTransaccionRequest();
        request.setIdentificador("abc123");
        request.setNumeroReferencia("123456");
        request.setTotalCompra(new BigDecimal("100.00"));

        ResponseEntity<AnularTransaccionResponse> result = transaccionController.anularTransaccion(request);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isNotNull();
        assertThat(result.getBody().getCodigoRespuesta()).isEqualTo(Constantes.COD_EXITO);
        assertThat(result.getBody().getMensaje()).isEqualTo(Constantes.MSG_COMPRA_ANULADA);
    }

    @Test
    void anularTransaccion_debeLanzarExcepcionCuandoPasaron5Minutos() {
        when(transaccionService.anularTransaccion(any()))
                .thenThrow(new ApiException(Constantes.COD_INVALIDO, Constantes.MSG_NO_SE_PUEDE_ANULAR, HttpStatus.UNPROCESSABLE_ENTITY));

        AnularTransaccionRequest request = new AnularTransaccionRequest();
        request.setIdentificador("abc123");
        request.setNumeroReferencia("123456");
        request.setTotalCompra(new BigDecimal("100.00"));

        assertThatThrownBy(() -> transaccionController.anularTransaccion(request))
                .isInstanceOf(ApiException.class)
                .hasMessage(Constantes.MSG_NO_SE_PUEDE_ANULAR);
    }

    @Test
    void anularTransaccion_debeLanzarExcepcionCuandoReferenciaNoExiste() {
        when(transaccionService.anularTransaccion(any()))
                .thenThrow(new ApiException(Constantes.COD_ERROR, Constantes.MSG_REFERENCIA_INVALIDA, HttpStatus.NOT_FOUND));

        AnularTransaccionRequest request = new AnularTransaccionRequest();
        request.setIdentificador("abc123");
        request.setNumeroReferencia("999999");
        request.setTotalCompra(new BigDecimal("100.00"));

        assertThatThrownBy(() -> transaccionController.anularTransaccion(request))
                .isInstanceOf(ApiException.class)
                .hasMessage(Constantes.MSG_REFERENCIA_INVALIDA);
    }

    @Test
    void listarTransacciones_debeRetornar200() {
        Transaccion tx = Transaccion.builder()
                .id(1L)
                .idTarjeta("abc123")
                .numeroReferencia("123456")
                .totalCompra(new BigDecimal("100.00"))
                .estado(Constantes.ESTADO_TX_APROBADA)
                .fechaTransaccion(LocalDateTime.now())
                .build();

        when(transaccionService.listarTransacciones()).thenReturn(List.of(tx));

        ResponseEntity<List<Transaccion>> result = transaccionController.listarTransacciones();

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).hasSize(1);
        assertThat(result.getBody().get(0).getNumeroReferencia()).isEqualTo("123456");
        assertThat(result.getBody().get(0).getEstado()).isEqualTo(Constantes.ESTADO_TX_APROBADA);
    }

    @Test
    void listarTransacciones_debeRetornarListaVacia() {
        when(transaccionService.listarTransacciones()).thenReturn(List.of());

        ResponseEntity<List<Transaccion>> result = transaccionController.listarTransacciones();

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isEmpty();
    }
}
