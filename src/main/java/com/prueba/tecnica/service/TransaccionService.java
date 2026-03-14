package com.prueba.tecnica.service;

import com.prueba.tecnica.dto.request.*;
import com.prueba.tecnica.dto.response.*;
import com.prueba.tecnica.entity.Transaccion;

import java.util.List;

public interface TransaccionService {
    CrearTransaccionResponse crearTransaccion(CrearTransaccionRequest request);
    AnularTransaccionResponse anularTransaccion(AnularTransaccionRequest request);
    List<Transaccion> listarTransacciones();
}
