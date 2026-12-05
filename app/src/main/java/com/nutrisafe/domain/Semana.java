package com.nutrisafe.domain;

import java.time.LocalDate;
import java.util.Map;

public final class Semana {

    public static final int DIAS = 7;

    private Semana() {
    }

    public static double[] kcalPorDia(Map<String, Double> kcalPorFecha, LocalDate hoy) {
        double[] resultado = new double[DIAS];
        for (int i = 0; i < DIAS; i++) {
            LocalDate dia = hoy.minusDays(DIAS - 1 - i);
            Double kcal = kcalPorFecha.get(dia.toString());
            resultado[i] = kcal != null ? kcal : 0;
        }
        return resultado;
    }
}