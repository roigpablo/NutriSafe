package com.nutrisafe.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;

import com.nutrisafe.data.local.AppDatabase;
import com.nutrisafe.data.local.ItemPlan;
import com.nutrisafe.data.local.PlanDao;
import com.nutrisafe.data.local.UmbralUsuario;
import com.nutrisafe.data.local.Usuario;
import com.nutrisafe.domain.NivelSemaforo;
import com.nutrisafe.domain.Niveles;
import com.nutrisafe.domain.Plan;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PlanViewModel extends AndroidViewModel {

    private final PlanDao dao;
    private final ValoradorProductos valorador;
    private final LiveData<List<ItemPlan>> plan;
    private final LiveData<Usuario> perfil;
    private final LiveData<UmbralUsuario> umbral;
    private final MediatorLiveData<List<FilaPlan>> filas = new MediatorLiveData<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public PlanViewModel(@NonNull Application application) {
        super(application);
        AppDatabase db = AppDatabase.getInstance(application);
        dao = db.planDao();
        valorador = new ValoradorProductos(db.alimentoDao());
        plan = dao.observarPlan();
        perfil = db.usuarioDao().observarPerfil();
        umbral = db.umbralDao().observar();

        filas.addSource(plan, lista -> recalcular());
        filas.addSource(perfil, u -> recalcular());
        filas.addSource(umbral, t -> recalcular());
    }

    public LiveData<List<FilaPlan>> getFilas() {
        return filas;
    }

    public void eliminar(int id) {
        executor.execute(() -> dao.eliminar(id));
    }

    public void vaciar() {
        executor.execute(() -> {
            dao.vaciarPlan();
            dao.vaciarMarcas();
        });
    }

    private void recalcular() {
        List<ItemPlan> items = plan.getValue();
        if (items == null) {
            return;
        }
        Usuario usuario = perfil.getValue();
        UmbralUsuario umbralActual = umbral.getValue();
        executor.execute(() -> filas.postValue(construir(items, usuario, umbralActual)));
    }

    private List<FilaPlan> construir(List<ItemPlan> items, Usuario usuario, UmbralUsuario umbral) {
        Map<String, NivelSemaforo> niveles = new HashMap<>();
        List<FilaPlan> resultado = new ArrayList<>();

        for (int dia = 0; dia < Plan.DIAS.length; dia++) {
            double kcalDia = 0;
            for (ItemPlan item : items) {
                if (item.dia == dia) {
                    kcalDia += item.kcal;
                }
            }
            int tamanoAntes = resultado.size();
            resultado.add(null);

            for (int comida = 0; comida < Plan.COMIDAS.length; comida++) {
                double kcalFranja = 0;
                List<NivelSemaforo> nivelesFranja = new ArrayList<>();
                List<FilaPlan> productos = new ArrayList<>();
                for (ItemPlan item : items) {
                    if (item.dia != dia || item.comida != comida) {
                        continue;
                    }
                    NivelSemaforo nivel = niveles.get(item.codigoBarras);
                    if (nivel == null) {
                        nivel = valorador.nivel(item.codigoBarras, usuario, umbral);
                        niveles.put(item.codigoBarras, nivel);
                    }
                    String nombre = item.nombre != null ? item.nombre : item.codigoBarras;
                    productos.add(FilaPlan.producto(
                            nombre + " · " + Math.round(item.gramos) + " g", nivel, item));
                    nivelesFranja.add(nivel);
                    kcalFranja += item.kcal;
                }
                if (productos.isEmpty()) {
                    continue;
                }
                resultado.add(FilaPlan.franja(Plan.COMIDAS[comida] + " · "
                        + Math.round(kcalFranja) + " kcal", Niveles.peor(nivelesFranja)));
                resultado.addAll(productos);
            }

            if (resultado.size() == tamanoAntes + 1) {
                resultado.remove(tamanoAntes);
            } else {
                resultado.set(tamanoAntes, FilaPlan.dia(Plan.DIAS[dia].toUpperCase(Locale.ROOT)
                        + " · " + Math.round(kcalDia) + " kcal"));
            }
        }
        return resultado;
    }
}