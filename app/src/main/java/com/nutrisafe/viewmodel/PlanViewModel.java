package com.nutrisafe.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.nutrisafe.data.local.AppDatabase;
import com.nutrisafe.data.local.ItemPlan;
import com.nutrisafe.data.local.PlanDao;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PlanViewModel extends AndroidViewModel {

    private final PlanDao dao;
    private final LiveData<List<ItemPlan>> plan;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public PlanViewModel(@NonNull Application application) {
        super(application);
        dao = AppDatabase.getInstance(application).planDao();
        plan = dao.observarPlan();
    }

    public LiveData<List<ItemPlan>> getPlan() {
        return plan;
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
}