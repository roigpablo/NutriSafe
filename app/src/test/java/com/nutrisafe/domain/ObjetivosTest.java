package com.nutrisafe.domain;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ObjetivosTest {

    @Test
    public void mantenerNoCambiaLasCalorias() {
        assertEquals(2000, Objetivos.calorias(2000, Objetivos.MANTENER));
    }

    @Test
    public void perderPesoReduceUnQuinceporCiento() {
        assertEquals(1700, Objetivos.calorias(2000, Objetivos.PERDER));
    }

    @Test
    public void ganarPesoAumentaUnDiezPorCiento() {
        assertEquals(2200, Objetivos.calorias(2000, Objetivos.GANAR));
    }

    @Test
    public void unObjetivoDesconocidoDevuelveElMantenimiento() {
        assertEquals(2000, Objetivos.calorias(2000, 7));
    }
}