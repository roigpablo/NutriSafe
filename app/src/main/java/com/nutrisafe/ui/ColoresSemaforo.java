package com.nutrisafe.ui;

import com.nutrisafe.domain.NivelSemaforo;

public final class ColoresSemaforo {

    private static final int ROJO = 0xFFD32F2F;
    private static final int AMBAR = 0xFFF57C00;
    private static final int VERDE = 0xFF2E7D32;
    private static final int GRIS = 0xFF757575;

    private ColoresSemaforo() {
    }

    public static int color(NivelSemaforo nivel) {
        if (nivel == null) {
            return GRIS;
        }
        switch (nivel) {
            case ROJO:
                return ROJO;
            case AMBAR:
                return AMBAR;
            case VERDE:
                return VERDE;
            default:
                return GRIS;
        }
    }

    public static String texto(NivelSemaforo nivel) {
        if (nivel == null) {
            return "SIN DATOS";
        }
        switch (nivel) {
            case ROJO:
                return "ROJO";
            case AMBAR:
                return "ÁMBAR";
            case VERDE:
                return "VERDE";
            default:
                return "SIN DATOS";
        }
    }
}