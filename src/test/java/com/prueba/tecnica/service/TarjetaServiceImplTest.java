package com.prueba.tecnica.service;

import com.prueba.tecnica.dto.request.EnrolarTarjetaRequest;
import com.prueba.tecnica.dto.request.CrearTarjetaRequest;
import com.prueba.tecnica.dto.request.EliminarTarjetaRequest;
import com.prueba.tecnica.dto.response.*;
import com.prueba.tecnica.entity.Tarjeta;
import com.prueba.tecnica.exception.ApiException;
import com.prueba.tecnica.repository.TarjetaRepository;
import com.prueba.tecnica.service.impl.TarjetaServiceImpl;
import com.prueba.tecnica.util.Constantes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TarjetaServiceImplTest {

    @Mock
    private TarjetaRepository tarjetaRepository;

    @InjectMocks
    private TarjetaServiceImpl tarjetaService;

    private Tarjeta tarjetaMock;
    private final String PAN = "1234567890123456";
    private final String IDENTIFICADOR = "abc123";

    @BeforeEach
    void setUp() {
        tarjetaMock = Tarjeta.builder()
                .id(IDENTIFICADOR)
                .pan(PAN)
                .titular("Daniel Casallas")
                .cedula("1022426561")
                .tipo("CREDITO")
                .telefono("3207666705")
                .estado(Constantes.ESTADO_TARJETA_CREADA)
                .numeroValidacion(42)
                .fechaCreacion(LocalDateTime.now())
                .build();
    }

    @Test
    void crearTarjeta_debeRetornarResponseExitoso() {
        when(tarjetaRepository.save(any())).thenReturn(tarjetaMock);

        CrearTarjetaRequest request = new CrearTarjetaRequest();
        request.setPan(PAN);
        request.setTitular("Daniel Casallas");
        request.setCedula("1022426561");
        request.setTipo("CREDITO");
        request.setTelefono("3207666705");

        CrearTarjetaResponse response = tarjetaService.crearTarjeta(request);

        assertThat(response.getCodigoRespuesta()).isEqualTo(Constantes.COD_EXITO);
        assertThat(response.getMensaje()).isEqualTo(Constantes.MSG_EXITO);
        assertThat(response.getPanEnmascarado()).startsWith("123456");
        assertThat(response.getIdentificador()).isNotNull();
        assertThat(response.getNumeroValidacion()).isBetween(1, 100);
        verify(tarjetaRepository).save(any(Tarjeta.class));
    }

    @Test
    void enrolarTarjeta_debeEnrolarCuandoValidacionCorrecta() {
        when(tarjetaRepository.findById(IDENTIFICADOR)).thenReturn(Optional.of(tarjetaMock));
        when(tarjetaRepository.save(any())).thenReturn(tarjetaMock);

        EnrolarTarjetaRequest request = new EnrolarTarjetaRequest();
        request.setIdentificador(IDENTIFICADOR);
        request.setNumeroValidacion(42);

        EnrolarTarjetaResponse response = tarjetaService.enrolarTarjeta(request);

        assertThat(response.getCodigoRespuesta()).isEqualTo(Constantes.COD_EXITO);
        assertThat(response.getMensaje()).isEqualTo(Constantes.MSG_EXITO);
        assertThat(tarjetaMock.getEstado()).isEqualTo(Constantes.ESTADO_TARJETA_ENROLADA);
    }

    @Test
    void enrolarTarjeta_debeLanzarExcepcionCuandoTarjetaNoExiste() {
        when(tarjetaRepository.findById(IDENTIFICADOR)).thenReturn(Optional.empty());

        EnrolarTarjetaRequest request = new EnrolarTarjetaRequest();
        request.setIdentificador(IDENTIFICADOR);
        request.setNumeroValidacion(42);

        assertThatThrownBy(() -> tarjetaService.enrolarTarjeta(request))
                .isInstanceOf(ApiException.class)
                .hasMessage(Constantes.MSG_TARJETA_NO_EXISTE);
    }

    @Test
    void enrolarTarjeta_debeLanzarExcepcionCuandoValidacionIncorrecta() {
        when(tarjetaRepository.findById(IDENTIFICADOR)).thenReturn(Optional.of(tarjetaMock));

        EnrolarTarjetaRequest request = new EnrolarTarjetaRequest();
        request.setIdentificador(IDENTIFICADOR);
        request.setNumeroValidacion(99);

        assertThatThrownBy(() -> tarjetaService.enrolarTarjeta(request))
                .isInstanceOf(ApiException.class)
                .hasMessage(Constantes.MSG_VALIDACION_INVALIDA);
    }

    @Test
    void consultarTarjeta_debeRetornarDatosTarjeta() {
        when(tarjetaRepository.findById(IDENTIFICADOR)).thenReturn(Optional.of(tarjetaMock));

        ConsultarTarjetaResponse response = tarjetaService.consultarTarjeta(IDENTIFICADOR);

        assertThat(response.getTitular()).isEqualTo("Daniel Casallas");
        assertThat(response.getCedula()).isEqualTo("1022426561");
        assertThat(response.getPanEnmascarado()).startsWith("123456");
    }

    @Test
    void consultarTarjeta_debeLanzarExcepcionCuandoNoExiste() {
        when(tarjetaRepository.findById(IDENTIFICADOR)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> tarjetaService.consultarTarjeta(IDENTIFICADOR))
                .isInstanceOf(ApiException.class)
                .hasMessage(Constantes.MSG_TARJETA_NO_EXISTE);
    }

    @Test
    void eliminarTarjeta_debePonerEstadoInactiva() {
        when(tarjetaRepository.findById(IDENTIFICADOR)).thenReturn(Optional.of(tarjetaMock));
        when(tarjetaRepository.save(any())).thenReturn(tarjetaMock);

        EliminarTarjetaRequest request = new EliminarTarjetaRequest();
        request.setIdentificador(IDENTIFICADOR);

        EliminarTarjetaResponse response = tarjetaService.eliminarTarjeta(request);

        assertThat(response.getCodigoRespuesta()).isEqualTo(Constantes.COD_EXITO);
        assertThat(response.getMensaje()).isEqualTo(Constantes.MSG_TARJETA_ELIMINADA);
        assertThat(tarjetaMock.getEstado()).isEqualTo(Constantes.ESTADO_TARJETA_INACTIVA);
    }

    @Test
    void eliminarTarjeta_debeLanzarExcepcionCuandoNoExiste() {
        when(tarjetaRepository.findById(IDENTIFICADOR)).thenReturn(Optional.empty());

        EliminarTarjetaRequest request = new EliminarTarjetaRequest();
        request.setIdentificador(IDENTIFICADOR);

        assertThatThrownBy(() -> tarjetaService.eliminarTarjeta(request))
                .isInstanceOf(ApiException.class)
                .hasMessage(Constantes.MSG_TARJETA_NO_ELIMINADA);
    }


    @Test
    void listarTarjetas_debeRetornarListaConPanEnmascarado() {
        when(tarjetaRepository.findAll()).thenReturn(List.of(tarjetaMock));

        List<ListarTarjetasResponse> lista = tarjetaService.listarTarjetas();

        assertThat(lista).hasSize(1);
        assertThat(lista.get(0).getPanEnmascarado()).startsWith("123456");
        assertThat(lista.get(0).getTitular()).isEqualTo("Daniel Casallas");
    }

    @Test
    void listarTarjetas_debeRetornarListaVacia() {
        when(tarjetaRepository.findAll()).thenReturn(List.of());

        List<ListarTarjetasResponse> lista = tarjetaService.listarTarjetas();

        assertThat(lista).isEmpty();
    }
}
