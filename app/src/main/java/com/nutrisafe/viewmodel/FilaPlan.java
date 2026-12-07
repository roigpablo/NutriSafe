package com.nutrisafe.viewmodel;

import com.nutrisafe.data.local.ItemPlan;
import com.nutrisafe.domain.NivelSemaforo;

public class FilaPlan {

    public enum Tipo { DIA, FRANJA, PRODUCTO }

    public final Tipo tipo;
    public final String texto;
    public final NivelSemaforo nivel;
    public final ItemPlan item;

    private FilaPlan(Tipo tipo, String texto, NivelSemaforo nivel, ItemPlan item) {
        this.tipo = tipo;
        this.texto = texto;
        this.nivel = nivel;
        this.item = item;
    }

    public static FilaPlan dia(String texto) {
        return new FilaPlan(Tipo.DIA, texto, null, null);
    }

    public static FilaPlan franja(String texto, NivelSemaforo nivel) {
        return new FilaPlan(Tipo.FRANJA, texto, nivel, null);
    }

    public static FilaPlan producto(String texto, NivelSemaforo nivel, ItemPlan item) {
        return new FilaPlan(Tipo.PRODUCTO, texto, nivel, item);
    }
}