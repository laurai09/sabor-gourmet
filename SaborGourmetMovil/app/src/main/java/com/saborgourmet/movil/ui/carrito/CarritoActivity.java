package com.saborgourmet.movil.ui.carrito;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.saborgourmet.movil.databinding.ActivityCarritoBinding;
import com.saborgourmet.movil.modelo.Pedido;
import com.saborgourmet.movil.repositorio.CallbackRepositorio;
import com.saborgourmet.movil.repositorio.PedidoRepositorio;
import com.saborgourmet.movil.ui.pedido.ConfirmacionPedidoActivity;
import com.saborgourmet.movil.util.CarritoManager;
import com.saborgourmet.movil.util.Constantes;
import com.saborgourmet.movil.util.SesionManager;

import java.util.Locale;

/**
 * Muestra el resumen del carrito y permite confirmar el pedido, que se
 * envia al backend real mediante PedidoRepositorio.
 */
public class CarritoActivity extends AppCompatActivity {

    private ActivityCarritoBinding binding;
    private final PedidoRepositorio pedidoRepositorio = new PedidoRepositorio();
    private CarritoItemAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCarritoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        adapter = new CarritoItemAdapter(item -> {
            CarritoManager.obtenerInstancia().quitarProducto(item.getIdProducto());
            refrescarVista();
        });
        binding.listaCarrito.setLayoutManager(new LinearLayoutManager(this));
        binding.listaCarrito.setAdapter(adapter);

        binding.botonConfirmarPedido.setOnClickListener(v -> confirmarPedido());

        refrescarVista();
    }

    private void refrescarVista() {
        CarritoManager carrito = CarritoManager.obtenerInstancia();
        adapter.actualizarLista(carrito.obtenerItems());
        binding.textoTotal.setText(String.format(Locale.getDefault(), "Total: $ %,.0f", carrito.calcularTotal()));
        binding.botonConfirmarPedido.setEnabled(!carrito.obtenerItems().isEmpty());
    }

    private void confirmarPedido() {
        CarritoManager carrito = CarritoManager.obtenerInstancia();
        Pedido pedido = new Pedido();
        pedido.setIdRestaurante(carrito.getIdRestauranteActual());
        pedido.setIdUsuario(SesionManager.obtenerInstancia(this).obtenerIdUsuario());
        pedido.setDetalles(carrito.obtenerItems());
        pedido.setDireccionEntrega(binding.campoDireccion.getText().toString().trim());

        if (pedido.getDireccionEntrega().isEmpty()) {
            Toast.makeText(this, "Ingresa la direccion de entrega", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.progreso.setVisibility(android.view.View.VISIBLE);
        String token = SesionManager.obtenerInstancia(this).obtenerTokenConEsquema();

        pedidoRepositorio.crearPedido(token, pedido, new CallbackRepositorio<Pedido>() {
            @Override
            public void alExito(Pedido resultado) {
                binding.progreso.setVisibility(android.view.View.GONE);
                CarritoManager.obtenerInstancia().vaciar();

                Intent intent = new Intent(CarritoActivity.this, ConfirmacionPedidoActivity.class);
                intent.putExtra(Constantes.EXTRA_ID_PEDIDO, resultado.getId());
                startActivity(intent);
                finish();
            }

            @Override
            public void alError(String mensajeError) {
                binding.progreso.setVisibility(android.view.View.GONE);
                Toast.makeText(CarritoActivity.this, mensajeError, Toast.LENGTH_LONG).show();
            }
        });
    }
}
