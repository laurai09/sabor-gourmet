package com.saborgourmet.movil.ui.menu;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.saborgourmet.movil.databinding.ActivityMenuBinding;
import com.saborgourmet.movil.modelo.Producto;
import com.saborgourmet.movil.repositorio.CallbackRepositorio;
import com.saborgourmet.movil.repositorio.RestauranteRepositorio;
import com.saborgourmet.movil.ui.carrito.CarritoActivity;
import com.saborgourmet.movil.util.CarritoManager;
import com.saborgourmet.movil.util.Constantes;

import java.util.List;

/**
 * Muestra el menu de productos de un restaurante concreto y permite
 * agregar items al carrito compartido (CarritoManager).
 */
public class MenuActivity extends AppCompatActivity {

    private ActivityMenuBinding binding;
    private final RestauranteRepositorio repositorio = new RestauranteRepositorio();
    private ProductoAdapter adapter;
    private long idRestaurante;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMenuBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        idRestaurante = getIntent().getLongExtra(Constantes.EXTRA_ID_RESTAURANTE, -1);
        String nombreRestaurante = getIntent().getStringExtra(Constantes.EXTRA_NOMBRE_RESTAURANTE);
        binding.textoTituloRestaurante.setText(nombreRestaurante);

        // Si se cambia de restaurante se vacia el carrito para no mezclar pedidos.
        if (CarritoManager.obtenerInstancia().getIdRestauranteActual() != idRestaurante) {
            CarritoManager.obtenerInstancia().vaciar();
            CarritoManager.obtenerInstancia().setIdRestauranteActual(idRestaurante);
        }

        adapter = new ProductoAdapter(this::agregarAlCarrito);
        binding.listaProductos.setLayoutManager(new LinearLayoutManager(this));
        binding.listaProductos.setAdapter(adapter);

        binding.botonVerCarrito.setOnClickListener(v ->
                startActivity(new Intent(this, CarritoActivity.class)));

        cargarMenu();
    }

    private void cargarMenu() {
        binding.progreso.setVisibility(android.view.View.VISIBLE);
        repositorio.obtenerMenu(idRestaurante, new CallbackRepositorio<List<Producto>>() {
            @Override
            public void alExito(List<Producto> resultado) {
                binding.progreso.setVisibility(android.view.View.GONE);
                adapter.actualizarLista(resultado);
            }

            @Override
            public void alError(String mensajeError) {
                binding.progreso.setVisibility(android.view.View.GONE);
                Toast.makeText(MenuActivity.this, mensajeError, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void agregarAlCarrito(Producto producto) {
        CarritoManager.obtenerInstancia().agregarProducto(producto, 1);
        actualizarContadorCarrito();
        Toast.makeText(this, producto.getNombre() + " agregado al carrito", Toast.LENGTH_SHORT).show();
    }

    private void actualizarContadorCarrito() {
        int total = CarritoManager.obtenerInstancia().contarItems();
        binding.botonVerCarrito.setText(getString(com.saborgourmet.movil.R.string.ver_carrito_formato, total));
    }

    @Override
    protected void onResume() {
        super.onResume();
        actualizarContadorCarrito();
    }
}
