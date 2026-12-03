package com.nutrisafe.data.local;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(entities = {Usuario.class, Alimento.class, UmbralUsuario.class, ConsumoDiario.class,
        ItemPlan.class, CompraMarcada.class},
        version = 4, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract UsuarioDao usuarioDao();
    public abstract AlimentoDao alimentoDao();
    public abstract UmbralDao umbralDao();
    public abstract ConsumoDao consumoDao();
    public abstract PlanDao planDao();

    private static final Migration MIGRACION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("CREATE TABLE IF NOT EXISTS `umbral_usuario` ("
                    + "`id` INTEGER NOT NULL, "
                    + "`azucarVerde` REAL NOT NULL, "
                    + "`azucarRojo` REAL NOT NULL, "
                    + "PRIMARY KEY(`id`))");
        }
    };

    private static final Migration MIGRACION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("DELETE FROM `alimento`");
            db.execSQL("ALTER TABLE `alimento` ADD COLUMN `proteinas100g` REAL");
            db.execSQL("ALTER TABLE `alimento` ADD COLUMN `carbohidratos100g` REAL");
            db.execSQL("ALTER TABLE `alimento` ADD COLUMN `grasas100g` REAL");
            db.execSQL("CREATE TABLE IF NOT EXISTS `consumo_diario` ("
                    + "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
                    + "`codigoBarras` TEXT NOT NULL, "
                    + "`nombre` TEXT, "
                    + "`gramos` REAL NOT NULL, "
                    + "`kcal` REAL NOT NULL, "
                    + "`proteinas` REAL NOT NULL, "
                    + "`hidratos` REAL NOT NULL, "
                    + "`grasas` REAL NOT NULL, "
                    + "`fecha` TEXT NOT NULL)");
        }
    };

    private static final Migration MIGRACION_3_4 = new Migration(3, 4) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("CREATE TABLE IF NOT EXISTS `item_plan` ("
                    + "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
                    + "`dia` INTEGER NOT NULL, "
                    + "`comida` INTEGER NOT NULL, "
                    + "`codigoBarras` TEXT NOT NULL, "
                    + "`nombre` TEXT, "
                    + "`gramos` REAL NOT NULL, "
                    + "`kcal` REAL NOT NULL)");
            db.execSQL("CREATE TABLE IF NOT EXISTS `compra_marcada` ("
                    + "`codigoBarras` TEXT NOT NULL, "
                    + "`comprado` INTEGER NOT NULL, "
                    + "PRIMARY KEY(`codigoBarras`))");
        }
    };

    private static volatile AppDatabase instancia;

    public static AppDatabase getInstance(Context context) {
        if (instancia == null) {
            synchronized (AppDatabase.class) {
                if (instancia == null) {
                    instancia = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "nutrisafe.db")
                            .addMigrations(MIGRACION_1_2, MIGRACION_2_3, MIGRACION_3_4)
                            .build();
                }
            }
        }
        return instancia;
    }
}