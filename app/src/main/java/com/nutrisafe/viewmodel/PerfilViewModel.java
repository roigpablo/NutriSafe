package com.nutrisafe.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.nutrisafe.data.local.Alergeno;
import com.nutrisafe.data.local.AppDatabase;
import com.nutrisafe.data.local.CatalogoDao;
import com.nutrisafe.data.local.Condicion;
import com.nutrisafe.data.local.Usuario;
import com.nutrisafe.data.local.UsuarioDao;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PerfilViewModel extends AndroidViewModel {

    private final UsuarioDao dao;
    private final LiveData<Usuario> perfil;
    private final LiveData<List<Condicion>> condiciones;
    private final LiveData<List<Alergeno>> alergenos;
    private final LiveData<List<String>> condicionesUsuario;
    private final LiveData<List<String>> alergenosUsuario;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public PerfilViewModel(@NonNull Application application) {
        super(application);
        AppDatabase db = AppDatabase.getInstance(application);
        dao = db.usuarioDao();
        CatalogoDao catalogo = db.catalogoDao();
        perfil = dao.observarPerfil();
        condiciones = catalogo.observarCondiciones();
        alergenos = catalogo.observarAlergenos();
        condicionesUsuario = dao.observarCondicionesUsuario();
        alergenosUsuario = dao.observarAlergenosUsuario();
    }

    public LiveData<Usuario> getPerfil() {
        return perfil;
    }

    public LiveData<List<Condicion>> getCondiciones() {
        return condiciones;
    }

    public LiveData<List<Alergeno>> getAlergenos() {
        return alergenos;
    }

    public LiveData<List<String>> getCondicionesUsuario() {
        return condicionesUsuario;
    }

    public LiveData<List<String>> getAlergenosUsuario() {
        return alergenosUsuario;
    }

    public void guardar(Usuario usuario, List<String> condiciones, List<String> alergenos) {
        executor.execute(() -> dao.guardarPerfil(usuario, condiciones, alergenos));
    }
}