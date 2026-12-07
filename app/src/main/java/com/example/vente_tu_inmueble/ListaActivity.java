package com.example.vente_tu_inmueble;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class ListaActivity extends AppCompatActivity {

    TextView txtTitulo;
    ListView lvRegistros;
    Button btnNuevo, btnVolver;
    BaseDatosApp bdPrestamos;

    String tipo;
    List<Integer> ids = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista);

        txtTitulo = findViewById(R.id.txtTitulo);
        lvRegistros = findViewById(R.id.lvRegistros);
        btnNuevo = findViewById(R.id.btnNuevo);
        btnVolver = findViewById(R.id.btnVolver);

        bdPrestamos = new BaseDatosApp(this);
        tipo = getIntent().getStringExtra("tipo");
        txtTitulo.setText(obtenerTitulo());

        lvRegistros.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                mostrarOpciones(ids.get(position));
            }
        });

        btnNuevo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirFormulario(-1);
            }
        });

        btnVolver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    // se recarga al volver del formulario
    @Override
    protected void onResume() {
        super.onResume();
        cargarLista();
    }

    private void cargarLista() {
        ids.clear();
        List<String> registros;

        switch (tipo) {
            case "clientes":
                registros = bdPrestamos.listarClientes(ids);
                break;
            case "tipos":
                registros = bdPrestamos.listarTiposPrestamo(ids);
                break;
            case "prestamos":
                registros = bdPrestamos.listarPrestamos(ids);
                break;
            case "cuotas":
                registros = bdPrestamos.listarCuotas(ids);
                break;
            case "pagos":
                registros = bdPrestamos.listarPagos(ids);
                break;
            default:
                registros = new ArrayList<>();
        }

        ArrayAdapter<String> adaptador = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, registros);
        lvRegistros.setAdapter(adaptador);
    }

    private String obtenerTitulo() {
        switch (tipo) {
            case "clientes":
                return "Clientes";
            case "tipos":
                return "Tipos de préstamo";
            case "prestamos":
                return "Préstamos";
            case "cuotas":
                return "Cuotas";
            default:
                return "Pagos";
        }
    }

    private void abrirFormulario(int id) {
        Intent intent;

        switch (tipo) {
            case "clientes":
                intent = new Intent(this, AddClienteActivity.class);
                break;
            case "tipos":
                intent = new Intent(this, AddTipoPrestamoActivity.class);
                break;
            case "prestamos":
                intent = new Intent(this, AddPrestamoActivity.class);
                break;
            case "cuotas":
                intent = new Intent(this, AddCuotaActivity.class);
                break;
            default:
                intent = new Intent(this, AddPagoActivity.class);
        }

        if (id != -1) {
            intent.putExtra("id", id);
        }
        startActivity(intent);
    }

    private void mostrarOpciones(final int id) {
        new AlertDialog.Builder(this)
                .setTitle("¿Qué deseas hacer?")
                .setItems(new String[]{"Editar", "Eliminar"}, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (which == 0) {
                            abrirFormulario(id);
                        } else {
                            confirmarEliminar(id);
                        }
                    }
                })
                .show();
    }

    private void confirmarEliminar(final int id) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar")
                .setMessage("Se eliminará el registro y todo lo que dependa de él. ¿Continuar?")
                .setPositiveButton("Eliminar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        eliminar(id);
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void eliminar(int id) {
        boolean exito;

        switch (tipo) {
            case "clientes":
                exito = bdPrestamos.eliminarCliente(id);
                break;
            case "tipos":
                exito = bdPrestamos.eliminarTipoPrestamo(id);
                break;
            case "prestamos":
                exito = bdPrestamos.eliminarPrestamo(id);
                break;
            case "cuotas":
                exito = bdPrestamos.eliminarCuota(id);
                break;
            default:
                exito = bdPrestamos.eliminarPago(id);
        }

        if (exito) {
            Toast.makeText(this, "Registro eliminado", Toast.LENGTH_SHORT).show();
            cargarLista();
        } else {
            Toast.makeText(this, "Error al eliminar", Toast.LENGTH_SHORT).show();
        }
    }
}
