package com.nutrisafe.ui;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.nutrisafe.R;
import com.nutrisafe.data.local.Alergeno;
import com.nutrisafe.data.local.Condicion;
import com.nutrisafe.data.local.Usuario;
import com.nutrisafe.domain.CalculadoraCalorias;
import com.nutrisafe.domain.Objetivos;
import com.nutrisafe.viewmodel.PerfilViewModel;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PerfilActivity extends AppCompatActivity {

    private static final String[] ACTIVIDADES = {
            "Sedentario", "Actividad ligera", "Actividad moderada", "Actividad alta"
    };
    private static final double[] FACTORES = {1.2, 1.375, 1.55, 1.725};

    private PerfilViewModel viewModel;
    private EditText etNombre, etEdad, etPeso, etAltura;
    private RadioGroup rgSexo;
    private RadioButton rbHombre, rbMujer;
    private Spinner spActividad, spObjetivo;
    private TextView tvKcal;
    private LinearLayout llCondiciones, llAlergenos;
    private final Map<String, CheckBox> checksCondiciones = new LinkedHashMap<>();
    private final Map<String, CheckBox> checksAlergenos = new LinkedHashMap<>();
    private final Set<String> condicionesUsuario = new HashSet<>();
    private final Set<String> alergenosUsuario = new HashSet<>();
    private Usuario perfilActual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil);

        etNombre = findViewById(R.id.etNombre);
        etEdad = findViewById(R.id.etEdad);
        etPeso = findViewById(R.id.etPeso);
        etAltura = findViewById(R.id.etAltura);
        rgSexo = findViewById(R.id.rgSexo);
        rbHombre = findViewById(R.id.rbHombre);
        rbMujer = findViewById(R.id.rbMujer);
        spActividad = findViewById(R.id.spActividad);
        spObjetivo = findViewById(R.id.spObjetivo);
        tvKcal = findViewById(R.id.tvKcal);
        llCondiciones = findViewById(R.id.llCondiciones);
        llAlergenos = findViewById(R.id.llAlergenos);
        Button btnGuardar = findViewById(R.id.btnGuardar);

        spActividad.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, ACTIVIDADES));
        spObjetivo.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, Objetivos.NOMBRES));

        viewModel = new ViewModelProvider(this).get(PerfilViewModel.class);
        viewModel.getCondiciones().observe(this, lista -> {
            List<String> claves = new ArrayList<>();
            List<String> nombres = new ArrayList<>();
            for (Condicion c : lista) {
                claves.add(c.id);
                nombres.add(c.nombre);
            }
            crearCasillas(llCondiciones, checksCondiciones, claves, nombres);
        });
        viewModel.getAlergenos().observe(this, lista -> {
            List<String> claves = new ArrayList<>();
            List<String> nombres = new ArrayList<>();
            for (Alergeno a : lista) {
                claves.add(a.tag);
                nombres.add(a.nombre);
            }
            crearCasillas(llAlergenos, checksAlergenos, claves, nombres);
        });
        viewModel.getCondicionesUsuario().observe(this, lista -> {
            condicionesUsuario.clear();
            condicionesUsuario.addAll(lista);
            aplicarSeleccion();
        });
        viewModel.getAlergenosUsuario().observe(this, lista -> {
            alergenosUsuario.clear();
            alergenosUsuario.addAll(lista);
            aplicarSeleccion();
        });
        viewModel.getPerfil().observe(this, this::mostrarPerfil);

        btnGuardar.setOnClickListener(v -> guardar());
    }

    private void crearCasillas(LinearLayout contenedor, Map<String, CheckBox> destino,
                               List<String> claves, List<String> nombres) {
        if (!destino.isEmpty()) {
            return;
        }
        for (int i = 0; i < claves.size(); i++) {
            CheckBox casilla = new CheckBox(this);
            casilla.setText(nombres.get(i));
            contenedor.addView(casilla);
            destino.put(claves.get(i), casilla);
        }
        aplicarSeleccion();
    }

    private void aplicarSeleccion() {
        for (Map.Entry<String, CheckBox> e : checksCondiciones.entrySet()) {
            e.getValue().setChecked(condicionesUsuario.contains(e.getKey()));
        }
        for (Map.Entry<String, CheckBox> e : checksAlergenos.entrySet()) {
            e.getValue().setChecked(alergenosUsuario.contains(e.getKey()));
        }
    }

    private void mostrarPerfil(Usuario u) {
        if (u == null) {
            return;
        }
        perfilActual = u;
        etNombre.setText(u.nombre);
        etEdad.setText(String.valueOf(u.edad));
        etPeso.setText(String.valueOf(u.pesoKg));
        etAltura.setText(String.valueOf(u.alturaCm));
        rbHombre.setChecked("H".equals(u.sexo));
        rbMujer.setChecked("M".equals(u.sexo));
        for (int i = 0; i < FACTORES.length; i++) {
            if (FACTORES[i] == u.factorActividad) {
                spActividad.setSelection(i);
            }
        }
        spObjetivo.setSelection(u.objetivo);

        double tmb = CalculadoraCalorias.calcularTmb(u.sexo, u.edad, u.pesoKg, u.alturaCm);
        int mantenimiento = CalculadoraCalorias.calcularMantenimiento(tmb, u.factorActividad);
        int objetivo = Objetivos.calorias(mantenimiento, u.objetivo);
        tvKcal.setText("Calorías de mantenimiento: " + mantenimiento + " kcal/día"
                + "\nObjetivo diario: " + objetivo + " kcal/día");
    }

    private List<String> marcadas(Map<String, CheckBox> casillas) {
        List<String> resultado = new ArrayList<>();
        for (Map.Entry<String, CheckBox> e : casillas.entrySet()) {
            if (e.getValue().isChecked()) {
                resultado.add(e.getKey());
            }
        }
        return resultado;
    }

    private void guardar() {
        int edad;
        double peso;
        double altura;
        try {
            edad = Integer.parseInt(etEdad.getText().toString().trim());
            peso = Double.parseDouble(etPeso.getText().toString().trim());
            altura = Double.parseDouble(etAltura.getText().toString().trim());
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Revisa edad, peso y altura", Toast.LENGTH_SHORT).show();
            return;
        }

        Usuario u = perfilActual != null ? perfilActual : new Usuario();
        u.nombre = etNombre.getText().toString().trim();
        u.sexo = rgSexo.getCheckedRadioButtonId() == R.id.rbMujer ? "M" : "H";
        u.edad = edad;
        u.pesoKg = peso;
        u.alturaCm = altura;
        u.factorActividad = FACTORES[spActividad.getSelectedItemPosition()];
        u.objetivo = spObjetivo.getSelectedItemPosition();

        viewModel.guardar(u, marcadas(checksCondiciones), marcadas(checksAlergenos));
        Toast.makeText(this, "Perfil guardado", Toast.LENGTH_SHORT).show();
    }
}