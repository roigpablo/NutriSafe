package com.nutrisafe.ui;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.nutrisafe.R;
import com.nutrisafe.data.local.UmbralUsuario;
import com.nutrisafe.viewmodel.UmbralesViewModel;

public class UmbralesActivity extends AppCompatActivity {

    private UmbralesViewModel viewModel;
    private EditText etVerde;
    private EditText etRojo;
    private EditText etDiario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_umbrales);

        etVerde = findViewById(R.id.etVerde);
        etRojo = findViewById(R.id.etRojo);
        etDiario = findViewById(R.id.etDiario);

        viewModel = new ViewModelProvider(this).get(UmbralesViewModel.class);
        viewModel.getUmbral().observe(this, this::mostrar);
        mostrar(null);

        findViewById(R.id.btnGuardarUmbrales).setOnClickListener(v -> guardar());
        findViewById(R.id.btnRestaurar).setOnClickListener(v -> {
            viewModel.restaurar();
            Toast.makeText(this, "Valores restaurados", Toast.LENGTH_SHORT).show();
        });
    }

    private void mostrar(UmbralUsuario u) {
        double verde = u != null ? u.azucarVerde : UmbralUsuario.VERDE_POR_DEFECTO;
        double rojo = u != null ? u.azucarRojo : UmbralUsuario.ROJO_POR_DEFECTO;
        double diario = u != null ? u.azucarDiario : UmbralUsuario.DIARIO_POR_DEFECTO;
        etVerde.setText(String.valueOf(verde));
        etRojo.setText(String.valueOf(rojo));
        etDiario.setText(String.valueOf(diario));
    }

    private void guardar() {
        double verde;
        double rojo;
        double diario;
        try {
            verde = Double.parseDouble(etVerde.getText().toString().trim());
            rojo = Double.parseDouble(etRojo.getText().toString().trim());
            diario = Double.parseDouble(etDiario.getText().toString().trim());
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Introduce tres números válidos", Toast.LENGTH_SHORT).show();
            return;
        }
        if (verde <= 0 || rojo <= verde) {
            Toast.makeText(this, "El límite ámbar debe ser mayor que el verde", Toast.LENGTH_SHORT).show();
            return;
        }
        if (diario <= 0) {
            Toast.makeText(this, "El límite diario debe ser mayor que 0", Toast.LENGTH_SHORT).show();
            return;
        }
        viewModel.guardar(verde, rojo, diario);
        Toast.makeText(this, "Umbrales guardados", Toast.LENGTH_SHORT).show();
    }
}