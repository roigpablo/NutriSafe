package com.nutrisafe.viewmodel;

import com.nutrisafe.data.local.Alimento;
import com.nutrisafe.data.local.AlimentoDao;
import com.nutrisafe.data.local.UmbralUsuario;
import com.nutrisafe.data.local.Usuario;
import com.nutrisafe.domain.Etiquetas;
import com.nutrisafe.domain.NivelSemaforo;
import com.nutrisafe.domain.SemaforoService;

public class ValoradorProductos {

    private final AlimentoDao alimentoDao;

    public ValoradorProductos(AlimentoDao alimentoDao) {
        this.alimentoDao = alimentoDao;
    }

    public NivelSemaforo nivel(String codigoBarras, Usuario usuario, UmbralUsuario umbral) {
        if (usuario == null) {
            return NivelSemaforo.GRIS;
        }
        Alimento alimento = alimentoDao.buscarPorCodigo(codigoBarras);
        if (alimento == null) {
            return NivelSemaforo.GRIS;
        }
        double verde = umbral != null ? umbral.azucarVerde : UmbralUsuario.VERDE_POR_DEFECTO;
        double rojo = umbral != null ? umbral.azucarRojo : UmbralUsuario.ROJO_POR_DEFECTO;
        return SemaforoService.evaluar(
                usuario.celiaco, usuario.diabetico, Etiquetas.separar(usuario.alergenos),
                alimento.alergenos, alimento.trazas, alimento.ingredientes,
                alimento.azucares100g, verde, rojo).nivel;
    }
}