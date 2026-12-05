package com.nutrisafe.data.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "alergeno")
public class Alergeno {
    @PrimaryKey
    @NonNull
    public String tag = "";

    @NonNull
    public String nombre = "";
}