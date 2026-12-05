package com.nutrisafe.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;

import com.nutrisafe.data.local.Alimento;
import com.nutrisafe.data.local.AlimentoDao;
import com.nutrisafe.data.local.AppDatabase;
import com.nutrisafe.data.local.ArticuloManual;
import com.nutrisafe.data.local.ArticuloManualDao;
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
    private final ArticuloManualDao articuloDao;
    private final LiveData<List<ElementoCompra>> compra;
    private final LiveData<List<ArticuloManual>> manuales;
    private final LiveData<Usuario> perfil;
    private final LiveData<UmbralUsuario> umbral;
    private final MediatorLiveData<List<FilaCompra>> filas = new MediatorLiveData<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public CompraViewModel(@NonNull Application application) {
        super(application);
        AppDatabase db = AppDatabase.getInstance(application);
        planDao = db.planDao();
        alimentoDao = db.alimentoDao();
        articuloDao = db.articuloManualDao();
        compra = planDao.observarCompra();
        manuales = articuloDao.observar();
        perfil = db.usuarioDao().observarPerfil();
        umbral = db.umbralDao().observar();

        filas.addSource(compra, lista -> recalcular());
        filas.addSource(manuales, lista -> recalcular());
        filas.addSource(perfil, u -> recalcular());
        filas.addSource(umbral, t -> recalcular());
    }

    public LiveData<List<FilaCompra>> getFilas() {
        return filas;
    }

    public void marcar(FilaCompra fila, boolean comprado) {
        if (fila.manual) {
            executor.execute(() -> articuloDao.marcar(fila.idManual, comprado));
            return;
        }
        CompraMarcada marca = new CompraMarcada();
        marca.codigoBarras = fila.codigoBarras;
        marca.comprado = comprado;
        executor.execute(() -> planDao.marcar(marca));
    }

    public void anadirArticulo(String nombre) {
        ArticuloManual articulo = new ArticuloManual();
        articulo.nombre = nombre;
        executor.execute(() -> articuloDao.insertar(articulo));
    }

    public void eliminarArticulo(int id) {
        executor.execute(() -> articuloDao.eliminar(id));
    }

    private void recalcular() {
        List<ElementoCompra> productos = compra.getValue();
        List<ArticuloManual> articulos = manuales.getValue();
        if (productos == null || articulos == null) {
            return;
        }
        Usuario usuario = perfil.getValue();
        UmbralUsuario umbralActual = umbral.getValue();
        executor.execute(() -> {
            List<FilaCompra> pendientes = new ArrayList<>();
            List<FilaCompra> compradas = new ArrayList<>();
            for (ElementoCompra e : productos) {
                String nombre = e.nombre != null ? e.nombre : e.codigoBarras;
                FilaCompra fila = FilaCompra.deProducto(e.codigoBarras,
                        nombre + " · " + Math.round(e.gramos) + " g", e.comprado,
                        nivelDe(e, usuario, umbralActual));
                (e.comprado ? compradas : pendientes).add(fila);
            }
            for (ArticuloManual a : articulos) {
                FilaCompra fila = FilaCompra.deArticulo(a.id, a.nombre, a.comprado);
                (a.comprado ? compradas : pendientes).add(fila);
            }

            List<FilaCompra> resultado = new ArrayList<>(pendientes);
            if (!compradas.isEmpty()) {
                resultado.add(FilaCompra.cabecera("Comprado"));
                resultado.addAll(compradas);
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