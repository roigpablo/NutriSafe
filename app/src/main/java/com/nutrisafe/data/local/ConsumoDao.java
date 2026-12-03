package com.nutrisafe.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ConsumoDao {
    @Insert
    void insertar(ConsumoDiario consumo);

    @Query("SELECT * FROM consumo_diario WHERE fecha = :fecha ORDER BY id DESC")
    LiveData<List<ConsumoDiario>> observarDia(String fecha);

    @Query("DELETE FROM consumo_diario WHERE id = :id")
    void eliminar(int id);
}