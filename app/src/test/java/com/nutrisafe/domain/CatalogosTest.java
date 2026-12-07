package com.nutrisafe.domain;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;

public class CatalogosTest {

    @Test
    public void cadaAlergenoTieneSuNombre() {
        assertEquals(Alergenos.TAGS.length, Alergenos.NOMBRES.length);
    }

    @Test
    public void cadaCondicionTieneSuNombre() {
        assertEquals(Condiciones.IDS.length, Condiciones.NOMBRES.length);
    }

    @Test
    public void lasClavesNoSeRepiten() {
        assertEquals(Alergenos.TAGS.length, new HashSet<>(Arrays.asList(Alergenos.TAGS)).size());
        assertEquals(Condiciones.IDS.length, new HashSet<>(Arrays.asList(Condiciones.IDS)).size());
    }
}