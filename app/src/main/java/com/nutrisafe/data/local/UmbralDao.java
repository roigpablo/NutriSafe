package com.nutrisafe.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

@Dao
public interface UmbralDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void guardar(UmbralUsuario umbral);

    @Query("SELECT * FROM umbral_usuario WHERE id = 1")
    LiveData<UmbralUsuario> observar();
}