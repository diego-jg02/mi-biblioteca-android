package com.example.bibliotecproyecto;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.bibliotecproyecto.ui.BibliotecaFragment;
import com.example.bibliotecproyecto.ui.BuscarFragment;
import com.example.bibliotecproyecto.ui.InicioFragment;
import com.example.bibliotecproyecto.ui.PerfilFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SesionManager sesion = new SesionManager(this);
        if (!sesion.haySesion()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        // MainActivity contiene exclusivamente la experiencia del lector.
        // Si Android intenta restaurarla con una sesión admin, redirigimos al panel.
        if (sesion.esAdmin()) {
            startActivity(new Intent(this, AdminActivity.class));
            finish();
            return;
        }
        setContentView(R.layout.activity_main);
        SystemBarsHelper.aplicar(this, findViewById(R.id.main));

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        // Al arrancar mostramos la pantalla de Inicio
        if (savedInstanceState == null) {
            cargarFragment(new InicioFragment());
        }

        // Según el botón que se toque, mostramos el fragment correspondiente
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment;
            int id = item.getItemId();

            if (id == R.id.nav_inicio) {
                fragment = new InicioFragment();
            } else if (id == R.id.nav_buscar) {
                fragment = new BuscarFragment();
            } else if (id == R.id.nav_biblioteca) {
                fragment = new BibliotecaFragment();
            } else if (id == R.id.nav_perfil) {
                fragment = new PerfilFragment();
            } else {
                return false;
            }

            cargarFragment(fragment);
            return true;
        });
    }

    // Mete el fragment recibido dentro del contenedor
    private void cargarFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.contenedorFragment, fragment)
                .commit();
    }
}
