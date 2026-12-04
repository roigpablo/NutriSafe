package com.nutrisafe.domain;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class EvaluadorDiarioTest {

    @Test
    public void pocoAzucarEsVerde() {
        assertEquals(NivelSemaforo.VERDE, EvaluadorDiario.evaluarAzucares(10.0, 50.0).nivel);
    }

    @Test
    public void cercaDelLimiteEsAmbar() {
        assertEquals(NivelSemaforo.AMBAR, EvaluadorDiario.evaluarAzucares(42.0, 50.0).nivel);
    }

    @Test
    public void exactamenteElLimiteSigueSiendoAmbar() {
        assertEquals(NivelSemaforo.AMBAR, EvaluadorDiario.evaluarAzucares(50.0, 50.0).nivel);
    }

    @Test
    public void superarElLimiteEsRojo() {
        assertEquals(NivelSemaforo.ROJO, EvaluadorDiario.evaluarAzucares(56.3, 50.0).nivel);
    }
}