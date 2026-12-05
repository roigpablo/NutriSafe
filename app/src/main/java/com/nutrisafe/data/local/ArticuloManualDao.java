package com.nutrisafe.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ArticuloManualDao {

    @Insert
    void insertar(ArticuloManual articulo);

    @Query("SELECT * FROM articulo_manual ORDER BY id")
    LiveData<List<ArticuloManual>> observar();

    @Query("UPDATE articulo_manual SET comprado = :comprado WHERE id = :id")
    void marcar(int id, boolean comprado);

    @Query("DELETE FROM articulo_manual WHERE id = :id")
    void eliminar(int id);
}