package com.prueba.tecnica.controller;

import com.prueba.tecnica.dto.request.*;
import com.prueba.tecnica.dto.response.*;
import com.prueba.tecnica.service.TarjetaService;
import java.util.List;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tarjetas")
@RequiredArgsConstructor
@CrossOrigin("*")
public class TarjetaController {

    private final TarjetaService tarjetaService;

    @PostMapping("/crearTarjeta")
    public ResponseEntity<CrearTarjetaResponse> crearTarjeta(@Valid @RequestBody CrearTarjetaRequest request) {
        return ResponseEntity.ok(tarjetaService.crearTarjeta(request));
    }

    @PutMapping("/enrolarTarjeta")
    public ResponseEntity<EnrolarTarjetaResponse> enrolarTarjeta(@Valid @RequestBody EnrolarTarjetaRequest request) {
        return ResponseEntity.ok(tarjetaService.enrolarTarjeta(request));
    }

    @GetMapping("/consultarTarjeta")
    public ResponseEntity<ConsultarTarjetaResponse> consultarTarjeta(@RequestParam String identificador) {
        return ResponseEntity.ok(tarjetaService.consultarTarjeta(identificador));
    }

    @DeleteMapping("/eliminarTarjeta")
    public ResponseEntity<EliminarTarjetaResponse> eliminarTarjeta(@Valid @RequestBody EliminarTarjetaRequest request) {
        return ResponseEntity.ok(tarjetaService.eliminarTarjeta(request));
    }

    @GetMapping("/listarTarjetas")
    public ResponseEntity<List<ListarTarjetasResponse>> listarTarjetas() {
        return ResponseEntity.ok(tarjetaService.listarTarjetas());
    }
}
