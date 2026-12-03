package com.nutrisafe.data.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "item_plan")
public class ItemPlan {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public int dia;       // 0 = lunes ... 6 = domingo
    public int comida;    // 0 = desayuno, 1 = comida, 2 = cena

    @NonNull
    public String codigoBarras = "";
    public String nombre;
    public double gramos;
    public double kcal;
}