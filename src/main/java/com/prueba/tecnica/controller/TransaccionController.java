package com.prueba.tecnica.controller;

import com.prueba.tecnica.dto.request.*;
import com.prueba.tecnica.dto.response.*;
import com.prueba.tecnica.entity.Transaccion;
import com.prueba.tecnica.service.TransaccionService;
import java.util.List;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transacciones")
@RequiredArgsConstructor
@CrossOrigin("*")
public class TransaccionController {

    private final TransaccionService transaccionService;

    @PostMapping("/crearTransaccion")
    public ResponseEntity<CrearTransaccionResponse> crearTransaccion(@Valid @RequestBody CrearTransaccionRequest request) {
        return ResponseEntity.ok(transaccionService.crearTransaccion(request));
    }

    @PutMapping("/anularTransaccion")
    public ResponseEntity<AnularTransaccionResponse> anularTransaccion(@Valid @RequestBody AnularTransaccionRequest request) {
        return ResponseEntity.ok(transaccionService.anularTransaccion(request));
    }

    @GetMapping("/listarTransacciones")
    public ResponseEntity<List<Transaccion>> listarTransacciones() {
        return ResponseEntity.ok(transaccionService.listarTransacciones());
    }
}
