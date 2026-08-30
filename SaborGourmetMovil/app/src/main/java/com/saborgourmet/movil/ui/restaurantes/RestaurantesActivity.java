package com.saborgourmet.movil.ui.restaurantes;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.saborgourmet.movil.databinding.ActivityRestaurantesBinding;
import com.saborgourmet.movil.modelo.Restaurante;
import com.saborgourmet.movil.repositorio.CallbackRepositorio;
import com.saborgourmet.movil.repositorio.RestauranteRepositorio;
import com.saborgourmet.movil.ui.menu.MenuActivity;
import com.saborgourmet.movil.util.Constantes;

import java.util.List;

/**
 * Pantalla principal despues del login: lista los restaurantes/
 * emprendimientos afiliados obtenidos del backend real. Al tocar uno,
 * navega a su menu de productos.
 */
public class RestaurantesActivity extends AppCompatActivity {

    private ActivityRestaurantesBinding binding;
    private final RestauranteRepositorio repositorio = new RestauranteRepositorio();
    private RestauranteAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRestaurantesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        adapter = new RestauranteAdapter(this::abrirMenuDeRestaurante);
        binding.listaRestaurantes.setLayoutManager(new LinearLayoutManager(this));
        binding.listaRestaurantes.setAdapter(adapter);

        binding.deslizarParaActualizar.setOnRefreshListener(this::cargarRestaurantes);

        cargarRestaurantes();
    }

    private void cargarRestaurantes() {
        binding.deslizarParaActualizar.setRefreshing(true);
        repositorio.listarRestaurantes(new CallbackRepositorio<List<Restaurante>>() {
            @Override
            public void alExito(List<Restaurante> resultado) {
                binding.deslizarParaActualizar.setRefreshing(false);
                adapter.actualizarLista(resultado);
            }

            @Override
            public void alError(String mensajeError) {
                binding.deslizarParaActualizar.setRefreshing(false);
                Toast.makeText(RestaurantesActivity.this, mensajeError, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void abrirMenuDeRestaurante(Restaurante restaurante) {
        Intent intent = new Intent(this, MenuActivity.class);
        intent.putExtra(Constantes.EXTRA_ID_RESTAURANTE, restaurante.getId());
        intent.putExtra(Constantes.EXTRA_NOMBRE_RESTAURANTE, restaurante.getNombre());
        startActivity(intent);
    }
}
