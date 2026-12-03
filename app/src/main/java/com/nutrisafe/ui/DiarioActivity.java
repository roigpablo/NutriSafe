package com.nutrisafe.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.nutrisafe.R;
import com.nutrisafe.data.local.ConsumoDiario;
import com.nutrisafe.data.local.Usuario;
import com.nutrisafe.domain.CalculadoraCalorias;
import com.nutrisafe.viewmodel.DiarioViewModel;

import java.util.ArrayList;
import java.util.List;

public class DiarioActivity extends AppCompatActivity {

    private DiarioViewModel viewModel;
    private TextView tvResumen, tvVacio, tvAyuda;
    private ProgressBar pbObjetivo;
    private PieChart graficaMacros;
    private ListView lvConsumos;
    private ArrayAdapter<String> adaptador;
    private final List<ConsumoDiario> consumosActuales = new ArrayList<>();
    private Usuario perfilActual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_diario);

        tvResumen = findViewById(R.id.tvResumen);
        tvVacio = findViewById(R.id.tvVacio);
        tvAyuda = findViewById(R.id.tvAyuda);
        pbObjetivo = findViewById(R.id.pbObjetivo);
        graficaMacros = findViewById(R.id.graficaMacros);
        lvConsumos = findViewById(R.id.lvConsumos);

        configurarGrafica();

        adaptador = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1,
                new ArrayList<>());
        lvConsumos.setAdapter(adaptador);
        lvConsumos.setOnItemLongClickListener((parent, view, posicion, id) -> {
            confirmarBorrado(consumosActuales.get(posicion));
            return true;
        });

        viewModel = new ViewModelProvider(this).get(DiarioViewModel.class);
        viewModel.getConsumos().observe(this, lista -> {
            consumosActuales.clear();
            consumosActuales.addAll(lista);
            actualizar();
        });
        viewModel.getPerfil().observe(this, perfil -> {
            perfilActual = perfil;
            actualizar();
        });
    }

    private void configurarGrafica() {
        graficaMacros.getDescription().setEnabled(false);
        graficaMacros.setNoDataText("Sin datos de macronutrientes");
        graficaMacros.setDrawHoleEnabled(true);
        graficaMacros.setHoleRadius(40f);
        graficaMacros.setEntryLabelColor(Color.WHITE);
        graficaMacros.setEntryLabelTextSize(12f);
        graficaMacros.getLegend().setEnabled(false);
    }

    private void actualizar() {
        adaptador.clear();
        double kcal = 0;
        double proteinas = 0;
        double hidratos = 0;
        double grasas = 0;
        for (ConsumoDiario c : consumosActuales) {
            kcal += c.kcal;
            proteinas += c.proteinas;
            hidratos += c.hidratos;
            grasas += c.grasas;
            String nombre = c.nombre != null ? c.nombre : c.codigoBarras;
            adaptador.add(nombre + "\n" + Math.round(c.gramos) + " g · "
                    + Math.round(c.kcal) + " kcal");
        }
        adaptador.notifyDataSetChanged();

        boolean vacio = consumosActuales.isEmpty();
        tvVacio.setVisibility(vacio ? View.VISIBLE : View.GONE);
        tvAyuda.setVisibility(vacio ? View.GONE : View.VISIBLE);

        mostrarResumen(kcal);
        mostrarGrafica(proteinas, hidratos, grasas);
    }

    private void mostrarResumen(double kcal) {
        long consumidas = Math.round(kcal);
        if (perfilActual == null) {
            tvResumen.setText(consumidas + " kcal consumidas. Guarda tu perfil para ver tu objetivo.");
            pbObjetivo.setProgress(0);
            return;
        }
        double tmb = CalculadoraCalorias.calcularTmb(perfilActual.sexo, perfilActual.edad,
                perfilActual.pesoKg, perfilActual.alturaCm);
        int objetivo = CalculadoraCalorias.calcularMantenimiento(tmb, perfilActual.factorActividad);
        tvResumen.setText(consumidas + " de " + objetivo + " kcal");
        pbObjetivo.setProgress((int) Math.min(100, Math.round(kcal * 100.0 / objetivo)));
    }

    private void mostrarGrafica(double proteinas, double hidratos, double grasas) {
        List<PieEntry> entradas = new ArrayList<>();
        List<Integer> colores = new ArrayList<>();
        if (proteinas > 0) {
            entradas.add(new PieEntry((float) proteinas, "Proteínas"));
            colores.add(0xFF6750A4);
        }
        if (hidratos > 0) {
            entradas.add(new PieEntry((float) hidratos, "Hidratos"));
            colores.add(0xFF2E7D32);
        }
        if (grasas > 0) {
            entradas.add(new PieEntry((float) grasas, "Grasas"));
            colores.add(0xFFF57C00);
        }
        if (entradas.isEmpty()) {
            graficaMacros.clear();
            return;
        }

        PieDataSet conjunto = new PieDataSet(entradas, "");
        conjunto.setColors(colores);
        conjunto.setValueTextColor(Color.WHITE);
        conjunto.setValueTextSize(12f);

        PieData datos = new PieData(conjunto);
        datos.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float valor) {
                return Math.round(valor) + " g";
            }
        });
        graficaMacros.setData(datos);
        graficaMacros.invalidate();
    }

    private void confirmarBorrado(ConsumoDiario consumo) {
        new AlertDialog.Builder(this)
                .setMessage("¿Borrar este elemento del diario?")
                .setPositiveButton("Borrar", (d, w) -> viewModel.eliminar(consumo.id))
                .setNegativeButton("Cancelar", null)
                .show();
    }
}