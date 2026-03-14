package com.prueba.tecnica.service;

import com.prueba.tecnica.dto.request.AnularTransaccionRequest;
import com.prueba.tecnica.dto.request.CrearTransaccionRequest;
import com.prueba.tecnica.dto.response.AnularTransaccionResponse;
import com.prueba.tecnica.dto.response.CrearTransaccionResponse;
import com.prueba.tecnica.entity.Tarjeta;
import com.prueba.tecnica.entity.Transaccion;
import com.prueba.tecnica.exception.ApiException;
import com.prueba.tecnica.repository.TarjetaRepository;
import com.prueba.tecnica.repository.TransaccionRepository;
import com.prueba.tecnica.service.impl.TransaccionServiceImpl;
import com.prueba.tecnica.util.Constantes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransaccionServiceImplTest {

    @Mock
    private TarjetaRepository tarjetaRepository;

    @Mock
    private TransaccionRepository transaccionRepository;

    @InjectMocks
    private TransaccionServiceImpl transaccionService;

    private Tarjeta tarjetaActivaMock;
    private Tarjeta tarjetaCreadaMock;
    private Transaccion transaccionMock;
    private final String IDENTIFICADOR = "abc123";
    private final String REFERENCIA = "123456";

    @BeforeEach
    void setUp() {
        tarjetaActivaMock = Tarjeta.builder()
                .id(IDENTIFICADOR)
                .pan("1234567890123456")
                .titular("Daniel Casallas")
                .estado(Constantes.ESTADO_TARJETA_ENROLADA)
                .build();

        tarjetaCreadaMock = Tarjeta.builder()
                .id(IDENTIFICADOR)
                .pan("1234567890123456")
                .estado(Constantes.ESTADO_TARJETA_CREADA)
                .build();

        transaccionMock = Transaccion.builder()
                .id(1L)
                .idTarjeta(IDENTIFICADOR)
                .numeroReferencia(REFERENCIA)
                .totalCompra(new BigDecimal("100.00"))
                .estado(Constantes.ESTADO_TX_APROBADA)
                .fechaTransaccion(LocalDateTime.now())
                .build();
    }

    @Test
    void crearTransaccion_debeRetornarResponseExitoso() {
        when(tarjetaRepository.findById(IDENTIFICADOR)).thenReturn(Optional.of(tarjetaActivaMock));
        when(transaccionRepository.save(any())).thenReturn(transaccionMock);

        CrearTransaccionRequest request = new CrearTransaccionRequest();
        request.setIdentificador(IDENTIFICADOR);
        request.setNumeroReferencia(REFERENCIA);
        request.setTotalCompra(new BigDecimal("100.00"));
        request.setDireccionCompra("Calle 123");

        CrearTransaccionResponse response = transaccionService.crearTransaccion(request);

        assertThat(response.getCodigoRespuesta()).isEqualTo(Constantes.COD_EXITO);
        assertThat(response.getMensaje()).isEqualTo(Constantes.MSG_COMPRA_EXITOSA);
        assertThat(response.getEstadoTransaccion()).isEqualTo(Constantes.ESTADO_TX_APROBADA_LABEL);
        verify(transaccionRepository).save(any(Transaccion.class));
    }

    @Test
    void crearTransaccion_debeLanzarExcepcionCuandoTarjetaNoExiste() {
        when(tarjetaRepository.findById(IDENTIFICADOR)).thenReturn(Optional.empty());

        CrearTransaccionRequest request = new CrearTransaccionRequest();
        request.setIdentificador(IDENTIFICADOR);
        request.setNumeroReferencia(REFERENCIA);
        request.setTotalCompra(new BigDecimal("100.00"));
        request.setDireccionCompra("Calle 123");

        assertThatThrownBy(() -> transaccionService.crearTransaccion(request))
                .isInstanceOf(ApiException.class)
                .hasMessage(Constantes.MSG_TARJETA_NO_EXISTE);
    }

    @Test
    void crearTransaccion_debeLanzarExcepcionCuandoTarjetaNoActivada() {
        when(tarjetaRepository.findById(IDENTIFICADOR)).thenReturn(Optional.of(tarjetaCreadaMock));

        CrearTransaccionRequest request = new CrearTransaccionRequest();
        request.setIdentificador(IDENTIFICADOR);
        request.setNumeroReferencia(REFERENCIA);
        request.setTotalCompra(new BigDecimal("100.00"));
        request.setDireccionCompra("Calle 123");

        assertThatThrownBy(() -> transaccionService.crearTransaccion(request))
                .isInstanceOf(ApiException.class)
                .hasMessage(Constantes.MSG_TARJETA_NO_ENROLADA);
    }

    @Test
    void anularTransaccion_debeAnularDentroDeVentanaDeTiempo() {
        when(transaccionRepository.findByIdTarjetaAndNumeroReferencia(IDENTIFICADOR, REFERENCIA))
                .thenReturn(Optional.of(transaccionMock));
        when(transaccionRepository.save(any())).thenReturn(transaccionMock);

        AnularTransaccionRequest request = new AnularTransaccionRequest();
        request.setIdentificador(IDENTIFICADOR);
        request.setNumeroReferencia(REFERENCIA);
        request.setTotalCompra(new BigDecimal("100.00"));

        AnularTransaccionResponse response = transaccionService.anularTransaccion(request);

        assertThat(response.getCodigoRespuesta()).isEqualTo(Constantes.COD_EXITO);
        assertThat(response.getMensaje()).isEqualTo(Constantes.MSG_COMPRA_ANULADA);
        assertThat(transaccionMock.getEstado()).isEqualTo(Constantes.ESTADO_TX_ANULADA);
    }

    @Test
    void anularTransaccion_debeLanzarExcepcionCuandoReferenciaNoExiste() {
        when(transaccionRepository.findByIdTarjetaAndNumeroReferencia(IDENTIFICADOR, REFERENCIA))
                .thenReturn(Optional.empty());

        AnularTransaccionRequest request = new AnularTransaccionRequest();
        request.setIdentificador(IDENTIFICADOR);
        request.setNumeroReferencia(REFERENCIA);
        request.setTotalCompra(new BigDecimal("100.00"));

        assertThatThrownBy(() -> transaccionService.anularTransaccion(request))
                .isInstanceOf(ApiException.class)
                .hasMessage(Constantes.MSG_REFERENCIA_INVALIDA);
    }

    @Test
    void anularTransaccion_debeLanzarExcepcionCuandoPasaron5Minutos() {
        transaccionMock.setFechaTransaccion(LocalDateTime.now().minusMinutes(10));
        when(transaccionRepository.findByIdTarjetaAndNumeroReferencia(IDENTIFICADOR, REFERENCIA))
                .thenReturn(Optional.of(transaccionMock));

        AnularTransaccionRequest request = new AnularTransaccionRequest();
        request.setIdentificador(IDENTIFICADOR);
        request.setNumeroReferencia(REFERENCIA);
        request.setTotalCompra(new BigDecimal("100.00"));

        assertThatThrownBy(() -> transaccionService.anularTransaccion(request))
                .isInstanceOf(ApiException.class)
                .hasMessage(Constantes.MSG_NO_SE_PUEDE_ANULAR);
    }

    @Test
    void listarTransacciones_debeRetornarLista() {
        when(transaccionRepository.findAll()).thenReturn(List.of(transaccionMock));

        List<Transaccion> lista = transaccionService.listarTransacciones();

        assertThat(lista).hasSize(1);
        assertThat(lista.get(0).getNumeroReferencia()).isEqualTo(REFERENCIA);
    }

    @Test
    void listarTransacciones_debeRetornarListaVacia() {
        when(transaccionRepository.findAll()).thenReturn(List.of());

        List<Transaccion> lista = transaccionService.listarTransacciones();

        assertThat(lista).isEmpty();
    }
}