package com.nutrisafe.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.LimitLine;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.nutrisafe.R;
import com.nutrisafe.data.local.ConsumoDiario;
import com.nutrisafe.data.local.KcalDia;
import com.nutrisafe.data.local.UmbralUsuario;
import com.nutrisafe.data.local.Usuario;
import com.nutrisafe.domain.CalculadoraCalorias;
import com.nutrisafe.domain.Evaluacion;
import com.nutrisafe.domain.EvaluadorDiario;
import com.nutrisafe.domain.Objetivos;
import com.nutrisafe.domain.Semana;
import com.nutrisafe.viewmodel.DiarioViewModel;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DiarioActivity extends AppCompatActivity {

    private static final Locale ESPANOL = Locale.forLanguageTag("es");

    private DiarioViewModel viewModel;
    private TextView tvResumen, tvAlerta, tvVacio, tvAyuda;
    private ProgressBar pbObjetivo;
    private PieChart graficaMacros;
    private BarChart graficaSemana;
    private Button btnVista;
    private ListView lvConsumos;
    private ArrayAdapter<String> adaptador;
    private final List<ConsumoDiario> consumosActuales = new ArrayList<>();
    private final List<KcalDia> semanaActual = new ArrayList<>();
    private Usuario perfilActual;
    private UmbralUsuario umbralActual;
    private boolean verSemana;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_diario);

        tvResumen = findViewById(R.id.tvResumen);
        tvAlerta = findViewById(R.id.tvAlerta);
        tvVacio = findViewById(R.id.tvVacio);
        tvAyuda = findViewById(R.id.tvAyuda);
        pbObjetivo = findViewById(R.id.pbObjetivo);
        graficaMacros = findViewById(R.id.graficaMacros);
        graficaSemana = findViewById(R.id.graficaSemana);
        btnVista = findViewById(R.id.btnVista);
        lvConsumos = findViewById(R.id.lvConsumos);

        configurarGraficaMacros();
        configurarGraficaSemana();

        btnVista.setOnClickListener(v -> {
            verSemana = !verSemana;
            aplicarVista();
        });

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
        viewModel.getSemana().observe(this, lista -> {
            semanaActual.clear();
            semanaActual.addAll(lista);
            mostrarSemana();
        });
        viewModel.getPerfil().observe(this, perfil -> {
            perfilActual = perfil;
            actualizar();
            mostrarSemana();
        });
        viewModel.getUmbral().observe(this, umbral -> {
            umbralActual = umbral;
            actualizar();
        });
    }

    private void aplicarVista() {
        graficaMacros.setVisibility(verSemana ? View.GONE : View.VISIBLE);
        graficaSemana.setVisibility(verSemana ? View.VISIBLE : View.GONE);
        btnVista.setText(verSemana ? "Ver hoy" : "Ver última semana");
    }

    private void configurarGraficaMacros() {
        graficaMacros.getDescription().setEnabled(false);
        graficaMacros.setNoDataText("Sin datos de macronutrientes");
        graficaMacros.setDrawHoleEnabled(true);
        graficaMacros.setHoleRadius(40f);
        graficaMacros.setEntryLabelColor(Color.WHITE);
        graficaMacros.setEntryLabelTextSize(12f);
        graficaMacros.getLegend().setEnabled(false);
    }

    private void configurarGraficaSemana() {
        graficaSemana.getDescription().setEnabled(false);
        graficaSemana.getLegend().setEnabled(false);
        graficaSemana.setScaleEnabled(false);
        graficaSemana.setDoubleTapToZoomEnabled(false);
        graficaSemana.getAxisRight().setEnabled(false);

        XAxis ejeX = graficaSemana.getXAxis();
        ejeX.setPosition(XAxis.XAxisPosition.BOTTOM);
        ejeX.setGranularity(1f);
        ejeX.setDrawGridLines(false);

        graficaSemana.getAxisLeft().setAxisMinimum(0f);
    }

    private void actualizar() {
        adaptador.clear();
        double kcal = 0;
        double proteinas = 0;
        double hidratos = 0;
        double grasas = 0;
        double azucares = 0;
        for (ConsumoDiario c : consumosActuales) {
            kcal += c.kcal;
            proteinas += c.proteinas;
            hidratos += c.hidratos;
            grasas += c.grasas;
            azucares += c.azucares;
            String nombre = c.nombre != null ? c.nombre : c.codigoBarras;
            adaptador.add(nombre + "\n" + Math.round(c.gramos) + " g · "
                    + Math.round(c.kcal) + " kcal");
        }
        adaptador.notifyDataSetChanged();

        boolean vacio = consumosActuales.isEmpty();
        tvVacio.setVisibility(vacio ? View.VISIBLE : View.GONE);
        tvAyuda.setVisibility(vacio ? View.GONE : View.VISIBLE);

        mostrarResumen(kcal);
        mostrarAlerta(azucares);
        mostrarGraficaMacros(proteinas, hidratos, grasas);
    }

    private int objetivoKcal() {
        if (perfilActual == null) {
            return 0;
        }
        double tmb = CalculadoraCalorias.calcularTmb(perfilActual.sexo, perfilActual.edad,
                perfilActual.pesoKg, perfilActual.alturaCm);
        int mantenimiento = CalculadoraCalorias.calcularMantenimiento(tmb,
                perfilActual.factorActividad);
        return Objetivos.calorias(mantenimiento, perfilActual.objetivo);
    }

    private void mostrarResumen(double kcal) {
        long consumidas = Math.round(kcal);
        int objetivo = objetivoKcal();
        if (objetivo == 0) {
            tvResumen.setText(consumidas + " kcal consumidas. Guarda tu perfil para ver tu objetivo.");
            pbObjetivo.setProgress(0);
            return;
        }
        tvResumen.setText(consumidas + " de " + objetivo + " kcal");
        pbObjetivo.setProgress((int) Math.min(100, Math.round(kcal * 100.0 / objetivo)));
    }

    private void mostrarAlerta(double azucares) {
        if (perfilActual == null || !perfilActual.diabetico) {
            tvAlerta.setVisibility(View.GONE);
            return;
        }
        double limite = umbralActual != null
                ? umbralActual.azucarDiario : UmbralUsuario.DIARIO_POR_DEFECTO;
        Evaluacion e = EvaluadorDiario.evaluarAzucares(azucares, limite);
        tvAlerta.setText(e.motivo);
        tvAlerta.setTextColor(ColoresSemaforo.color(e.nivel));
        tvAlerta.setVisibility(View.VISIBLE);
    }

    private void mostrarGraficaMacros(double proteinas, double hidratos, double grasas) {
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

    private void mostrarSemana() {
        Map<String, Double> porFecha = new HashMap<>();
        for (KcalDia dia : semanaActual) {
            porFecha.put(dia.fecha, dia.kcal);
        }
        LocalDate hoy = LocalDate.now();
        double[] kcal = Semana.kcalPorDia(porFecha, hoy);

        List<BarEntry> entradas = new ArrayList<>();
        List<String> etiquetas = new ArrayList<>();
        double maximo = 0;
        for (int i = 0; i < kcal.length; i++) {
            entradas.add(new BarEntry(i, (float) kcal[i]));
            LocalDate dia = hoy.minusDays(Semana.DIAS - 1 - i);
            etiquetas.add(dia.getDayOfWeek().getDisplayName(TextStyle.SHORT, ESPANOL));
            maximo = Math.max(maximo, kcal[i]);
        }

        BarDataSet conjunto = new BarDataSet(entradas, "");
        conjunto.setColor(0xFF6750A4);
        conjunto.setValueTextSize(10f);
        BarData datos = new BarData(conjunto);
        datos.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float valor) {
                return valor > 0 ? String.valueOf(Math.round(valor)) : "";
            }
        });

        graficaSemana.getXAxis().setValueFormatter(new IndexAxisValueFormatter(etiquetas));

        YAxis ejeY = graficaSemana.getAxisLeft();
        ejeY.removeAllLimitLines();
        int objetivo = objetivoKcal();
        if (objetivo > 0) {
            LimitLine linea = new LimitLine(objetivo, "Objetivo");
            linea.setLineColor(0xFFD32F2F);
            linea.setLineWidth(1.5f);
            linea.setTextColor(0xFFD32F2F);
            ejeY.addLimitLine(linea);
        }
        ejeY.setAxisMaximum((float) (Math.max(maximo, objetivo) * 1.15));

        graficaSemana.setData(datos);
        graficaSemana.invalidate();
    }

    private void confirmarBorrado(ConsumoDiario consumo) {
        new AlertDialog.Builder(this)
                .setMessage("¿Borrar este elemento del diario?")
                .setPositiveButton("Borrar", (d, w) -> viewModel.eliminar(consumo.id))
                .setNegativeButton("Cancelar", null)
                .show();
    }
}