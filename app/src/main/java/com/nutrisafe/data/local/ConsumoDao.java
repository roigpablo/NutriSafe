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

    @Query("SELECT * FROM consumo_diario WHERE fecha = :fecha ORDER BY id")
    LiveData<List<ConsumoDiario>> observarDia(String fecha);

    @Query("SELECT fecha, SUM(kcal) AS kcal FROM consumo_diario "
            + "WHERE fecha >= :desde GROUP BY fecha ORDER BY fecha")
    LiveData<List<KcalDia>> observarDesde(String desde);

    @Query("DELETE FROM consumo_diario WHERE id = :id")
    void eliminar(int id);
}