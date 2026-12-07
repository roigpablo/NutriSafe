package com.nutrisafe.domain;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class SemanaTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 5);

    @Test
    public void sinDatosDevuelveSieteCeros() {
        double[] resultado = Semana.kcalPorDia(new HashMap<>(), HOY);
        assertEquals(7, resultado.length);
        assertArrayEquals(new double[7], resultado, 0.001);
    }

    @Test
    public void colocaCadaDiaEnSuPosicionYRellenaLosHuecos() {
        Map<String, Double> datos = new HashMap<>();
        datos.put("2026-12-05", 1800.0);
        datos.put("2026-12-03", 2100.0);
        datos.put("2026-11-29", 500.0);
        datos.put("2026-11-28", 999.0);

        double[] resultado = Semana.kcalPorDia(datos, HOY);

        assertArrayEquals(new double[]{500, 0, 0, 0, 2100, 0, 1800}, resultado, 0.001);
    }
}