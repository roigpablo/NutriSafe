package com.nutrisafe.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.nutrisafe.data.ProductoRepository;
import com.nutrisafe.data.local.Alimento;
import com.nutrisafe.data.local.AppDatabase;
import com.nutrisafe.data.local.ConsumoDao;
import com.nutrisafe.data.local.ConsumoDiario;
import com.nutrisafe.data.local.ItemPlan;
import com.nutrisafe.data.local.PlanDao;
import com.nutrisafe.data.local.UmbralUsuario;
import com.nutrisafe.data.local.Usuario;
import com.nutrisafe.domain.Evaluacion;
import com.nutrisafe.domain.Porciones;
import com.nutrisafe.domain.SemaforoService;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ConsultaViewModel extends AndroidViewModel {

    private final ProductoRepository repositorio;
    private final ConsumoDao consumoDao;
    private final PlanDao planDao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final LiveData<Usuario> perfil;
    private final LiveData<UmbralUsuario> umbral;
    private final MutableLiveData<Alimento> alimento = new MutableLiveData<>();
    private final MutableLiveData<String> mensaje = new MutableLiveData<>();
    private final MutableLiveData<Boolean> cargando = new MutableLiveData<>(false);
    private final MediatorLiveData<Evaluacion> evaluacion = new MediatorLiveData<>();

    public ConsultaViewModel(@NonNull Application application) {
        super(application);
        repositorio = new ProductoRepository(application);
        AppDatabase db = AppDatabase.getInstance(application);
        consumoDao = db.consumoDao();
        planDao = db.planDao();
        perfil = db.usuarioDao().observarPerfil();
        umbral = db.umbralDao().observar();

        evaluacion.addSource(alimento, a -> recalcular());
        evaluacion.addSource(perfil, u -> recalcular());
        evaluacion.addSource(umbral, t -> recalcular());
    }

    public LiveData<Alimento> getAlimento() {
        return alimento;
    }

    public LiveData<String> getMensaje() {
        return mensaje;
    }

    public LiveData<Boolean> getCargando() {
        return cargando;
    }

    public LiveData<Evaluacion> getEvaluacion() {
        return evaluacion;
    }

    public void buscar(String codigo) {
        cargando.setValue(true);
        mensaje.setValue(null);
        repositorio.obtenerProducto(codigo, new ProductoRepository.Callback() {
            @Override
            public void onExito(Alimento resultado) {
                cargando.setValue(false);
                alimento.setValue(resultado);
            }

            @Override
            public void onNoEncontrado() {
                cargando.setValue(false);
                alimento.setValue(null);
                mensaje.setValue("Producto no encontrado en Open Food Facts");
            }

            @Override
            public void onError(String texto) {
                cargando.setValue(false);
                alimento.setValue(null);
                mensaje.setValue(texto);
            }
        });
    }

    public boolean anadirAlDiario(double gramos) {
        Alimento a = alimento.getValue();
        if (a == null || a.kcal100g == null) {
            return false;
        }
        ConsumoDiario consumo = new ConsumoDiario();
        consumo.codigoBarras = a.codigoBarras;
        consumo.nombre = a.nombre;
        consumo.gramos = gramos;
        consumo.kcal = Porciones.cantidad(a.kcal100g, gramos);
        consumo.proteinas = Porciones.cantidad(a.proteinas100g, gramos);
        consumo.hidratos = Porciones.cantidad(a.carbohidratos100g, gramos);
        consumo.grasas = Porciones.cantidad(a.grasas100g, gramos);
        consumo.fecha = LocalDate.now().toString();
        executor.execute(() -> consumoDao.insertar(consumo));
        return true;
    }

    public boolean anadirAlPlan(double gramos, int dia, int comida) {
        Alimento a = alimento.getValue();
        if (a == null) {
            return false;
        }
        ItemPlan item = new ItemPlan();
        item.dia = dia;
        item.comida = comida;
        item.codigoBarras = a.codigoBarras;
        item.nombre = a.nombre;
        item.gramos = gramos;
        item.kcal = Porciones.cantidad(a.kcal100g, gramos);
        executor.execute(() -> planDao.insertar(item));
        return true;
    }

    private void recalcular() {
        Alimento a = alimento.getValue();
        Usuario u = perfil.getValue();
        if (a == null || u == null) {
            evaluacion.setValue(null);
            return;
        }
        UmbralUsuario t = umbral.getValue();
        double verde = t != null ? t.azucarVerde : UmbralUsuario.VERDE_POR_DEFECTO;
        double rojo = t != null ? t.azucarRojo : UmbralUsuario.ROJO_POR_DEFECTO;
        evaluacion.setValue(SemaforoService.evaluar(
                u.celiaco, u.diabetico, separar(u.alergenos),
                a.alergenos, a.trazas, a.ingredientes, a.azucares100g, verde, rojo));
    }

    private List<String> separar(String csv) {
        if (csv == null || csv.isEmpty()) {
            return Collections.emptyList();
        }
        return Arrays.asList(csv.split(","));
    }
}