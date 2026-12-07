package com.example.vente_tu_inmueble;

import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

/**
 * Muestra el detalle de un inmueble y permite editarlo o eliminarlo.
 */
public class DetalleInmuebleFragment extends Fragment implements SensorEventListener {

    private Inmueble inmueble;
    private SensorManager sensorManager;
    private Sensor sensorAcelerometro;
    private Sensor sensorMagnetico;
    private TextView textBrujula;
    private float[] gravedad;
    private float[] campoMagnetico;
    private final float[] matrizRotacion = new float[9];
    private final float[] orientacion = new float[3];

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_detalle, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View vista, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(vista, savedInstanceState);

        Bundle argumentos = getArguments();
        if (argumentos != null) {
            inmueble = (Inmueble) argumentos.getSerializable(InicioFragment.ARG_INMUEBLE);
        }

        if (inmueble == null) {
            Toast.makeText(requireContext(), R.string.msg_inmueble_no_encontrado, Toast.LENGTH_SHORT).show();
            Navigation.findNavController(vista).navigateUp();
            return;
        }

        TextView textTitulo = vista.findViewById(R.id.textDetalleTitulo);
        TextView textPrecio = vista.findViewById(R.id.textDetallePrecio);
        TextView textUbicacion = vista.findViewById(R.id.textDetalleUbicacion);
        TextView textDescripcion = vista.findViewById(R.id.textDetalleDescripcion);
        textBrujula = vista.findViewById(R.id.textBrujula);

        textTitulo.setText(inmueble.getTitulo());
        textPrecio.setText(getString(R.string.formato_precio, inmueble.getPrecio()));
        textUbicacion.setText(inmueble.getUbicacion());
        textDescripcion.setText(inmueble.getDescripcion());

        sensorManager = (SensorManager) requireContext().getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            sensorAcelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            sensorMagnetico = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
            if (sensorAcelerometro != null && sensorMagnetico != null) {
                textBrujula.setText(R.string.msg_sensor_esperando);
            }
        }

        vista.findViewById(R.id.btnVerMapa).setOnClickListener(v -> abrirMapa());

        vista.findViewById(R.id.btnEditar).setOnClickListener(v -> {
            Bundle argumentosEdicion = new Bundle();
            argumentosEdicion.putSerializable(InicioFragment.ARG_INMUEBLE, inmueble);
            Navigation.findNavController(vista)
                    .navigate(R.id.action_detalleInmuebleFragment_to_agregarInmuebleFragment, argumentosEdicion);
        });

        vista.findViewById(R.id.btnEliminar).setOnClickListener(v -> confirmarEliminacion(vista));

        // Abre el formulario de préstamo con este inmueble y su precio ya cargados
        vista.findViewById(R.id.btnFinanciar).setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), AddPrestamoActivity.class);
            intent.putExtra("inmueble_id", inmueble.getId());
            intent.putExtra("monto_sugerido", inmueble.getPrecio());
            startActivity(intent);
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        gravedad = null;
        campoMagnetico = null;

        if (sensorManager != null && sensorAcelerometro != null && sensorMagnetico != null) {
            sensorManager.registerListener(this, sensorAcelerometro, SensorManager.SENSOR_DELAY_UI);
            sensorManager.registerListener(this, sensorMagnetico, SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override
    public void onPause() {
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
        super.onPause();
    }

    @Override
    public void onSensorChanged(SensorEvent evento) {
        if (evento.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            gravedad = evento.values.clone();
        } else if (evento.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
            campoMagnetico = evento.values.clone();
        }

        if (gravedad == null || campoMagnetico == null || textBrujula == null) {
            return;
        }

        boolean tieneOrientacion = SensorManager.getRotationMatrix(
                matrizRotacion, null, gravedad, campoMagnetico);
        if (tieneOrientacion) {
            SensorManager.getOrientation(matrizRotacion, orientacion);
            float grados = (float) Math.toDegrees(orientacion[0]);
            if (grados < 0) {
                grados += 360;
            }

            int indiceDireccion = Math.round(grados / 45f) % 8;
            String direccion = getResources().getStringArray(R.array.puntos_cardinales)[indiceDireccion];
            textBrujula.setText(getString(R.string.formato_brujula, direccion, grados));
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int precision) {
        // La aplicación no necesita reaccionar a cambios de precisión.
    }

    private void abrirMapa() {
        Uri ubicacion = Uri.parse("geo:0,0?q=" + Uri.encode(inmueble.getUbicacion()));
        Intent intent = new Intent(Intent.ACTION_VIEW, ubicacion);
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException excepcion) {
            Toast.makeText(requireContext(), R.string.msg_mapa_no_disponible, Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmarEliminacion(View vista) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.titulo_confirmar_eliminacion)
                .setMessage(R.string.msg_confirmar_eliminacion)
                .setPositiveButton(R.string.btn_eliminar, (dialog, which) -> {
                    InmuebleRepositorio.getInstancia(requireContext()).eliminar(inmueble.getId());
                    Toast.makeText(requireContext(), R.string.msg_inmueble_eliminado, Toast.LENGTH_SHORT).show();
                    Navigation.findNavController(vista)
                            .navigate(R.id.action_detalleInmuebleFragment_to_inicioFragment);
                })
                .setNegativeButton(R.string.btn_cancelar, null)
                .show();
    }
}
