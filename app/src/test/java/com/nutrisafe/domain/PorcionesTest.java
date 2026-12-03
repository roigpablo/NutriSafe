package com.nutrisafe.domain;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class PorcionesTest {

    @Test
    public void cienGramosDevuelveElValorDelProducto() {
        assertEquals(539.0, Porciones.cantidad(539.0, 100.0), 0.001);
    }

    @Test
    public void quinceGramosEscalanProporcionalmente() {
        assertEquals(80.85, Porciones.cantidad(539.0, 15.0), 0.001);
    }

    @Test
    public void datoAusenteCuentaComoCero() {
        assertEquals(0.0, Porciones.cantidad(null, 50.0), 0.001);
    }
}