package com.nutrisafe.ui;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckedTextView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.nutrisafe.R;
import com.nutrisafe.viewmodel.CompraViewModel;
import com.nutrisafe.viewmodel.FilaCompra;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.NonNull;

public class CompraActivity extends AppCompatActivity {

    private CompraViewModel viewModel;
    private TextView tvVacio;
    private ListView lvCompra;
    private AdaptadorCompra adaptador;
    private final List<FilaCompra> filasActuales = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_compra);

        tvVacio = findViewById(R.id.tvVacioCompra);
        lvCompra = findViewById(R.id.lvCompra);

        adaptador = new AdaptadorCompra();
        lvCompra.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);
        lvCompra.setAdapter(adaptador);
        lvCompra.setOnItemClickListener((parent, view, posicion, id) ->
                viewModel.marcar(filasActuales.get(posicion).elemento.codigoBarras,
                        lvCompra.isItemChecked(posicion)));

        viewModel = new ViewModelProvider(this).get(CompraViewModel.class);
        viewModel.getFilas().observe(this, this::mostrar);
    }

    private void mostrar(List<FilaCompra> lista) {
        filasActuales.clear();
        filasActuales.addAll(lista);

        adaptador.clear();
        adaptador.addAll(lista);
        adaptador.notifyDataSetChanged();
        for (int i = 0; i < lista.size(); i++) {
            lvCompra.setItemChecked(i, lista.get(i).elemento.comprado);
        }

        tvVacio.setVisibility(lista.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private class AdaptadorCompra extends ArrayAdapter<FilaCompra> {

        AdaptadorCompra() {
            super(CompraActivity.this, android.R.layout.simple_list_item_multiple_choice,
                    new ArrayList<>());
        }

        @NonNull
        @Override
        public View getView(int posicion, View vistaReciclada, @NonNull ViewGroup padre) {
            CheckedTextView vista = (CheckedTextView) super.getView(posicion, vistaReciclada, padre);
            FilaCompra fila = getItem(posicion);
            String nombre = fila.elemento.nombre != null
                    ? fila.elemento.nombre : fila.elemento.codigoBarras;
            vista.setText(nombre + " · " + Math.round(fila.elemento.gramos) + " g");

            Drawable punto = ContextCompat.getDrawable(getContext(), R.drawable.punto).mutate();
            punto.setTint(ColoresSemaforo.color(fila.nivel));
            vista.setCompoundDrawablesRelativeWithIntrinsicBounds(punto, null, null, null);
            vista.setCompoundDrawablePadding(24);
            return vista;
        }
    }
}