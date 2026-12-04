package com.nutrisafe.domain;

public final class EvaluadorDiario {

    public static final double PROPORCION_AVISO = 0.8;

    private EvaluadorDiario() {
    }

    public static Evaluacion evaluarAzucares(double totalGramos, double limiteGramos) {
        String datos = redondear(totalGramos) + " g de azúcares hoy (límite: "
                + redondear(limiteGramos) + " g)";
        if (totalGramos > limiteGramos) {
            return new Evaluacion(NivelSemaforo.ROJO,
                    "Has superado tu límite diario de azúcares: " + datos);
        }
        if (totalGramos >= limiteGramos * PROPORCION_AVISO) {
            return new Evaluacion(NivelSemaforo.AMBAR,
                    "Te acercas a tu límite diario de azúcares: " + datos);
        }
        return new Evaluacion(NivelSemaforo.VERDE, datos);
    }

    private static double redondear(double valor) {
        return Math.round(valor * 10) / 10.0;
    }
}