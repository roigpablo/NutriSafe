package com.nutrisafe.viewmodel;

import com.nutrisafe.data.local.ElementoCompra;
import com.nutrisafe.domain.NivelSemaforo;

public class FilaCompra {
    public final ElementoCompra elemento;
    public final NivelSemaforo nivel;

    public FilaCompra(ElementoCompra elemento, NivelSemaforo nivel) {
        this.elemento = elemento;
        this.nivel = nivel;
    }
}