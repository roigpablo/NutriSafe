package com.nutrisafe.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;

import com.nutrisafe.data.local.Alimento;
import com.nutrisafe.data.local.AlimentoDao;
import com.nutrisafe.data.local.AppDatabase;
import com.nutrisafe.data.local.CompraMarcada;
import com.nutrisafe.data.local.ElementoCompra;
import com.nutrisafe.data.local.PlanDao;
import com.nutrisafe.data.local.UmbralUsuario;
import com.nutrisafe.data.local.Usuario;
import com.nutrisafe.domain.Etiquetas;
import com.nutrisafe.domain.NivelSemaforo;
import com.nutrisafe.domain.SemaforoService;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CompraViewModel extends AndroidViewModel {

    private final PlanDao planDao;
    private final AlimentoDao alimentoDao;
    private final LiveData<List<ElementoCompra>> compra;
    private final LiveData<Usuario> perfil;
    private final LiveData<UmbralUsuario> umbral;
    private final MediatorLiveData<List<FilaCompra>> filas = new MediatorLiveData<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public CompraViewModel(@NonNull Application application) {
        super(application);
        AppDatabase db = AppDatabase.getInstance(application);
        planDao = db.planDao();
        alimentoDao = db.alimentoDao();
        compra = planDao.observarCompra();
        perfil = db.usuarioDao().observarPerfil();
        umbral = db.umbralDao().observar();

        filas.addSource(compra, lista -> recalcular());
        filas.addSource(perfil, u -> recalcular());
        filas.addSource(umbral, t -> recalcular());
    }

    public LiveData<List<FilaCompra>> getFilas() {
        return filas;
    }

    public void marcar(String codigoBarras, boolean comprado) {
        CompraMarcada marca = new CompraMarcada();
        marca.codigoBarras = codigoBarras;
        marca.comprado = comprado;
        executor.execute(() -> planDao.marcar(marca));
    }

    private void recalcular() {
        List<ElementoCompra> lista = compra.getValue();
        if (lista == null) {
            return;
        }
        Usuario usuario = perfil.getValue();
        UmbralUsuario umbralActual = umbral.getValue();
        executor.execute(() -> {
            List<FilaCompra> resultado = new ArrayList<>();
            for (ElementoCompra elemento : lista) {
                resultado.add(new FilaCompra(elemento, nivelDe(elemento, usuario, umbralActual)));
            }
            filas.postValue(resultado);
        });
    }

    private NivelSemaforo nivelDe(ElementoCompra elemento, Usuario usuario, UmbralUsuario umbral) {
        if (usuario == null) {
            return NivelSemaforo.GRIS;
        }
        Alimento alimento = alimentoDao.buscarPorCodigo(elemento.codigoBarras);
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