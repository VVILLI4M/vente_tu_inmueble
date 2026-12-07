package com.example.vente_tu_inmueble;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class FinanciamientoActivity extends AppCompatActivity {

    Button btnClientes, btnTiposPrestamo, btnPrestamos, btnCuotas, btnPagos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_financiamiento);

        btnClientes = findViewById(R.id.btnClientes);
        btnTiposPrestamo = findViewById(R.id.btnTiposPrestamo);
        btnPrestamos = findViewById(R.id.btnPrestamos);
        btnCuotas = findViewById(R.id.btnCuotas);
        btnPagos = findViewById(R.id.btnPagos);

        btnClientes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirLista("clientes");
            }
        });

        btnTiposPrestamo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirLista("tipos");
            }
        });

        btnPrestamos.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirLista("prestamos");
            }
        });

        btnCuotas.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirLista("cuotas");
            }
        });

        btnPagos.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirLista("pagos");
            }
        });
    }

    private void abrirLista(String tipo) {
        Intent intent = new Intent(FinanciamientoActivity.this, ListaActivity.class);
        intent.putExtra("tipo", tipo);
        startActivity(intent);
    }
}
