package com.nutrisafe.ui;

import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.nutrisafe.R;
import com.nutrisafe.data.local.ItemPlan;
import com.nutrisafe.viewmodel.FilaPlan;
import com.nutrisafe.viewmodel.PlanViewModel;

import java.util.ArrayList;
import java.util.List;

public class PlanActivity extends AppCompatActivity {

    private PlanViewModel viewModel;
    private TextView tvVacio, tvAyuda;
    private AdaptadorPlan adaptador;
    private final List<FilaPlan> filasActuales = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_plan);

        tvVacio = findViewById(R.id.tvVacioPlan);
        tvAyuda = findViewById(R.id.tvAyudaPlan);
        ListView lvPlan = findViewById(R.id.lvPlan);

        adaptador = new AdaptadorPlan();
        lvPlan.setAdapter(adaptador);
        lvPlan.setOnItemLongClickListener((parent, view, posicion, id) -> {
            FilaPlan fila = filasActuales.get(posicion);
            if (fila.tipo == FilaPlan.Tipo.PRODUCTO) {
                confirmarBorrado(fila.item);
            }
            return true;
        });

        viewModel = new ViewModelProvider(this).get(PlanViewModel.class);
        viewModel.getFilas().observe(this, this::mostrar);

        findViewById(R.id.btnVaciarPlan).setOnClickListener(v -> confirmarVaciado());
    }

    private void mostrar(List<FilaPlan> filas) {
        filasActuales.clear();
        filasActuales.addAll(filas);

        adaptador.clear();
        adaptador.addAll(filas);
        adaptador.notifyDataSetChanged();

        boolean vacio = filas.isEmpty();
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

    private class AdaptadorPlan extends ArrayAdapter<FilaPlan> {

        AdaptadorPlan() {
            super(PlanActivity.this, android.R.layout.simple_list_item_1, new ArrayList<>());
        }

        @NonNull
        @Override
        public View getView(int posicion, View vistaReciclada, @NonNull ViewGroup padre) {
            TextView vista = (TextView) super.getView(posicion, vistaReciclada, padre);
            FilaPlan fila = getItem(posicion);

            vista.setText(fila.texto);
            vista.setTypeface(null,
                    fila.tipo == FilaPlan.Tipo.PRODUCTO ? Typeface.NORMAL : Typeface.BOLD);
            vista.setPaddingRelative(sangria(fila.tipo), vista.getPaddingTop(),
                    vista.getPaddingEnd(), vista.getPaddingBottom());

            if (fila.tipo == FilaPlan.Tipo.DIA) {
                vista.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, null, null);
            } else {
                Drawable punto = ContextCompat.getDrawable(getContext(), R.drawable.punto).mutate();
                punto.setTint(ColoresSemaforo.color(fila.nivel));
                vista.setCompoundDrawablesRelativeWithIntrinsicBounds(punto, null, null, null);
                vista.setCompoundDrawablePadding(24);
            }
            return vista;
        }

        private int sangria(FilaPlan.Tipo tipo) {
            float densidad = getContext().getResources().getDisplayMetrics().density;
            int dp;
            switch (tipo) {
                case FRANJA:
                    dp = 28;
                    break;
                case PRODUCTO:
                    dp = 52;
                    break;
                default:
                    dp = 16;
                    break;
            }
            return Math.round(dp * densidad);
        }
    }
}