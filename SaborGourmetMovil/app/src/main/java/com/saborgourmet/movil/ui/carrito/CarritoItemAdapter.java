package com.saborgourmet.movil.ui.carrito;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.saborgourmet.movil.databinding.ItemCarritoBinding;
import com.saborgourmet.movil.modelo.DetallePedido;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Adaptador reutilizable para mostrar los items del carrito de compras. */
public class CarritoItemAdapter extends RecyclerView.Adapter<CarritoItemAdapter.CarritoViewHolder> {

    public interface AlEliminarListener {
        void alEliminar(DetallePedido item);
    }

    private final List<DetallePedido> items = new ArrayList<>();
    private final AlEliminarListener listener;

    public CarritoItemAdapter(AlEliminarListener listener) {
        this.listener = listener;
    }

    public void actualizarLista(List<DetallePedido> nuevaLista) {
        items.clear();
        items.addAll(nuevaLista);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CarritoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCarritoBinding binding = ItemCarritoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CarritoViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CarritoViewHolder holder, int position) {
        holder.enlazar(items.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class CarritoViewHolder extends RecyclerView.ViewHolder {
        private final ItemCarritoBinding binding;

        CarritoViewHolder(ItemCarritoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void enlazar(DetallePedido item, AlEliminarListener listener) {
            binding.textoNombreItem.setText(item.getNombreProducto());
            binding.textoCantidad.setText("x" + item.getCantidad());
            binding.textoSubtotal.setText(String.format(Locale.getDefault(), "$ %,.0f", item.getSubtotal()));
            binding.botonEliminar.setOnClickListener(v -> listener.alEliminar(item));
        }
    }
}
