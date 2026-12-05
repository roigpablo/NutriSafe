package com.nutrisafe.data.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "condicion")
public class Condicion {
    @PrimaryKey
    @NonNull
    public String id = "";

    @NonNull
    public String nombre = "";
}