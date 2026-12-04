package com.nutrisafe.data.local;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "umbral_usuario")
public class UmbralUsuario {
    public static final int ID_UNICO = 1;
    public static final double VERDE_POR_DEFECTO = 5.0;
    public static final double ROJO_POR_DEFECTO = 22.5;
    public static final double DIARIO_POR_DEFECTO = 50.0;

    @PrimaryKey
    public int id = ID_UNICO;

    public double azucarVerde = VERDE_POR_DEFECTO;
    public double azucarRojo = ROJO_POR_DEFECTO;

    @ColumnInfo(defaultValue = "50")
    public double azucarDiario = DIARIO_POR_DEFECTO;
}