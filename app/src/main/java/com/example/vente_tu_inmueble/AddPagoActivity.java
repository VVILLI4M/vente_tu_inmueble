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

public class AddPagoActivity extends AppCompatActivity {

    Spinner spnCuota, spnMetodo;
    EditText edtFecha, edtMonto;
    Button btnGuardar, btnLimpiar, btnVolver;
    BaseDatosApp bdPrestamos;

    List<Integer> idsCuotas = new ArrayList<>();
    String[] metodos = {"Efectivo", "Transferencia", "Tarjeta"};

    int idEditar = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.formulario_pago);

        spnCuota = findViewById(R.id.spnCuota);
        spnMetodo = findViewById(R.id.spnMetodo);
        edtFecha = findViewById(R.id.edtFecha);
        edtMonto = findViewById(R.id.edtMonto);

        btnGuardar = findViewById(R.id.btnGuardar);
        btnLimpiar = findViewById(R.id.btnLimpiar);
        btnVolver = findViewById(R.id.btnVolver);

        bdPrestamos = new BaseDatosApp(this);

        cargarCuotas();

        ArrayAdapter<String> adaptadorMetodo = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, metodos);
        adaptadorMetodo.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnMetodo.setAdapter(adaptadorMetodo);

        idEditar = getIntent().getIntExtra("id", -1);
        if (idEditar != -1) {
            String[] datos = bdPrestamos.obtenerPagoPorId(idEditar);
            if (datos != null) {
                spnCuota.setSelection(idsCuotas.indexOf(Integer.parseInt(datos[0])));
                edtFecha.setText(datos[1]);
                edtMonto.setText(datos[2]);
                spnMetodo.setSelection(Arrays.asList(metodos).indexOf(datos[3]));
            }
            btnGuardar.setText("Actualizar");
        }

        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (idsCuotas.isEmpty()) {
                    Toast.makeText(AddPagoActivity.this, "Primero registra una cuota", Toast.LENGTH_SHORT).show();
                    return;
                }

                String fecha = edtFecha.getText().toString().trim();
                String montoTexto = edtMonto.getText().toString().trim();

                if (fecha.isEmpty() || montoTexto.isEmpty()) {
                    Toast.makeText(AddPagoActivity.this, "Fecha y monto son obligatorios", Toast.LENGTH_SHORT).show();
                    return;
                }

                int cuotaId = idsCuotas.get(spnCuota.getSelectedItemPosition());
                double monto = Double.parseDouble(montoTexto);
                String metodo = spnMetodo.getSelectedItem().toString();

                boolean exito;
                if (idEditar == -1) {
                    exito = bdPrestamos.insertarPago(cuotaId, fecha, monto, metodo);
                } else {
                    exito = bdPrestamos.actualizarPago(idEditar, cuotaId, fecha, monto, metodo);
                }

                if (exito) {
                    if (idEditar == -1) {
                        Toast.makeText(AddPagoActivity.this, "Pago registrado con éxito", Toast.LENGTH_SHORT).show();
                        limpiarCampos();
                    } else {
                        Toast.makeText(AddPagoActivity.this, "Pago actualizado con éxito", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                } else {
                    Toast.makeText(AddPagoActivity.this, "Error al guardar en la base de datos", Toast.LENGTH_SHORT).show();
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

    private void cargarCuotas() {
        idsCuotas.clear();
        List<String> nombres = bdPrestamos.obtenerResumenCuotas(idsCuotas);
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, nombres);
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnCuota.setAdapter(adaptador);
    }

    private void limpiarCampos() {
        edtFecha.setText("");
        edtMonto.setText("");
    }
}
