package com.nutrisafe.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.nutrisafe.R;
import com.nutrisafe.data.local.ElementoCompra;
import com.nutrisafe.viewmodel.CompraViewModel;

import java.util.ArrayList;
import java.util.List;

public class CompraActivity extends AppCompatActivity {

    private CompraViewModel viewModel;
    private TextView tvVacio;
    private ListView lvCompra;
    private ArrayAdapter<String> adaptador;
    private final List<ElementoCompra> elementos = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_compra);

        tvVacio = findViewById(R.id.tvVacioCompra);
        lvCompra = findViewById(R.id.lvCompra);

        adaptador = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_multiple_choice, new ArrayList<>());
        lvCompra.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);
        lvCompra.setAdapter(adaptador);
        lvCompra.setOnItemClickListener((parent, view, posicion, id) ->
                viewModel.marcar(elementos.get(posicion).codigoBarras,
                        lvCompra.isItemChecked(posicion)));

        viewModel = new ViewModelProvider(this).get(CompraViewModel.class);
        viewModel.getCompra().observe(this, this::mostrar);
    }

    private void mostrar(List<ElementoCompra> lista) {
        elementos.clear();
        elementos.addAll(lista);

        adaptador.clear();
        for (ElementoCompra e : lista) {
            String nombre = e.nombre != null ? e.nombre : e.codigoBarras;
            adaptador.add(nombre + " · " + Math.round(e.gramos) + " g");
        }
        adaptador.notifyDataSetChanged();
        for (int i = 0; i < lista.size(); i++) {
            lvCompra.setItemChecked(i, lista.get(i).comprado);
        }

        tvVacio.setVisibility(lista.isEmpty() ? View.VISIBLE : View.GONE);
    }
}