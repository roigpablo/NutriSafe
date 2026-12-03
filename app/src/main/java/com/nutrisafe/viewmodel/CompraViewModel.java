package com.nutrisafe.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.nutrisafe.data.local.AppDatabase;
import com.nutrisafe.data.local.CompraMarcada;
import com.nutrisafe.data.local.ElementoCompra;
import com.nutrisafe.data.local.PlanDao;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CompraViewModel extends AndroidViewModel {

    private final PlanDao dao;
    private final LiveData<List<ElementoCompra>> compra;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public CompraViewModel(@NonNull Application application) {
        super(application);
        dao = AppDatabase.getInstance(application).planDao();
        compra = dao.observarCompra();
    }

    public LiveData<List<ElementoCompra>> getCompra() {
        return compra;
    }

    public void marcar(String codigoBarras, boolean comprado) {
        CompraMarcada marca = new CompraMarcada();
        marca.codigoBarras = codigoBarras;
        marca.comprado = comprado;
        executor.execute(() -> dao.marcar(marca));
    }
}