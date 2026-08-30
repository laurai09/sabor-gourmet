package com.saborgourmet.movil.ui.menu;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.saborgourmet.movil.databinding.ItemProductoBinding;
import com.saborgourmet.movil.modelo.Producto;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Adaptador reutilizable para mostrar el menu (productos) de un
 * restaurante, con un boton para agregar cada producto al carrito.
 */
public class ProductoAdapter extends RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder> {

    public interface AlAgregarListener {
        void alAgregar(Producto producto);
    }

    private final List<Producto> productos = new ArrayList<>();
    private final AlAgregarListener listener;

    public ProductoAdapter(AlAgregarListener listener) {
        this.listener = listener;
    }

    public void actualizarLista(List<Producto> nuevaLista) {
        productos.clear();
        productos.addAll(nuevaLista);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemProductoBinding binding = ItemProductoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ProductoViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder holder, int position) {
        holder.enlazar(productos.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return productos.size();
    }

    static class ProductoViewHolder extends RecyclerView.ViewHolder {
        private final ItemProductoBinding binding;

        ProductoViewHolder(ItemProductoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void enlazar(Producto producto, AlAgregarListener listener) {
            binding.textoNombreProducto.setText(producto.getNombre());
            binding.textoDescripcion.setText(producto.getDescripcion());
            binding.textoPrecio.setText(String.format(Locale.getDefault(), "$ %,.0f", producto.getPrecio()));
            binding.botonAgregar.setEnabled(producto.isDisponible());

            Glide.with(binding.getRoot().getContext())
                    .load(producto.getUrlImagen())
                    .centerCrop()
                    .into(binding.imagenProducto);

            binding.botonAgregar.setOnClickListener(v -> listener.alAgregar(producto));
        }
    }
}
