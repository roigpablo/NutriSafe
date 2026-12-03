package com.nutrisafe.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.nutrisafe.R;
import com.nutrisafe.data.local.ItemPlan;
import com.nutrisafe.domain.Plan;
import com.nutrisafe.viewmodel.PlanViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PlanActivity extends AppCompatActivity {

    private PlanViewModel viewModel;
    private TextView tvVacio, tvAyuda;
    private ArrayAdapter<String> adaptador;
    private final List<ItemPlan> filas = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_plan);

        tvVacio = findViewById(R.id.tvVacioPlan);
        tvAyuda = findViewById(R.id.tvAyudaPlan);
        ListView lvPlan = findViewById(R.id.lvPlan);

        adaptador = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1,
                new ArrayList<>());
        lvPlan.setAdapter(adaptador);
        lvPlan.setOnItemLongClickListener((parent, view, posicion, id) -> {
            ItemPlan item = filas.get(posicion);
            if (item != null) {
                confirmarBorrado(item);
            }
            return true;
        });

        viewModel = new ViewModelProvider(this).get(PlanViewModel.class);
        viewModel.getPlan().observe(this, this::mostrar);

        findViewById(R.id.btnVaciarPlan).setOnClickListener(v -> confirmarVaciado());
    }

    private void mostrar(List<ItemPlan> items) {
        adaptador.clear();
        filas.clear();
        for (int dia = 0; dia < Plan.DIAS.length; dia++) {
            List<ItemPlan> delDia = new ArrayList<>();
            double kcal = 0;
            for (ItemPlan item : items) {
                if (item.dia == dia) {
                    delDia.add(item);
                    kcal += item.kcal;
                }
            }
            if (delDia.isEmpty()) {
                continue;
            }
            adaptador.add(Plan.DIAS[dia].toUpperCase(Locale.ROOT) + " · "
                    + Math.round(kcal) + " kcal");
            filas.add(null);
            for (ItemPlan item : delDia) {
                String nombre = item.nombre != null ? item.nombre : item.codigoBarras;
                adaptador.add("   " + Plan.COMIDAS[item.comida] + ": " + nombre
                        + " · " + Math.round(item.gramos) + " g");
                filas.add(item);
            }
        }
        adaptador.notifyDataSetChanged();

        boolean vacio = items.isEmpty();
        tvVacio.setVisibility(vacio ? View.VISIBLE : View.GONE);
        tvAyuda.setVisibility(vacio ? View.GONE : View.VISIBLE);
    }

    private void confirmarBorrado(ItemPlan item) {
        new AlertDialog.Builder(this)
                .setMessage("¿Quitar este alimento del plan?")
                .setPositiveButton("Quitar", (d, w) -> viewModel.eliminar(item.id))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void confirmarVaciado() {
        new AlertDialog.Builder(this)
                .setMessage("¿Vaciar todo el plan semanal?")
                .setPositiveButton("Vaciar", (d, w) -> viewModel.vaciar())
                .setNegativeButton("Cancelar", null)
                .show();
    }
}