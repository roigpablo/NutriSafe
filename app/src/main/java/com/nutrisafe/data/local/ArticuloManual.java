package com.nutrisafe.data.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "articulo_manual")
public class ArticuloManual {
    @PrimaryKey(autoGenerate = true)
    public int id;

    @NonNull
    public String nombre = "";

    public boolean comprado;
}