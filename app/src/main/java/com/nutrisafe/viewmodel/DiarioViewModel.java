package com.nutrisafe.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.nutrisafe.data.local.AppDatabase;
import com.nutrisafe.data.local.ConsumoDao;
import com.nutrisafe.data.local.ConsumoDiario;
import com.nutrisafe.data.local.KcalDia;
import com.nutrisafe.data.local.UmbralUsuario;
import com.nutrisafe.data.local.Usuario;
import com.nutrisafe.domain.Semana;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DiarioViewModel extends AndroidViewModel {

    private final ConsumoDao dao;
    private final LiveData<List<ConsumoDiario>> consumos;
    private final LiveData<List<KcalDia>> semana;
    private final LiveData<Usuario> perfil;
    private final LiveData<UmbralUsuario> umbral;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public DiarioViewModel(@NonNull Application application) {
        super(application);
        AppDatabase db = AppDatabase.getInstance(application);
        dao = db.consumoDao();
        LocalDate hoy = LocalDate.now();
        consumos = dao.observarDia(hoy.toString());
        semana = dao.observarDesde(hoy.minusDays(Semana.DIAS - 1).toString());
        perfil = db.usuarioDao().observarPerfil();
        umbral = db.umbralDao().observar();
    }

    public LiveData<List<ConsumoDiario>> getConsumos() {
        return consumos;
    }

    public LiveData<List<KcalDia>> getSemana() {
        return semana;
    }

    public LiveData<Usuario> getPerfil() {
        return perfil;
    }

    public LiveData<UmbralUsuario> getUmbral() {
        return umbral;
    }

    public void eliminar(int id) {
        executor.execute(() -> dao.eliminar(id));
    }
}