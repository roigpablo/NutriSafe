package com.nutrisafe.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.nutrisafe.R;
import com.nutrisafe.data.local.Alimento;
import com.nutrisafe.domain.Evaluacion;
import com.nutrisafe.domain.NivelSemaforo;
import com.nutrisafe.viewmodel.ConsultaViewModel;

public class ConsultaActivity extends AppCompatActivity {

    public static final String EXTRA_CODIGO = "codigo";

    private ConsultaViewModel viewModel;
    private EditText etCodigo, etGramos;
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

        String codigoRecibido = getIntent().getStringExtra(EXTRA_CODIGO);
        if (codigoRecibido != null && savedInstanceState == null) {
            etCodigo.setText(codigoRecibido);
            viewModel.buscar(codigoRecibido);
        }
    }

    private void anadirAlDiario() {
        double gramos;
        try {
            gramos = Double.parseDouble(etGramos.getText().toString().trim());
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Escribe los gramos", Toast.LENGTH_SHORT).show();
            return;
        }
        if (gramos <= 0 || gramos > 5000) {
            Toast.makeText(this, "Los gramos deben estar entre 1 y 5000", Toast.LENGTH_SHORT).show();
            return;
        }
        if (viewModel.anadirAlDiario(gramos)) {
            Toast.makeText(this, "Añadido al diario", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Este producto no tiene dato de energía", Toast.LENGTH_SHORT).show();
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
        tvNivel.setText(textoNivel(e.nivel));
        tvNivel.getBackground().mutate().setTint(colorNivel(e.nivel));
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
        tvAlergenos.setText("Alérgenos: " + limpiar(a.alergenos));
        tvTrazas.setText("Trazas: " + limpiar(a.trazas));
        tvIngredientes.setText(a.ingredientes != null && !a.ingredientes.isEmpty()
                ? "Ingredientes: " + a.ingredientes : "Ingredientes: sin datos");

        Glide.with(this).load(a.imagenUrl).into(ivProducto);
    }

    private String textoNivel(NivelSemaforo nivel) {
        switch (nivel) {
            case ROJO:
                return "ROJO";
            case AMBAR:
                return "ÁMBAR";
            case VERDE:
                return "VERDE";
            default:
                return "SIN DATOS";
        }
    }

    private int colorNivel(NivelSemaforo nivel) {
        switch (nivel) {
            case ROJO:
                return 0xFFD32F2F;
            case AMBAR:
                return 0xFFF57C00;
            case VERDE:
                return 0xFF2E7D32;
            default:
                return 0xFF757575;
        }
    }

    private String formatear(Double valor, String unidad) {
        return valor == null ? "sin datos" : Math.round(valor * 10) / 10.0 + " " + unidad;
    }

    private String limpiar(String etiquetas) {
        if (etiquetas == null || etiquetas.isEmpty()) {
            return "ninguno";
        }
        return etiquetas.replace("en:", "").replace(",", ", ");
    }
}