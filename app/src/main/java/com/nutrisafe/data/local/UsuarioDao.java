package com.nutrisafe.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;

import com.nutrisafe.domain.Condiciones;

import java.util.ArrayList;
import java.util.List;

@Dao
public abstract class UsuarioDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    public abstract long guardar(Usuario usuario);

    @Query("SELECT * FROM usuario LIMIT 1")
    public abstract LiveData<Usuario> observarPerfil();

    @Query("SELECT * FROM usuario LIMIT 1")
    public abstract Usuario obtenerPerfil();

    @Query("SELECT condicionId FROM usuario_condicion "
            + "WHERE usuarioId = (SELECT id FROM usuario LIMIT 1)")
    public abstract LiveData<List<String>> observarCondicionesUsuario();

    @Query("SELECT tag FROM usuario_alergeno "
            + "WHERE usuarioId = (SELECT id FROM usuario LIMIT 1)")
    public abstract LiveData<List<String>> observarAlergenosUsuario();

    @Insert
    protected abstract void insertarCondiciones(List<UsuarioCondicion> filas);

    @Insert
    protected abstract void insertarAlergenos(List<UsuarioAlergeno> filas);

    @Query("DELETE FROM usuario_condicion WHERE usuarioId = :usuarioId")
    protected abstract void borrarCondiciones(int usuarioId);

    @Query("DELETE FROM usuario_alergeno WHERE usuarioId = :usuarioId")
    protected abstract void borrarAlergenos(int usuarioId);

    @Transaction
    public void guardarPerfil(Usuario usuario, List<String> condiciones, List<String> alergenos) {
        usuario.celiaco = condiciones.contains(Condiciones.CELIAQUIA);
        usuario.diabetico = condiciones.contains(Condiciones.DIABETES_TIPO_2);
        usuario.alergenos = String.join(",", alergenos);

        int id = (int) guardar(usuario);
        borrarCondiciones(id);
        borrarAlergenos(id);

        List<UsuarioCondicion> filasCondiciones = new ArrayList<>();
        for (String condicionId : condiciones) {
            UsuarioCondicion fila = new UsuarioCondicion();
            fila.usuarioId = id;
            fila.condicionId = condicionId;
            filasCondiciones.add(fila);
        }
        insertarCondiciones(filasCondiciones);

        List<UsuarioAlergeno> filasAlergenos = new ArrayList<>();
        for (String tag : alergenos) {
            UsuarioAlergeno fila = new UsuarioAlergeno();
            fila.usuarioId = id;
            fila.tag = tag;
            filasAlergenos.add(fila);
        }
        insertarAlergenos(filasAlergenos);
    }
}