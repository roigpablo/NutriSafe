package com.nutrisafe.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface PlanDao {
    @Insert
    void insertar(ItemPlan item);

    @Query("SELECT * FROM item_plan ORDER BY dia, comida, id")
    LiveData<List<ItemPlan>> observarPlan();

    @Query("DELETE FROM item_plan WHERE id = :id")
    void eliminar(int id);

    @Query("DELETE FROM item_plan")
    void vaciarPlan();

    @Query("SELECT p.codigoBarras AS codigoBarras, p.nombre AS nombre, "
            + "SUM(p.gramos) AS gramos, COALESCE(m.comprado, 0) AS comprado "
            + "FROM item_plan p LEFT JOIN compra_marcada m ON m.codigoBarras = p.codigoBarras "
            + "GROUP BY p.codigoBarras ORDER BY p.nombre")
    LiveData<List<ElementoCompra>> observarCompra();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void marcar(CompraMarcada marca);

    @Query("DELETE FROM compra_marcada")
    void vaciarMarcas();
}