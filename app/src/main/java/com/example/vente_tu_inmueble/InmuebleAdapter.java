package com.example.vente_tu_inmueble;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Adapter del RecyclerView que muestra la lista de inmuebles.
 */
public class InmuebleAdapter extends RecyclerView.Adapter<InmuebleAdapter.InmuebleViewHolder> {

    public interface OnInmuebleClickListener {
        void onInmuebleClick(Inmueble inmueble);
    }

    private List<Inmueble> listaInmuebles;
    private final OnInmuebleClickListener listener;

    public InmuebleAdapter(List<Inmueble> listaInmuebles, OnInmuebleClickListener listener) {
        this.listaInmuebles = listaInmuebles;
        this.listener = listener;
    }

    @NonNull
    @Override
    public InmuebleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_inmueble, parent, false);
        return new InmuebleViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull InmuebleViewHolder holder, int position) {
        holder.bind(listaInmuebles.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return listaInmuebles.size();
    }

    /** Reemplaza la lista mostrada y refresca la vista. */
    public void actualizarLista(List<Inmueble> nuevaLista) {
        this.listaInmuebles = nuevaLista;
        notifyDataSetChanged();
    }

    static class InmuebleViewHolder extends RecyclerView.ViewHolder {

        private final TextView textTitulo;
        private final TextView textPrecio;
        private final TextView textUbicacion;

        InmuebleViewHolder(@NonNull View itemView) {
            super(itemView);
            textTitulo = itemView.findViewById(R.id.textItemTitulo);
            textPrecio = itemView.findViewById(R.id.textItemPrecio);
            textUbicacion = itemView.findViewById(R.id.textItemUbicacion);
        }

        void bind(Inmueble inmueble, OnInmuebleClickListener listener) {
            textTitulo.setText(inmueble.getTitulo());
            textPrecio.setText(itemView.getContext().getString(R.string.formato_precio, inmueble.getPrecio()));
            textUbicacion.setText(inmueble.getUbicacion());
            itemView.setOnClickListener(v -> listener.onInmuebleClick(inmueble));
        }
    }
}
