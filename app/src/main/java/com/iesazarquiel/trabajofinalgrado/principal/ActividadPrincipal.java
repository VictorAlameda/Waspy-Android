package com.iesazarquiel.trabajofinalgrado.principal;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import com.google.firebase.auth.FirebaseAuth;
import com.iesazarquiel.trabajofinalgrado.R;
import com.iesazarquiel.trabajofinalgrado.acercade.ActividadAcercaDe;
import com.iesazarquiel.trabajofinalgrado.citas.Citas;
import com.iesazarquiel.trabajofinalgrado.inicio.ActividadInicio;
import com.iesazarquiel.trabajofinalgrado.medicamentos.Medicamentos;
import com.iesazarquiel.trabajofinalgrado.sos.SOS;
import com.iesazarquiel.trabajofinalgrado.toolbar.FuncionToolbar;
import com.iesazarquiel.trabajofinalgrado.tratamientos.Tratamientos;

public class ActividadPrincipal extends FuncionToolbar {

    private FirebaseAuth firebaseAuth;
    private View btnSalir, btnAcercaDe, btnsos, btncitas, btnmedicamentos, btntratamientos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentLayout(R.layout.activity_principal);

        firebaseAuth = FirebaseAuth.getInstance();

        funcionBotones();

    }

    public void funcionBotones() {

        btnmedicamentos = findViewById(R.id.btn_medicamentos);
        btnmedicamentos.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(ActividadPrincipal.this, Medicamentos.class);
                startActivity(intent);
            }
        });

        btntratamientos = findViewById(R.id.btn_tratamientos);
        btntratamientos.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(ActividadPrincipal.this, Tratamientos.class);
                startActivity(intent);

            }
        });


        btncitas = findViewById(R.id.btn_citas);
        btncitas.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(ActividadPrincipal.this, Citas.class);
                startActivity(intent);
            }
        });

        btnsos = findViewById(R.id.btn_sos);
        btnsos.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(ActividadPrincipal.this, SOS.class);
                startActivity(intent);

            }
        });

        btnSalir = findViewById(R.id.btn_cerrarsesion);
        btnSalir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                firebaseAuth.signOut();
                Intent intent = new Intent(ActividadPrincipal.this, ActividadInicio.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });


        btnAcercaDe = findViewById(R.id.btn_acercade);
        btnAcercaDe.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(ActividadPrincipal.this, ActividadAcercaDe.class);
                startActivity(intent);
            }
        });
    }


}