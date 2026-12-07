package com.nutrisafe.data.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "compra_marcada")
public class CompraMarcada {
    @PrimaryKey
    @NonNull
    public String codigoBarras = "";

    public boolean comprado;
}