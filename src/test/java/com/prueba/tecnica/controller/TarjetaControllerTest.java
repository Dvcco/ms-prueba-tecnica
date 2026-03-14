package com.prueba.tecnica.controller;

import com.prueba.tecnica.dto.request.EnrolarTarjetaRequest;
import com.prueba.tecnica.dto.request.CrearTarjetaRequest;
import com.prueba.tecnica.dto.request.EliminarTarjetaRequest;
import com.prueba.tecnica.dto.response.ConsultarTarjetaResponse;
import com.prueba.tecnica.dto.response.CrearTarjetaResponse;
import com.prueba.tecnica.dto.response.EliminarTarjetaResponse;
import com.prueba.tecnica.dto.response.EnrolarTarjetaResponse;
import com.prueba.tecnica.dto.response.ListarTarjetasResponse;
import com.prueba.tecnica.exception.ApiException;
import com.prueba.tecnica.service.TarjetaService;
import com.prueba.tecnica.util.Constantes;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TarjetaControllerTest {

    @Mock
    private TarjetaService tarjetaService;

    @InjectMocks
    private TarjetaController tarjetaController;

    @Test
    void crearTarjeta_debeRetornar200() {
        CrearTarjetaResponse response = CrearTarjetaResponse.builder()
                .codigoRespuesta(Constantes.COD_EXITO)
                .mensaje(Constantes.MSG_EXITO)
                .numeroValidacion(42)
                .panEnmascarado("123456******3456")
                .identificador("abc123")
                .build();

        when(tarjetaService.crearTarjeta(any())).thenReturn(response);

        CrearTarjetaRequest request = new CrearTarjetaRequest();
        request.setPan("1234567890123456");
        request.setTitular("Daniel Casallas");
        request.setCedula("1022426561");
        request.setTipo("CREDITO");
        request.setTelefono("3207666705");

        ResponseEntity<CrearTarjetaResponse> result = tarjetaController.crearTarjeta(request);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isNotNull();
        assertThat(result.getBody().getCodigoRespuesta()).isEqualTo(Constantes.COD_EXITO);
        assertThat(result.getBody().getNumeroValidacion()).isEqualTo(42);
    }

    @Test
    void crearTarjeta_debeLanzarExcepcionCuandoServicioFalla() {
        when(tarjetaService.crearTarjeta(any()))
                .thenThrow(new ApiException(Constantes.COD_ERROR, Constantes.MSG_TARJETA_NO_EXISTE, HttpStatus.NOT_FOUND));

        CrearTarjetaRequest request = new CrearTarjetaRequest();
        request.setPan("1234567890123456");

        assertThatThrownBy(() -> tarjetaController.crearTarjeta(request))
                .isInstanceOf(ApiException.class)
                .hasMessage(Constantes.MSG_TARJETA_NO_EXISTE);
    }

    @Test
    void enrolarTarjeta_debeRetornar200() {
        EnrolarTarjetaResponse response = EnrolarTarjetaResponse.builder()
                .codigoRespuesta(Constantes.COD_EXITO)
                .mensaje(Constantes.MSG_EXITO)
                .panEnmascarado("123456******3456")
                .build();

        when(tarjetaService.enrolarTarjeta(any())).thenReturn(response);

        EnrolarTarjetaRequest request = new EnrolarTarjetaRequest();
        request.setIdentificador("abc123");
        request.setNumeroValidacion(42);

        ResponseEntity<EnrolarTarjetaResponse> result = tarjetaController.enrolarTarjeta(request);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isNotNull();
        assertThat(result.getBody().getCodigoRespuesta()).isEqualTo(Constantes.COD_EXITO);
    }

    @Test
    void enrolarTarjeta_debeLanzarExcepcionCuandoTarjetaNoExiste() {
        when(tarjetaService.enrolarTarjeta(any()))
                .thenThrow(new ApiException(Constantes.COD_ERROR, Constantes.MSG_TARJETA_NO_EXISTE, HttpStatus.NOT_FOUND));

        EnrolarTarjetaRequest request = new EnrolarTarjetaRequest();
        request.setIdentificador("noexiste");
        request.setNumeroValidacion(42);

        assertThatThrownBy(() -> tarjetaController.enrolarTarjeta(request))
                .isInstanceOf(ApiException.class)
                .hasMessage(Constantes.MSG_TARJETA_NO_EXISTE);
    }

    @Test
    void consultarTarjeta_debeRetornar200() {
        ConsultarTarjetaResponse response = ConsultarTarjetaResponse.builder()
                .panEnmascarado("123456******3456")
                .titular("Daniel Casallas")
                .cedula("1022426561")
                .telefono("3207666705")
                .estado(Constantes.ESTADO_TARJETA_ENROLADA)
                .build();

        when(tarjetaService.consultarTarjeta(anyString())).thenReturn(response);

        ResponseEntity<ConsultarTarjetaResponse> result = tarjetaController.consultarTarjeta("abc123");

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isNotNull();
        assertThat(result.getBody().getTitular()).isEqualTo("Daniel Casallas");
        assertThat(result.getBody().getEstado()).isEqualTo(Constantes.ESTADO_TARJETA_ENROLADA);
    }

    @Test
    void consultarTarjeta_debeLanzarExcepcionCuandoTarjetaNoExiste() {
        when(tarjetaService.consultarTarjeta(anyString()))
                .thenThrow(new ApiException(Constantes.COD_ERROR, Constantes.MSG_TARJETA_NO_EXISTE, HttpStatus.NOT_FOUND));

        assertThatThrownBy(() -> tarjetaController.consultarTarjeta("noexiste"))
                .isInstanceOf(ApiException.class)
                .hasMessage(Constantes.MSG_TARJETA_NO_EXISTE);
    }

    @Test
    void eliminarTarjeta_debeRetornar200() {
        EliminarTarjetaResponse response = EliminarTarjetaResponse.builder()
                .codigoRespuesta(Constantes.COD_EXITO)
                .mensaje(Constantes.MSG_TARJETA_ELIMINADA)
                .build();

        when(tarjetaService.eliminarTarjeta(any())).thenReturn(response);

        EliminarTarjetaRequest request = new EliminarTarjetaRequest();
        request.setIdentificador("abc123");

        ResponseEntity<EliminarTarjetaResponse> result = tarjetaController.eliminarTarjeta(request);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isNotNull();
        assertThat(result.getBody().getCodigoRespuesta()).isEqualTo(Constantes.COD_EXITO);
        assertThat(result.getBody().getMensaje()).isEqualTo(Constantes.MSG_TARJETA_ELIMINADA);
    }

    @Test
    void eliminarTarjeta_debeLanzarExcepcionCuandoTarjetaNoExiste() {
        when(tarjetaService.eliminarTarjeta(any()))
                .thenThrow(new ApiException(Constantes.COD_ERROR, Constantes.MSG_TARJETA_NO_EXISTE, HttpStatus.NOT_FOUND));

        EliminarTarjetaRequest request = new EliminarTarjetaRequest();
        request.setIdentificador("noexiste");

        assertThatThrownBy(() -> tarjetaController.eliminarTarjeta(request))
                .isInstanceOf(ApiException.class)
                .hasMessage(Constantes.MSG_TARJETA_NO_EXISTE);
    }

    @Test
    void listarTarjetas_debeRetornar200() {
        ListarTarjetasResponse item = ListarTarjetasResponse.builder()
                .identificador("abc123")
                .panEnmascarado("123456******3456")
                .titular("Daniel Casallas")
                .estado(Constantes.ESTADO_TARJETA_CREADA)
                .build();

        when(tarjetaService.listarTarjetas()).thenReturn(List.of(item));

        ResponseEntity<List<ListarTarjetasResponse>> result = tarjetaController.listarTarjetas();

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).hasSize(1);
        assertThat(result.getBody().get(0).getTitular()).isEqualTo("Daniel Casallas");
        assertThat(result.getBody().get(0).getPanEnmascarado()).isEqualTo("123456******3456");
    }

    @Test
    void listarTarjetas_debeRetornarListaVacia() {
        when(tarjetaService.listarTarjetas()).thenReturn(List.of());

        ResponseEntity<List<ListarTarjetasResponse>> result = tarjetaController.listarTarjetas();

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isEmpty();
    }
}
