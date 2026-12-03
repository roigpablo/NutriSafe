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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_umbrales);

        etVerde = findViewById(R.id.etVerde);
        etRojo = findViewById(R.id.etRojo);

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
        etVerde.setText(String.valueOf(verde));
        etRojo.setText(String.valueOf(rojo));
    }

    private void guardar() {
        double verde;
        double rojo;
        try {
            verde = Double.parseDouble(etVerde.getText().toString().trim());
            rojo = Double.parseDouble(etRojo.getText().toString().trim());
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Introduce dos números válidos", Toast.LENGTH_SHORT).show();
            return;
        }
        if (verde <= 0 || rojo <= verde) {
            Toast.makeText(this, "El límite ámbar debe ser mayor que el verde", Toast.LENGTH_SHORT).show();
            return;
        }
        viewModel.guardar(verde, rojo);
        Toast.makeText(this, "Umbrales guardados", Toast.LENGTH_SHORT).show();
    }
}