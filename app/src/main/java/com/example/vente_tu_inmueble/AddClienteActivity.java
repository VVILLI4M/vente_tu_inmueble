package com.example.vente_tu_inmueble;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AddClienteActivity extends AppCompatActivity {

    EditText edtNombre, edtApellido, edtCi, edtEmail, edtTelefono, edtDireccion;
    Button btnGuardar, btnLimpiar, btnVolver;
    BaseDatosApp bdPrestamos;

    int idEditar = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.formulario_cliente);

        edtNombre = findViewById(R.id.edtNombre);
        edtApellido = findViewById(R.id.edtApellido);
        edtCi = findViewById(R.id.edtCi);
        edtEmail = findViewById(R.id.edtEmail);
        edtTelefono = findViewById(R.id.edtTelefono);
        edtDireccion = findViewById(R.id.edtDireccion);

        btnGuardar = findViewById(R.id.btnGuardar);
        btnLimpiar = findViewById(R.id.btnLimpiar);
        btnVolver = findViewById(R.id.btnVolver);

        bdPrestamos = new BaseDatosApp(this);

        idEditar = getIntent().getIntExtra("id", -1);
        if (idEditar != -1) {
            String[] datos = bdPrestamos.obtenerClientePorId(idEditar);
            if (datos != null) {
                edtNombre.setText(datos[0]);
                edtApellido.setText(datos[1]);
                edtCi.setText(datos[2]);
                edtEmail.setText(datos[3]);
                edtTelefono.setText(datos[4]);
                edtDireccion.setText(datos[5]);
            }
            btnGuardar.setText("Actualizar");
        }

        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String nombre = edtNombre.getText().toString().trim();
                String apellido = edtApellido.getText().toString().trim();
                String ci = edtCi.getText().toString().trim();
                String email = edtEmail.getText().toString().trim();
                String telefono = edtTelefono.getText().toString().trim();
                String direccion = edtDireccion.getText().toString().trim();

                if (nombre.isEmpty() || apellido.isEmpty() || ci.isEmpty()) {
                    Toast.makeText(AddClienteActivity.this, "Nombre, apellido y CI son obligatorios", Toast.LENGTH_SHORT).show();
                    return;
                }

                boolean existe;
                if (idEditar == -1) {
                    existe = bdPrestamos.existeCliente(ci);
                } else {
                    existe = bdPrestamos.existeCliente(ci, idEditar);
                }

                if (existe) {
                    Toast.makeText(AddClienteActivity.this, "El cliente con este CI ya existe", Toast.LENGTH_SHORT).show();
                    return;
                }

                boolean exito;
                if (idEditar == -1) {
                    exito = bdPrestamos.insertarCliente(nombre, apellido, ci, email, telefono, direccion);
                } else {
                    exito = bdPrestamos.actualizarCliente(idEditar, nombre, apellido, ci, email, telefono, direccion);
                }

                if (exito) {
                    if (idEditar == -1) {
                        Toast.makeText(AddClienteActivity.this, "Cliente registrado con éxito", Toast.LENGTH_SHORT).show();
                        limpiarCampos();
                    } else {
                        Toast.makeText(AddClienteActivity.this, "Cliente actualizado con éxito", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                } else {
                    Toast.makeText(AddClienteActivity.this, "Error al guardar en la base de datos", Toast.LENGTH_SHORT).show();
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
        edtApellido.setText("");
        edtCi.setText("");
        edtEmail.setText("");
        edtTelefono.setText("");
        edtDireccion.setText("");
    }
}
