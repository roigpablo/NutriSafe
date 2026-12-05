package com.nutrisafe.ui;

import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckedTextView;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.nutrisafe.R;
import com.nutrisafe.viewmodel.CompraViewModel;
import com.nutrisafe.viewmodel.FilaCompra;

import java.util.ArrayList;
import java.util.List;

public class CompraActivity extends AppCompatActivity {

    private static final int TIPO_ARTICULO = 0;
    private static final int TIPO_CABECERA = 1;

    private CompraViewModel viewModel;
    private EditText etArticulo;
    private TextView tvVacio;
    private ListView lvCompra;
    private AdaptadorCompra adaptador;
    private final List<FilaCompra> filasActuales = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_compra);

        etArticulo = findViewById(R.id.etArticulo);
        tvVacio = findViewById(R.id.tvVacioCompra);
        lvCompra = findViewById(R.id.lvCompra);

        adaptador = new AdaptadorCompra();
        lvCompra.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);
        lvCompra.setAdapter(adaptador);
        lvCompra.setOnItemClickListener((parent, view, posicion, id) ->
                viewModel.marcar(filasActuales.get(posicion), lvCompra.isItemChecked(posicion)));
        lvCompra.setOnItemLongClickListener((parent, view, posicion, id) -> {
            FilaCompra fila = filasActuales.get(posicion);
            if (fila.cabecera) {
                return true;
            }
            if (fila.manual) {
                confirmarBorrado(fila);
            } else {
                Toast.makeText(this, "Los productos del plan se quitan desde el plan semanal",
                        Toast.LENGTH_SHORT).show();
            }
            return true;
        });

        findViewById(R.id.btnAnadirArticulo).setOnClickListener(v -> anadirArticulo());

        viewModel = new ViewModelProvider(this).get(CompraViewModel.class);
        viewModel.getFilas().observe(this, this::mostrar);
    }

    private void anadirArticulo() {
        String nombre = etArticulo.getText().toString().trim();
        if (nombre.isEmpty()) {
            Toast.makeText(this, "Escribe el nombre del artículo", Toast.LENGTH_SHORT).show();
            return;
        }
        viewModel.anadirArticulo(nombre);
        etArticulo.setText("");
    }

    private void confirmarBorrado(FilaCompra fila) {
        new AlertDialog.Builder(this)
                .setMessage("¿Borrar «" + fila.texto + "» de la lista?")
                .setPositiveButton("Borrar", (d, w) -> viewModel.eliminarArticulo(fila.idManual))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void mostrar(List<FilaCompra> lista) {
        filasActuales.clear();
        filasActuales.addAll(lista);

        adaptador.clear();
        adaptador.addAll(lista);
        adaptador.notifyDataSetChanged();
        lvCompra.clearChoices();
        for (int i = 0; i < lista.size(); i++) {
            FilaCompra fila = lista.get(i);
            lvCompra.setItemChecked(i, !fila.cabecera && fila.comprado);
        }

        tvVacio.setVisibility(lista.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private class AdaptadorCompra extends ArrayAdapter<FilaCompra> {

        AdaptadorCompra() {
            super(CompraActivity.this, android.R.layout.simple_list_item_multiple_choice,
                    new ArrayList<>());
        }

        @Override
        public int getViewTypeCount() {
            return 2;
        }

        @Override
        public int getItemViewType(int posicion) {
            return getItem(posicion).cabecera ? TIPO_CABECERA : TIPO_ARTICULO;
        }

        @Override
        public boolean isEnabled(int posicion) {
            return !getItem(posicion).cabecera;
        }

        @NonNull
        @Override
        public View getView(int posicion, View vistaReciclada, @NonNull ViewGroup padre) {
            FilaCompra fila = getItem(posicion);
            if (fila.cabecera) {
                return vistaCabecera(fila, vistaReciclada, padre);
            }

            CheckedTextView vista = (CheckedTextView) super.getView(posicion, vistaReciclada, padre);
            vista.setText(fila.texto);
            if (fila.comprado) {
                vista.setPaintFlags(vista.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            } else {
                vista.setPaintFlags(vista.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            }

            if (fila.manual) {
                vista.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, null, null);
            } else {
                Drawable punto = ContextCompat.getDrawable(getContext(), R.drawable.punto).mutate();
                punto.setTint(ColoresSemaforo.color(fila.nivel));
                vista.setCompoundDrawablesRelativeWithIntrinsicBounds(punto, null, null, null);
                vista.setCompoundDrawablePadding(24);
            }
            return vista;
        }

        private View vistaCabecera(FilaCompra fila, View vistaReciclada, ViewGroup padre) {
            TextView vista = (TextView) vistaReciclada;
            if (vista == null) {
                vista = (TextView) LayoutInflater.from(getContext())
                        .inflate(android.R.layout.simple_list_item_1, padre, false);
                vista.setTypeface(null, Typeface.BOLD);
                vista.setTextColor(0xFF757575);
            }
            vista.setText(fila.texto);
            return vista;
        }
    }
}