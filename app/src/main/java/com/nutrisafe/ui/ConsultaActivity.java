package com.nutrisafe.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.nutrisafe.R;
import com.nutrisafe.data.local.Alimento;
import com.nutrisafe.domain.Alergenos;
import com.nutrisafe.domain.Etiquetas;
import com.nutrisafe.domain.Evaluacion;
import com.nutrisafe.domain.NivelSemaforo;
import com.nutrisafe.domain.Plan;
import com.nutrisafe.viewmodel.ConsultaViewModel;

import java.util.ArrayList;
import java.util.List;

public class ConsultaActivity extends AppCompatActivity {

    public static final String EXTRA_CODIGO = "codigo";

    private ConsultaViewModel viewModel;
    private EditText etCodigo, etGramos;
    private Spinner spDia, spComida;
    private ProgressBar pbCargando;
    private TextView tvMensaje, tvNivel, tvMotivo, tvNombre, tvMarca,
            tvNutricion, tvAlergenos, tvTrazas, tvIngredientes;
    private LinearLayout llProducto;
    private ImageView ivProducto;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_consulta);

        etCodigo = findViewById(R.id.etCodigo);
        etGramos = findViewById(R.id.etGramos);
        spDia = findViewById(R.id.spDia);
        spComida = findViewById(R.id.spComida);
        pbCargando = findViewById(R.id.pbCargando);
        tvMensaje = findViewById(R.id.tvMensaje);
        llProducto = findViewById(R.id.llProducto);
        tvNivel = findViewById(R.id.tvNivel);
        tvMotivo = findViewById(R.id.tvMotivo);
        ivProducto = findViewById(R.id.ivProducto);
        tvNombre = findViewById(R.id.tvNombre);
        tvMarca = findViewById(R.id.tvMarca);
        tvNutricion = findViewById(R.id.tvNutricion);
        tvAlergenos = findViewById(R.id.tvAlergenos);
        tvTrazas = findViewById(R.id.tvTrazas);
        tvIngredientes = findViewById(R.id.tvIngredientes);

        spDia.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, Plan.DIAS));
        spComida.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, Plan.COMIDAS));

        viewModel = new ViewModelProvider(this).get(ConsultaViewModel.class);
        viewModel.getAlimento().observe(this, this::mostrarProducto);
        viewModel.getEvaluacion().observe(this, this::mostrarSemaforo);
        viewModel.getMensaje().observe(this, this::mostrarMensaje);
        viewModel.getCargando().observe(this, cargando ->
                pbCargando.setVisibility(cargando ? View.VISIBLE : View.GONE));

        findViewById(R.id.btnBuscar).setOnClickListener(v -> {
            String codigo = etCodigo.getText().toString().trim();
            if (codigo.isEmpty()) {
                mostrarMensaje("Escribe un código de barras");
                return;
            }
            viewModel.buscar(codigo);
        });
        findViewById(R.id.btnAnadir).setOnClickListener(v -> anadirAlDiario());
        findViewById(R.id.btnAnadirPlan).setOnClickListener(v -> anadirAlPlan());

        String codigoRecibido = getIntent().getStringExtra(EXTRA_CODIGO);
        if (codigoRecibido != null && savedInstanceState == null) {
            etCodigo.setText(codigoRecibido);
            viewModel.buscar(codigoRecibido);
        }
    }

    private Double leerGramos() {
        double gramos;
        try {
            gramos = Double.parseDouble(etGramos.getText().toString().trim());
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Escribe los gramos", Toast.LENGTH_SHORT).show();
            return null;
        }
        if (gramos <= 0 || gramos > 5000) {
            Toast.makeText(this, "Los gramos deben estar entre 1 y 5000", Toast.LENGTH_SHORT).show();
            return null;
        }
        return gramos;
    }

    private void anadirAlDiario() {
        Double gramos = leerGramos();
        if (gramos == null) {
            return;
        }
        if (viewModel.anadirAlDiario(gramos)) {
            Toast.makeText(this, "Añadido al diario", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Este producto no tiene dato de energía", Toast.LENGTH_SHORT).show();
        }
    }

    private void anadirAlPlan() {
        Double gramos = leerGramos();
        if (gramos == null) {
            return;
        }
        int dia = spDia.getSelectedItemPosition();
        int comida = spComida.getSelectedItemPosition();

        Evaluacion evaluacion = viewModel.getEvaluacion().getValue();
        if (evaluacion != null && evaluacion.nivel == NivelSemaforo.ROJO) {
            new AlertDialog.Builder(this)
                    .setTitle("Producto rojo para tu perfil")
                    .setMessage(evaluacion.motivo + "\n\n¿Añadirlo al plan de todas formas?")
                    .setPositiveButton("Añadir", (d, w) -> guardarEnPlan(gramos, dia, comida))
                    .setNegativeButton("Cancelar", null)
                    .show();
            return;
        }
        guardarEnPlan(gramos, dia, comida);
    }

    private void guardarEnPlan(double gramos, int dia, int comida) {
        if (viewModel.anadirAlPlan(gramos, dia, comida)) {
            Toast.makeText(this, "Añadido al plan: " + Plan.DIAS[dia] + ", "
                    + Plan.COMIDAS[comida].toLowerCase(), Toast.LENGTH_SHORT).show();
        }
    }

    private void mostrarMensaje(String texto) {
        tvMensaje.setText(texto);
        tvMensaje.setVisibility(texto == null ? View.GONE : View.VISIBLE);
        if (texto != null) {
            llProducto.setVisibility(View.GONE);
        }
    }

    private void mostrarSemaforo(Evaluacion e) {
        if (e == null) {
            tvNivel.setVisibility(View.GONE);
            boolean hayProducto = viewModel.getAlimento().getValue() != null;
            tvMotivo.setText(hayProducto ? "Guarda tu perfil para ver el semáforo" : "");
            return;
        }
        tvNivel.setVisibility(View.VISIBLE);
        tvNivel.setText(ColoresSemaforo.texto(e.nivel));
        tvNivel.getBackground().mutate().setTint(ColoresSemaforo.color(e.nivel));
        tvMotivo.setText(e.motivo);
    }

    private void mostrarProducto(Alimento a) {
        if (a == null) {
            llProducto.setVisibility(View.GONE);
            return;
        }
        llProducto.setVisibility(View.VISIBLE);
        tvMensaje.setVisibility(View.GONE);

        tvNombre.setText(a.nombre != null ? a.nombre : "Sin nombre");
        tvMarca.setText(a.marca != null ? a.marca : "");
        tvNutricion.setText("Por 100 g"
                + "\nEnergía: " + formatear(a.kcal100g, "kcal")
                + "\nAzúcares: " + formatear(a.azucares100g, "g")
                + "\nProteínas: " + formatear(a.proteinas100g, "g")
                + "\nHidratos: " + formatear(a.carbohidratos100g, "g")
                + "\nGrasas: " + formatear(a.grasas100g, "g"));
        tvAlergenos.setText("Alérgenos: " + nombresDe(a.alergenos));
        tvTrazas.setText("Trazas: " + nombresDe(a.trazas));
        tvIngredientes.setText(a.ingredientes != null && !a.ingredientes.isEmpty()
                ? "Ingredientes: " + a.ingredientes : "Ingredientes: sin datos");

        Glide.with(this).load(a.imagenUrl).into(ivProducto);
    }

    private String formatear(Double valor, String unidad) {
        return valor == null ? "sin datos" : Math.round(valor * 10) / 10.0 + " " + unidad;
    }

    private String nombresDe(String etiquetas) {
        List<String> tags = Etiquetas.separar(etiquetas);
        if (tags.isEmpty()) {
            return "ninguno";
        }
        List<String> nombres = new ArrayList<>();
        for (String tag : tags) {
            nombres.add(Alergenos.nombre(tag));
        }
        return String.join(", ", nombres);
    }
}