package com.example.vente_tu_inmueble;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.google.android.material.textfield.TextInputEditText;

/**
 * Formulario para publicar un inmueble nuevo (Create) o editar uno existente (Update).
 * Si llega un Inmueble por argumento, el formulario entra en modo edición.
 */
public class AgregarInmuebleFragment extends Fragment {

    private Inmueble inmuebleEnEdicion;

    private TextInputEditText editTitulo;
    private TextInputEditText editPrecio;
    private TextInputEditText editUbicacion;
    private TextInputEditText editDescripcion;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_agregar, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View vista, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(vista, savedInstanceState);

        TextView textFormTitulo = vista.findViewById(R.id.textFormTitulo);
        editTitulo = vista.findViewById(R.id.editTitulo);
        editPrecio = vista.findViewById(R.id.editPrecio);
        editUbicacion = vista.findViewById(R.id.editUbicacion);
        editDescripcion = vista.findViewById(R.id.editDescripcion);
        View btnGuardar = vista.findViewById(R.id.btnGuardarInmueble);

        Bundle argumentos = getArguments();
        if (argumentos != null) {
            inmuebleEnEdicion = (Inmueble) argumentos.getSerializable(InicioFragment.ARG_INMUEBLE);
        }

        if (inmuebleEnEdicion != null) {
            textFormTitulo.setText(R.string.title_editar_inmueble);
            editTitulo.setText(inmuebleEnEdicion.getTitulo());
            editPrecio.setText(String.valueOf(inmuebleEnEdicion.getPrecio()));
            editUbicacion.setText(inmuebleEnEdicion.getUbicacion());
            editDescripcion.setText(inmuebleEnEdicion.getDescripcion());
        }

        btnGuardar.setOnClickListener(v -> guardarInmueble(vista));
    }

    private void guardarInmueble(View vista) {
        String titulo = textoDe(editTitulo);
        String precioTexto = textoDe(editPrecio);
        String ubicacion = textoDe(editUbicacion);
        String descripcion = textoDe(editDescripcion);

        if (TextUtils.isEmpty(titulo) || TextUtils.isEmpty(precioTexto)
                || TextUtils.isEmpty(ubicacion) || TextUtils.isEmpty(descripcion)) {
            Toast.makeText(requireContext(), R.string.msg_campos_vacios, Toast.LENGTH_SHORT).show();
            return;
        }

        double precio;
        try {
            precio = Double.parseDouble(precioTexto.replace(',', '.'));
        } catch (NumberFormatException excepcion) {
            Toast.makeText(requireContext(), R.string.msg_precio_invalido, Toast.LENGTH_SHORT).show();
            return;
        }

        if (!Double.isFinite(precio) || precio <= 0) {
            Toast.makeText(requireContext(), R.string.msg_precio_invalido, Toast.LENGTH_SHORT).show();
            return;
        }

        InmuebleRepositorio repositorio = InmuebleRepositorio.getInstancia(requireContext());

        if (inmuebleEnEdicion != null) {
            Inmueble inmuebleActualizado = new Inmueble(inmuebleEnEdicion.getId(), titulo,
                    precio, ubicacion, descripcion);
            if (!repositorio.actualizar(inmuebleActualizado)) {
                Toast.makeText(requireContext(), R.string.msg_guardar_inmueble_error, Toast.LENGTH_SHORT).show();
                return;
            }
            Toast.makeText(requireContext(), R.string.msg_inmueble_actualizado, Toast.LENGTH_SHORT).show();
        } else {
            Inmueble inmuebleCreado = repositorio.agregar(
                    new Inmueble(0, titulo, precio, ubicacion, descripcion));
            if (inmuebleCreado.getId() <= 0) {
                Toast.makeText(requireContext(), R.string.msg_guardar_inmueble_error, Toast.LENGTH_SHORT).show();
                return;
            }
            Toast.makeText(requireContext(), R.string.msg_inmueble_creado, Toast.LENGTH_SHORT).show();
        }

        Navigation.findNavController(vista)
                .navigate(R.id.action_agregarInmuebleFragment_to_inicioFragment);
    }

    private String textoDe(TextInputEditText campo) {
        return campo.getText() == null ? "" : campo.getText().toString().trim();
    }
}
