package com.saborgourmet.movil.ui.login;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.saborgourmet.movil.databinding.ActivityLoginBinding;
import com.saborgourmet.movil.modelo.Usuario;
import com.saborgourmet.movil.repositorio.CallbackRepositorio;
import com.saborgourmet.movil.repositorio.SesionRepositorio;
import com.saborgourmet.movil.ui.restaurantes.RestaurantesActivity;
import com.saborgourmet.movil.util.SesionManager;

/**
 * Pantalla de inicio de sesion. Es el primer punto del mapa de
 * navegacion de la app: valida credenciales contra el backend real y,
 * si son correctas, guarda la sesion y navega al listado de
 * restaurantes.
 */
public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private final SesionRepositorio sesionRepositorio = new SesionRepositorio();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Si ya existe una sesion guardada, se salta directo al listado.
        if (SesionManager.obtenerInstancia(this).haySesionActiva()) {
            irARestaurantes();
            return;
        }

        binding.botonIngresar.setOnClickListener(v -> validarEIniciarSesion());
    }

    private void validarEIniciarSesion() {
        String correo = binding.campoCorreo.getText().toString().trim();
        String contrasena = binding.campoContrasena.getText().toString().trim();

        if (correo.isEmpty() || contrasena.isEmpty()) {
            Toast.makeText(this, "Ingresa correo y contrasena", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.progreso.setVisibility(android.view.View.VISIBLE);
        binding.botonIngresar.setEnabled(false);

        sesionRepositorio.iniciarSesion(correo, contrasena, new CallbackRepositorio<Usuario>() {
            @Override
            public void alExito(Usuario usuario) {
                binding.progreso.setVisibility(android.view.View.GONE);
                SesionManager.obtenerInstancia(LoginActivity.this)
                        .guardarSesion(usuario.getId(), usuario.getNombre(), usuario.getToken());
                irARestaurantes();
            }

            @Override
            public void alError(String mensajeError) {
                binding.progreso.setVisibility(android.view.View.GONE);
                binding.botonIngresar.setEnabled(true);
                Toast.makeText(LoginActivity.this, mensajeError, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void irARestaurantes() {
        startActivity(new Intent(this, RestaurantesActivity.class));
        finish();
    }
}
