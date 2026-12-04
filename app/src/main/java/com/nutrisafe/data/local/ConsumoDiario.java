package com.nutrisafe.data.local;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "consumo_diario")
public class ConsumoDiario {
    @PrimaryKey(autoGenerate = true)
    public int id;

    @NonNull
    public String codigoBarras = "";
    public String nombre;
    public double gramos;
    public double kcal;
    public double proteinas;
    public double hidratos;
    public double grasas;

    @ColumnInfo(defaultValue = "0")
    public double azucares;

    @NonNull
    public String fecha = "";   // yyyy-MM-dd
}