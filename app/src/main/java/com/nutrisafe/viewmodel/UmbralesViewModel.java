package com.nutrisafe.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.nutrisafe.data.local.AppDatabase;
import com.nutrisafe.data.local.UmbralDao;
import com.nutrisafe.data.local.UmbralUsuario;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UmbralesViewModel extends AndroidViewModel {

    private final UmbralDao dao;
    private final LiveData<UmbralUsuario> umbral;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public UmbralesViewModel(@NonNull Application application) {
        super(application);
        dao = AppDatabase.getInstance(application).umbralDao();
        umbral = dao.observar();
    }

    public LiveData<UmbralUsuario> getUmbral() {
        return umbral;
    }

    public void guardar(double verde, double rojo, double diario) {
        UmbralUsuario nuevo = new UmbralUsuario();
        nuevo.azucarVerde = verde;
        nuevo.azucarRojo = rojo;
        nuevo.azucarDiario = diario;
        executor.execute(() -> dao.guardar(nuevo));
    }

    public void restaurar() {
        executor.execute(() -> dao.guardar(new UmbralUsuario()));
    }
}