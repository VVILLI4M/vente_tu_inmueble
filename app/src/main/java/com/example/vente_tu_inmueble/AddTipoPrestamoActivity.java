package com.example.vente_tu_inmueble;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AddTipoPrestamoActivity extends AppCompatActivity {

    EditText edtNombre, edtInteres, edtPlazo, edtDescripcion;
    Button btnGuardar, btnLimpiar, btnVolver;
    BaseDatosApp bdPrestamos;

    int idEditar = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.formulario_tipo_prestamo);

        edtNombre = findViewById(R.id.edtNombre);
        edtInteres = findViewById(R.id.edtInteres);
        edtPlazo = findViewById(R.id.edtPlazo);
        edtDescripcion = findViewById(R.id.edtDescripcion);

        btnGuardar = findViewById(R.id.btnGuardar);
        btnLimpiar = findViewById(R.id.btnLimpiar);
        btnVolver = findViewById(R.id.btnVolver);

        bdPrestamos = new BaseDatosApp(this);

        idEditar = getIntent().getIntExtra("id", -1);
        if (idEditar != -1) {
            String[] datos = bdPrestamos.obtenerTipoPrestamoPorId(idEditar);
            if (datos != null) {
                edtNombre.setText(datos[0]);
                edtInteres.setText(datos[1]);
                edtPlazo.setText(datos[2]);
                edtDescripcion.setText(datos[3]);
            }
            btnGuardar.setText("Actualizar");
        }

        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nombre = edtNombre.getText().toString().trim();
                String interesTexto = edtInteres.getText().toString().trim();
                String plazoTexto = edtPlazo.getText().toString().trim();
                String descripcion = edtDescripcion.getText().toString().trim();

                if (nombre.isEmpty() || interesTexto.isEmpty() || plazoTexto.isEmpty()) {
                    Toast.makeText(AddTipoPrestamoActivity.this, "Nombre, interés y plazo son obligatorios", Toast.LENGTH_SHORT).show();
                    return;
                }

                double interes = Double.parseDouble(interesTexto);
                int plazo = Integer.parseInt(plazoTexto);

                boolean exito;
                if (idEditar == -1) {
                    exito = bdPrestamos.insertarTipoPrestamo(nombre, interes, plazo, descripcion);
                } else {
                    exito = bdPrestamos.actualizarTipoPrestamo(idEditar, nombre, interes, plazo, descripcion);
                }

                if (exito) {
                    if (idEditar == -1) {
                        Toast.makeText(AddTipoPrestamoActivity.this, "Tipo de préstamo registrado con éxito", Toast.LENGTH_SHORT).show();
                        limpiarCampos();
                    } else {
                        Toast.makeText(AddTipoPrestamoActivity.this, "Tipo de préstamo actualizado con éxito", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                } else {
                    Toast.makeText(AddTipoPrestamoActivity.this, "Error al guardar en la base de datos", Toast.LENGTH_SHORT).show();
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

    private void limpiarCampos() {
        edtNombre.setText("");
        edtInteres.setText("");
        edtPlazo.setText("");
        edtDescripcion.setText("");
    }
}
