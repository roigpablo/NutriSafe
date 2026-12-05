package com.nutrisafe.data.local;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.nutrisafe.domain.Alergenos;
import com.nutrisafe.domain.Condiciones;

@Database(entities = {Usuario.class, Alimento.class, UmbralUsuario.class, ConsumoDiario.class,
        ItemPlan.class, CompraMarcada.class, ArticuloManual.class, Condicion.class,
        Alergeno.class, UsuarioCondicion.class, UsuarioAlergeno.class},
        version = 8, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract UsuarioDao usuarioDao();
    public abstract AlimentoDao alimentoDao();
    public abstract UmbralDao umbralDao();
    public abstract ConsumoDao consumoDao();
    public abstract PlanDao planDao();
    public abstract ArticuloManualDao articuloManualDao();
    public abstract CatalogoDao catalogoDao();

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

    private static final Migration MIGRACION_4_5 = new Migration(4, 5) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("ALTER TABLE `consumo_diario` ADD COLUMN `azucares` REAL NOT NULL DEFAULT 0");
            db.execSQL("ALTER TABLE `umbral_usuario` ADD COLUMN `azucarDiario` REAL NOT NULL DEFAULT 50");
        }
    };

    private static final Migration MIGRACION_5_6 = new Migration(5, 6) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("CREATE TABLE IF NOT EXISTS `articulo_manual` ("
                    + "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
                    + "`nombre` TEXT NOT NULL, "
                    + "`comprado` INTEGER NOT NULL)");
        }
    };

    private static final Migration MIGRACION_6_7 = new Migration(6, 7) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("CREATE TABLE IF NOT EXISTS `condicion` ("
                    + "`id` TEXT NOT NULL, "
                    + "`nombre` TEXT NOT NULL, "
                    + "PRIMARY KEY(`id`))");
            db.execSQL("CREATE TABLE IF NOT EXISTS `alergeno` ("
                    + "`tag` TEXT NOT NULL, "
                    + "`nombre` TEXT NOT NULL, "
                    + "PRIMARY KEY(`tag`))");
            db.execSQL("CREATE TABLE IF NOT EXISTS `usuario_condicion` ("
                    + "`usuarioId` INTEGER NOT NULL, "
                    + "`condicionId` TEXT NOT NULL, "
                    + "PRIMARY KEY(`usuarioId`, `condicionId`))");
            db.execSQL("CREATE TABLE IF NOT EXISTS `usuario_alergeno` ("
                    + "`usuarioId` INTEGER NOT NULL, "
                    + "`tag` TEXT NOT NULL, "
                    + "PRIMARY KEY(`usuarioId`, `tag`))");

            precargarCatalogo(db);

            db.execSQL("INSERT OR IGNORE INTO `usuario_condicion` (`usuarioId`, `condicionId`) "
                            + "SELECT `id`, ? FROM `usuario` WHERE `celiaco` = 1",
                    new Object[]{Condiciones.CELIAQUIA});
            db.execSQL("INSERT OR IGNORE INTO `usuario_condicion` (`usuarioId`, `condicionId`) "
                            + "SELECT `id`, ? FROM `usuario` WHERE `diabetico` = 1",
                    new Object[]{Condiciones.DIABETES_TIPO_2});
            for (String tag : Alergenos.TAGS) {
                db.execSQL("INSERT OR IGNORE INTO `usuario_alergeno` (`usuarioId`, `tag`) "
                                + "SELECT `id`, ? FROM `usuario` "
                                + "WHERE instr(',' || `alergenos` || ',', ?) > 0",
                        new Object[]{tag, "," + tag + ","});
            }
        }
    };

    private static final Migration MIGRACION_7_8 = new Migration(7, 8) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("ALTER TABLE `usuario` ADD COLUMN `objetivo` INTEGER NOT NULL DEFAULT 0");
        }
    };

    private static final Callback PRECARGA = new Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            precargarCatalogo(db);
        }
    };

    private static void precargarCatalogo(SupportSQLiteDatabase db) {
        for (int i = 0; i < Condiciones.IDS.length; i++) {
            db.execSQL("INSERT OR IGNORE INTO `condicion` (`id`, `nombre`) VALUES (?, ?)",
                    new Object[]{Condiciones.IDS[i], Condiciones.NOMBRES[i]});
        }
        for (int i = 0; i < Alergenos.TAGS.length; i++) {
            db.execSQL("INSERT OR IGNORE INTO `alergeno` (`tag`, `nombre`) VALUES (?, ?)",
                    new Object[]{Alergenos.TAGS[i], Alergenos.NOMBRES[i]});
        }
    }

    private static volatile AppDatabase instancia;

    public static AppDatabase getInstance(Context context) {
        if (instancia == null) {
            synchronized (AppDatabase.class) {
                if (instancia == null) {
                    instancia = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "nutrisafe.db")
                            .addMigrations(MIGRACION_1_2, MIGRACION_2_3, MIGRACION_3_4,
                                    MIGRACION_4_5, MIGRACION_5_6, MIGRACION_6_7, MIGRACION_7_8)
                            .addCallback(PRECARGA)
                            .build();
                }
            }
        }
        return instancia;
    }
}