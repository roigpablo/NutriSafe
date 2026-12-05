package com.nutrisafe.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

public class NivelesTest {

    @Test
    public void sinNivelesNoHayResultado() {
        assertNull(Niveles.peor(Collections.emptyList()));
    }

    @Test
    public void todosVerdesDaVerde() {
        assertEquals(NivelSemaforo.VERDE,
                Niveles.peor(Arrays.asList(NivelSemaforo.VERDE, NivelSemaforo.VERDE)));
    }

    @Test
    public void ambarSuperaAVerde() {
        assertEquals(NivelSemaforo.AMBAR,
                Niveles.peor(Arrays.asList(NivelSemaforo.VERDE, NivelSemaforo.AMBAR)));
    }

    @Test
    public void rojoSuperaATodos() {
        assertEquals(NivelSemaforo.ROJO,
                Niveles.peor(Arrays.asList(NivelSemaforo.AMBAR, NivelSemaforo.ROJO,
                        NivelSemaforo.VERDE)));
    }

    @Test
    public void faltaDeDatosSuperaAVerde() {
        assertEquals(NivelSemaforo.GRIS,
                Niveles.peor(Arrays.asList(NivelSemaforo.VERDE, NivelSemaforo.GRIS)));
    }
}