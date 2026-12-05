package com.nutrisafe.domain;

import java.util.List;

public final class Niveles {

    private Niveles() {
    }

    public static NivelSemaforo peor(List<NivelSemaforo> niveles) {
        NivelSemaforo peor = null;
        for (NivelSemaforo nivel : niveles) {
            if (peor == null || nivel.compareTo(peor) > 0) {
                peor = nivel;
            }
        }
        return peor;
    }
}