package com.nutrisafe.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Query;

import java.util.List;

@Dao
public interface CatalogoDao {

    @Query("SELECT * FROM condicion ORDER BY rowid")
    LiveData<List<Condicion>> observarCondiciones();

    @Query("SELECT * FROM alergeno ORDER BY rowid")
    LiveData<List<Alergeno>> observarAlergenos();
}