package com.iesazarquiel.trabajofinalgrado.toolbar;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.iesazarquiel.trabajofinalgrado.R;
import com.iesazarquiel.trabajofinalgrado.acercade.ActividadAcercaDe;
import com.iesazarquiel.trabajofinalgrado.citas.Citas;
import com.iesazarquiel.trabajofinalgrado.inicio.ActividadInicio;
import com.iesazarquiel.trabajofinalgrado.medicamentos.Medicamentos;
import com.iesazarquiel.trabajofinalgrado.principal.Contacto;
import com.iesazarquiel.trabajofinalgrado.principal.VerPerfil;
import com.iesazarquiel.trabajofinalgrado.sos.SOS;
import com.iesazarquiel.trabajofinalgrado.tratamientos.Tratamientos;

public abstract class FuncionToolbar extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    protected DrawerLayout drawerLayout;
    protected Toolbar toolbar;
    protected NavigationView navigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.drawer_base);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.navigation_view);

        ActionBarDrawerToggle drawerToggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                toolbar,
                R.string.drawer_open,
                R.string.drawer_close
        );

        drawerToggle.getDrawerArrowDrawable().setColor(android.graphics.Color.BLACK);

        drawerLayout.addDrawerListener(drawerToggle);
        drawerToggle.syncState();
        navigationView.setNavigationItemSelectedListener(this);
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_toolbar, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.tool_perfil) {
            Intent intent = new Intent(this, VerPerfil.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.tool_contact) {
            Intent intent = new Intent(this, Contacto.class);
            startActivity(intent);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.nav_rescate) {
            if (!(this instanceof SOS)) {
                Intent intent = new Intent(this, SOS.class);
                startActivity(intent);
            }

        } else if (itemId == R.id.nav_citas) {
            if (!(this instanceof Citas)) {
                Intent intent = new Intent(this, Citas.class);
                startActivity(intent);
            }

        } else if (itemId == R.id.nav_medicamentos) {
            if (!(this instanceof Medicamentos)) {
                Intent intent = new Intent(this, Medicamentos.class);
                startActivity(intent);
            }

        } else if (itemId == R.id.nav_tratamientos) {
            if (!(this instanceof Tratamientos)) {
                Intent intent = new Intent(this, Tratamientos.class);
                startActivity(intent);
            }

        } else if (itemId == R.id.nav_acerca_de) {
            if (!(this instanceof ActividadAcercaDe)) {
                Intent intent = new Intent(this, ActividadAcercaDe.class);
                startActivity(intent);
            }

        } else if (itemId == R.id.nav_salir) {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(this, ActividadInicio.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    protected void setContentLayout(int layoutResID) {
        FrameLayout contentFrame = findViewById(R.id.content_frame);
        getLayoutInflater().inflate(layoutResID, contentFrame, true);
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}