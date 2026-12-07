package com.example.vente_tu_inmueble;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AddPrestamoActivity extends AppCompatActivity {

    Spinner spnCliente, spnTipoPrestamo, spnInmueble, spnEstado;
    EditText edtMonto, edtFecha;
    Button btnGuardar, btnLimpiar, btnVolver;
    BaseDatosApp bdPrestamos;

    List<Integer> idsClientes = new ArrayList<>();
    List<Integer> idsTipos = new ArrayList<>();
    List<Integer> idsInmuebles = new ArrayList<>();
    String[] estados = {"Activo", "Pagado", "Vencido"};

    int idEditar = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.formulario_prestamo);

        spnCliente = findViewById(R.id.spnCliente);
        spnTipoPrestamo = findViewById(R.id.spnTipoPrestamo);
        spnInmueble = findViewById(R.id.spnInmueble);
        spnEstado = findViewById(R.id.spnEstado);
        edtMonto = findViewById(R.id.edtMonto);
        edtFecha = findViewById(R.id.edtFecha);

        btnGuardar = findViewById(R.id.btnGuardar);
        btnLimpiar = findViewById(R.id.btnLimpiar);
        btnVolver = findViewById(R.id.btnVolver);

        bdPrestamos = new BaseDatosApp(this);

        cargarClientes();
        cargarTiposPrestamo();
        cargarInmuebles();

        ArrayAdapter<String> adaptadorEstado = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, estados);
        adaptadorEstado.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnEstado.setAdapter(adaptadorEstado);

        idEditar = getIntent().getIntExtra("id", -1);
        if (idEditar != -1) {
            String[] datos = bdPrestamos.obtenerPrestamoPorId(idEditar);
            if (datos != null) {
                spnCliente.setSelection(idsClientes.indexOf(Integer.parseInt(datos[0])));
                spnTipoPrestamo.setSelection(idsTipos.indexOf(Integer.parseInt(datos[1])));
                edtMonto.setText(datos[2]);
                edtFecha.setText(datos[3]);
                spnEstado.setSelection(Arrays.asList(estados).indexOf(datos[4]));
                spnInmueble.setSelection(Math.max(0, idsInmuebles.indexOf(Integer.parseInt(datos[5]))));
            }
            btnGuardar.setText("Actualizar");
        } else {
            // Préstamo nuevo: fecha de hoy y, si viene desde el detalle de un inmueble, lo deja seleccionado
            edtFecha.setText(new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()));

            int inmuebleIdExtra = getIntent().getIntExtra("inmueble_id", -1);
            if (inmuebleIdExtra != -1) {
                spnInmueble.setSelection(Math.max(0, idsInmuebles.indexOf(inmuebleIdExtra)));
            }
            double montoSugerido = getIntent().getDoubleExtra("monto_sugerido", -1);
            if (montoSugerido > 0) {
                edtMonto.setText(String.format(Locale.US, "%.2f", montoSugerido));
            }
        }

        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (idsClientes.isEmpty() || idsTipos.isEmpty()) {
                    Toast.makeText(AddPrestamoActivity.this, "Primero registra un cliente y un tipo de préstamo", Toast.LENGTH_SHORT).show();
                    return;
                }

                String montoTexto = edtMonto.getText().toString().trim();
                String fecha = edtFecha.getText().toString().trim();

                if (montoTexto.isEmpty() || fecha.isEmpty()) {
                    Toast.makeText(AddPrestamoActivity.this, "Monto y fecha son obligatorios", Toast.LENGTH_SHORT).show();
                    return;
                }

                int clienteId = idsClientes.get(spnCliente.getSelectedItemPosition());
                int tipoPrestamoId = idsTipos.get(spnTipoPrestamo.getSelectedItemPosition());
                double monto;
                try {
                    monto = Double.parseDouble(montoTexto);
                } catch (NumberFormatException e) {
                    Toast.makeText(AddPrestamoActivity.this, "Ingresa un monto válido", Toast.LENGTH_SHORT).show();
                    return;
                }
                int inmuebleId = idsInmuebles.get(spnInmueble.getSelectedItemPosition());
                String estado = spnEstado.getSelectedItem().toString();

                boolean exito;
                if (idEditar == -1) {
                    exito = bdPrestamos.insertarPrestamo(clienteId, tipoPrestamoId, inmuebleId, monto, fecha, estado);
                } else {
                    exito = bdPrestamos.actualizarPrestamo(idEditar, clienteId, tipoPrestamoId, inmuebleId, monto, fecha, estado);
                }

                if (exito) {
                    if (idEditar == -1) {
                        Toast.makeText(AddPrestamoActivity.this, "Préstamo registrado con éxito", Toast.LENGTH_SHORT).show();
                        limpiarCampos();
                    } else {
                        Toast.makeText(AddPrestamoActivity.this, "Préstamo actualizado con éxito", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                } else {
                    Toast.makeText(AddPrestamoActivity.this, "Error al guardar en la base de datos", Toast.LENGTH_SHORT).show();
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

    private void cargarClientes() {
        idsClientes.clear();
        List<String> nombres = bdPrestamos.obtenerNombresClientes(idsClientes);
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, nombres);
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnCliente.setAdapter(adaptador);
    }

    private void cargarTiposPrestamo() {
        idsTipos.clear();
        List<String> nombres = bdPrestamos.obtenerNombresTiposPrestamo(idsTipos);
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, nombres);
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnTipoPrestamo.setAdapter(adaptador);
    }

    private void cargarInmuebles() {
        idsInmuebles.clear();
        idsInmuebles.add(-1);
        List<String> nombres = new ArrayList<>();
        nombres.add(getString(R.string.sin_inmueble));

        List<Integer> ids = new ArrayList<>();
        nombres.addAll(bdPrestamos.obtenerNombresInmuebles(ids));
        idsInmuebles.addAll(ids);

        ArrayAdapter<String> adaptador = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, nombres);
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnInmueble.setAdapter(adaptador);
    }

    private void limpiarCampos() {
        edtMonto.setText("");
        edtFecha.setText("");
    }
}
