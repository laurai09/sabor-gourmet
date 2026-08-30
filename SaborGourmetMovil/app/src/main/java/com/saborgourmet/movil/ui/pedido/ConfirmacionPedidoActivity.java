package com.saborgourmet.movil.ui.pedido;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.saborgourmet.movil.databinding.ActivityConfirmacionBinding;
import com.saborgourmet.movil.modelo.Pedido;
import com.saborgourmet.movil.repositorio.CallbackRepositorio;
import com.saborgourmet.movil.repositorio.PedidoRepositorio;
import com.saborgourmet.movil.util.Constantes;
import com.saborgourmet.movil.util.SesionManager;

import java.util.Locale;

/**
 * Ultima pantalla del flujo de compra: consulta al backend real el
 * estado del pedido recien creado y lo muestra al usuario. Cierra el
 * ciclo de navegacion: Login -> Restaurantes -> Menu -> Carrito -> Confirmacion.
 */
public class ConfirmacionPedidoActivity extends AppCompatActivity {

    private ActivityConfirmacionBinding binding;
    private final PedidoRepositorio repositorio = new PedidoRepositorio();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityConfirmacionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        long idPedido = getIntent().getLongExtra(Constantes.EXTRA_ID_PEDIDO, -1);
        String token = SesionManager.obtenerInstancia(this).obtenerTokenConEsquema();

        repositorio.consultarPedido(token, idPedido, new CallbackRepositorio<Pedido>() {
            @Override
            public void alExito(Pedido pedido) {
                binding.textoNumeroPedido.setText(String.format(Locale.getDefault(),
                        "Pedido #%d", pedido.getId()));
                binding.textoEstadoPedido.setText(pedido.getEstado().name());
                binding.textoTotalPedido.setText(String.format(Locale.getDefault(),
                        "Total: $ %,.0f", pedido.getTotal()));
            }

            @Override
            public void alError(String mensajeError) {
                Toast.makeText(ConfirmacionPedidoActivity.this, mensajeError, Toast.LENGTH_LONG).show();
            }
        });

        binding.botonVolverInicio.setOnClickListener(v -> finishAffinity());
    }
}
