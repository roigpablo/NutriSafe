package com.nutrisafe.data.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;

@Entity(tableName = "usuario_alergeno", primaryKeys = {"usuarioId", "tag"})
public class UsuarioAlergeno {
    public int usuarioId;

    @NonNull
    public String tag = "";
}