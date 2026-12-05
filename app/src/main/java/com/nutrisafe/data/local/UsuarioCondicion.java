package com.nutrisafe.data.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;

@Entity(tableName = "usuario_condicion", primaryKeys = {"usuarioId", "condicionId"})
public class UsuarioCondicion {
    public int usuarioId;

    @NonNull
    public String condicionId = "";
}