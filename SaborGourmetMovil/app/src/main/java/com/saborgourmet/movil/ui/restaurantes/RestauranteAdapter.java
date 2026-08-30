package com.saborgourmet.movil.ui.restaurantes;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.saborgourmet.movil.databinding.ItemRestauranteBinding;
import com.saborgourmet.movil.modelo.Restaurante;

import java.util.ArrayList;
import java.util.List;

/**
 * Adaptador (patron Adapter) que conecta la lista de restaurantes con el
 * RecyclerView de la pantalla principal. Es un componente reutilizable:
 * solo depende de la lista de Restaurante y de un listener de clic.
 */
public class RestauranteAdapter extends RecyclerView.Adapter<RestauranteAdapter.RestauranteViewHolder> {

    /** Contrato para notificar que el usuario toco un restaurante. */
    public interface AlHacerClicListener {
        void alHacerClic(Restaurante restaurante);
    }

    private final List<Restaurante> restaurantes = new ArrayList<>();
    private final AlHacerClicListener listener;

    public RestauranteAdapter(AlHacerClicListener listener) {
        this.listener = listener;
    }

    public void actualizarLista(List<Restaurante> nuevaLista) {
        restaurantes.clear();
        restaurantes.addAll(nuevaLista);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RestauranteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemRestauranteBinding binding = ItemRestauranteBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new RestauranteViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull RestauranteViewHolder holder, int position) {
        holder.enlazar(restaurantes.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return restaurantes.size();
    }

    static class RestauranteViewHolder extends RecyclerView.ViewHolder {
        private final ItemRestauranteBinding binding;

        RestauranteViewHolder(ItemRestauranteBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void enlazar(Restaurante restaurante, AlHacerClicListener listener) {
            binding.textoNombre.setText(restaurante.getNombre());
            binding.textoCategoria.setText(restaurante.getCategoria());
            binding.textoCalificacion.setText(String.valueOf(restaurante.getCalificacion()));
            binding.textoEstado.setText(restaurante.isAbierto() ? "Abierto" : "Cerrado");

            Glide.with(binding.getRoot().getContext())
                    .load(restaurante.getUrlImagen())
                    .centerCrop()
                    .into(binding.imagenRestaurante);

            binding.getRoot().setOnClickListener(v -> listener.alHacerClic(restaurante));
        }
    }
}
