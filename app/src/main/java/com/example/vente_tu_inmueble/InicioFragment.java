package com.example.vente_tu_inmueble;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

/**
 * Pantalla principal: lista de inmuebles publicados (Read del CRUD).
 */
public class InicioFragment extends Fragment {

    /** Clave usada para pasar un Inmueble por Bundle entre fragments. */
    public static final String ARG_INMUEBLE = "arg_inmueble";

    private RecyclerView recyclerInmuebles;
    private TextView textListaVacia;
    private InmuebleAdapter adapter;
    private InmuebleRepositorio repositorio;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_inicio, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View vista, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(vista, savedInstanceState);

        repositorio = InmuebleRepositorio.getInstancia(requireContext());

        recyclerInmuebles = vista.findViewById(R.id.recyclerInmuebles);
        textListaVacia = vista.findViewById(R.id.textListaVacia);
        FloatingActionButton fabAgregar = vista.findViewById(R.id.fabAgregarInmueble);

        recyclerInmuebles.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new InmuebleAdapter(repositorio.obtenerTodos(), this::abrirDetalle);
        recyclerInmuebles.setAdapter(adapter);

        fabAgregar.setOnClickListener(v ->
                Navigation.findNavController(vista)
                        .navigate(R.id.action_inicioFragment_to_agregarInmuebleFragment));

        actualizarListaVisible();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresca la lista al volver de Agregar/Editar/Eliminar.
        if (adapter != null) {
            adapter.actualizarLista(repositorio.obtenerTodos());
            actualizarListaVisible();
        }
    }

    private void abrirDetalle(Inmueble inmueble) {
        Bundle argumentos = new Bundle();
        argumentos.putSerializable(ARG_INMUEBLE, inmueble);
        Navigation.findNavController(requireView())
                .navigate(R.id.action_inicioFragment_to_detalleInmuebleFragment, argumentos);
    }

    private void actualizarListaVisible() {
        List<Inmueble> lista = repositorio.obtenerTodos();
        boolean listaVacia = lista.isEmpty();
        textListaVacia.setVisibility(listaVacia ? View.VISIBLE : View.GONE);
        recyclerInmuebles.setVisibility(listaVacia ? View.GONE : View.VISIBLE);
    }
}
