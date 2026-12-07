package com.nutrisafe.viewmodel;

import com.nutrisafe.domain.NivelSemaforo;

public class FilaCompra {
    public final boolean cabecera;
    public final boolean manual;
    public final String codigoBarras;
    public final int idManual;
    public final String texto;
    public final boolean comprado;
    public final NivelSemaforo nivel;

    private FilaCompra(boolean cabecera, boolean manual, String codigoBarras, int idManual,
                       String texto, boolean comprado, NivelSemaforo nivel) {
        this.cabecera = cabecera;
        this.manual = manual;
        this.codigoBarras = codigoBarras;
        this.idManual = idManual;
        this.texto = texto;
        this.comprado = comprado;
        this.nivel = nivel;
    }

    public static FilaCompra cabecera(String texto) {
        return new FilaCompra(true, false, null, 0, texto, false, null);
    }

    public static FilaCompra deProducto(String codigoBarras, String texto, boolean comprado,
                                        NivelSemaforo nivel) {
        return new FilaCompra(false, false, codigoBarras, 0, texto, comprado, nivel);
    }

    public static FilaCompra deArticulo(int idManual, String texto, boolean comprado) {
        return new FilaCompra(false, true, null, idManual, texto, comprado, null);
    }
}