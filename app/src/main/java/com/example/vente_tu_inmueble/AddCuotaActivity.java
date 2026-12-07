package com.example.vente_tu_inmueble;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AddCuotaActivity extends AppCompatActivity {

    Spinner spnPrestamo, spnEstado;
    EditText edtNumero, edtVencimiento, edtMonto, edtSaldo;
    Button btnGuardar, btnLimpiar, btnVolver;
    BaseDatosApp bdPrestamos;

    List<Integer> idsPrestamos = new ArrayList<>();
    String[] estados = {"Pendiente", "Pagada", "Vencida"};

    int idEditar = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.formulario_cuota);

        spnPrestamo = findViewById(R.id.spnPrestamo);
        spnEstado = findViewById(R.id.spnEstado);
        edtNumero = findViewById(R.id.edtNumero);
        edtVencimiento = findViewById(R.id.edtVencimiento);
        edtMonto = findViewById(R.id.edtMonto);
        edtSaldo = findViewById(R.id.edtSaldo);

        btnGuardar = findViewById(R.id.btnGuardar);
        btnLimpiar = findViewById(R.id.btnLimpiar);
        btnVolver = findViewById(R.id.btnVolver);

        bdPrestamos = new BaseDatosApp(this);

        cargarPrestamos();

        ArrayAdapter<String> adaptadorEstado = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, estados);
        adaptadorEstado.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnEstado.setAdapter(adaptadorEstado);

        idEditar = getIntent().getIntExtra("id", -1);
        if (idEditar != -1) {
            String[] datos = bdPrestamos.obtenerCuotaPorId(idEditar);
            if (datos != null) {
                spnPrestamo.setSelection(idsPrestamos.indexOf(Integer.parseInt(datos[0])));
                edtNumero.setText(datos[1]);
                edtVencimiento.setText(datos[2]);
                edtMonto.setText(datos[3]);
                edtSaldo.setText(datos[4]);
                spnEstado.setSelection(Arrays.asList(estados).indexOf(datos[5]));
            }
            btnGuardar.setText("Actualizar");
        }

        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (idsPrestamos.isEmpty()) {
                    Toast.makeText(AddCuotaActivity.this, "Primero registra un préstamo", Toast.LENGTH_SHORT).show();
                    return;
                }

                String numeroTexto = edtNumero.getText().toString().trim();
                String vencimiento = edtVencimiento.getText().toString().trim();
                String montoTexto = edtMonto.getText().toString().trim();
                String saldoTexto = edtSaldo.getText().toString().trim();

                if (numeroTexto.isEmpty() || vencimiento.isEmpty() || montoTexto.isEmpty() || saldoTexto.isEmpty()) {
                    Toast.makeText(AddCuotaActivity.this, "Todos los campos son obligatorios", Toast.LENGTH_SHORT).show();
                    return;
                }

                int prestamoId = idsPrestamos.get(spnPrestamo.getSelectedItemPosition());
                int numero = Integer.parseInt(numeroTexto);
                double monto = Double.parseDouble(montoTexto);
                double saldo = Double.parseDouble(saldoTexto);
                String estado = spnEstado.getSelectedItem().toString();

                boolean exito;
                if (idEditar == -1) {
                    exito = bdPrestamos.insertarCuota(prestamoId, numero, vencimiento, monto, saldo, estado);
                } else {
                    exito = bdPrestamos.actualizarCuota(idEditar, prestamoId, numero, vencimiento, monto, saldo, estado);
                }

                if (exito) {
                    if (idEditar == -1) {
                        Toast.makeText(AddCuotaActivity.this, "Cuota registrada con éxito", Toast.LENGTH_SHORT).show();
                        limpiarCampos();
                    } else {
                        Toast.makeText(AddCuotaActivity.this, "Cuota actualizada con éxito", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                } else {
                    Toast.makeText(AddCuotaActivity.this, "Error al guardar en la base de datos", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnLimpiar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                limpiarCampos();
            }
        });

        btnVolver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void cargarPrestamos() {
        idsPrestamos.clear();
        List<String> nombres = bdPrestamos.obtenerResumenPrestamos(idsPrestamos);
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, nombres);
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnPrestamo.setAdapter(adaptador);
    }

    private void limpiarCampos() {
        edtNumero.setText("");
        edtVencimiento.setText("");
        edtMonto.setText("");
        edtSaldo.setText("");
    }
}
