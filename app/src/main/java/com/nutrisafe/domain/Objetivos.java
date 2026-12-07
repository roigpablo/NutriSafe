package com.nutrisafe.domain;

public final class Objetivos {

    public static final int MANTENER = 0;
    public static final int PERDER = 1;
    public static final int GANAR = 2;

    public static final String[] NOMBRES = {
            "Mantener peso", "Perder peso (-15 %)", "Ganar peso (+10 %)"
    };

    private static final double[] AJUSTES = {0.0, -0.15, 0.10};

    private Objetivos() {
    }

    public static int calorias(int mantenimiento, int objetivo) {
        if (objetivo < 0 || objetivo >= AJUSTES.length) {
            return mantenimiento;
        }
        return (int) Math.round(mantenimiento * (1 + AJUSTES[objetivo]));
    }
}