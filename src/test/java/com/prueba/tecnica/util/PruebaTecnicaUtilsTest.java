package com.prueba.tecnica.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

class PruebaTecnicaUtilsTest {

    @Test
    void generateHash_debeRetornarHashDe64Caracteres() {
        String hash = PruebaTecnicaUtils.generateHash("1234567890123456", LocalDate.of(2026, 3, 14));
        assertThat(hash).isNotNull().hasSize(64);
    }

    @Test
    void generateHash_mismoInputMismoHash() {
        String pan = "1234567890123456";
        LocalDate fecha = LocalDate.of(2026, 3, 14);
        assertThat(PruebaTecnicaUtils.generateHash(pan, fecha)).isEqualTo(PruebaTecnicaUtils.generateHash(pan, fecha));
    }

    @Test
    void generateHash_diferenteFechaHashDistinto() {
        String pan = "1234567890123456";
        String hash1 = PruebaTecnicaUtils.generateHash(pan, LocalDate.of(2026, 3, 14));
        String hash2 = PruebaTecnicaUtils.generateHash(pan, LocalDate.of(2026, 3, 15));
        assertThat(hash1).isNotEqualTo(hash2);
    }

    @ParameterizedTest
    @ValueSource(strings = {"1234567890123456", "12345678901234567", "123456789012345678"})
    void maskPan_debeEnmascararCorrectamente(String pan) {
        String masked = PruebaTecnicaUtils.maskPan(pan);
        assertThat(masked).startsWith(pan.substring(0, 6));
        assertThat(masked).endsWith(pan.substring(pan.length() - 4));
        assertThat(masked).contains("*");
        assertThat(masked).hasSize(pan.length());
    }

    @Test
    void maskPan_pan16digitos() {
        String masked = PruebaTecnicaUtils.maskPan("1234567890123456");
        assertThat(masked).isEqualTo("123456******3456");
    }

    @Test
    void generateValidationNumber_debeEstarEntre1y100() {
        for (int i = 0; i < 100; i++) {
            int numero = PruebaTecnicaUtils.generateValidationNumber();
            assertThat(numero).isBetween(1, 100);
        }
    }
}
