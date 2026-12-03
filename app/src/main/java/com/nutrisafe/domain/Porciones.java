package com.nutrisafe.domain;

public final class Porciones {

    private Porciones() {
    }

    public static double cantidad(Double por100g, double gramos) {
        return por100g == null ? 0.0 : por100g * gramos / 100.0;
    }
}