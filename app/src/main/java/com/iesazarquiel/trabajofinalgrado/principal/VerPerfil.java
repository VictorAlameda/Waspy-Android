package com.iesazarquiel.trabajofinalgrado.principal;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.iesazarquiel.trabajofinalgrado.R;
import com.iesazarquiel.trabajofinalgrado.inicio.ActividadInicio;
import com.iesazarquiel.trabajofinalgrado.toolbar.FuncionToolbar;

public class VerPerfil extends FuncionToolbar {

    private FirebaseAuth auth;
    private FirebaseFirestore firestore;
    private FirebaseUser user;

    private TextView tvNombre, tvEmail, tvTelefono, tvFechaNacimiento, tvProvincia, tvAlergias, tvMastocitosis, tvOtrasAlergias;
    private Button btnEditarPerfil;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentLayout(R.layout.activity_ver_perfil);

        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
        user = auth.getCurrentUser();

        if (user == null) {
            Intent intent = new Intent(this, ActividadInicio.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        tvNombre = findViewById(R.id.tvNombreCompleto);
        tvEmail = findViewById(R.id.tvEmail);
        tvTelefono = findViewById(R.id.tvTelefono);
        tvFechaNacimiento = findViewById(R.id.tvFechaNacimiento); // Iniciar nuevo campo
        tvProvincia = findViewById(R.id.tvProvincia);
        tvAlergias = findViewById(R.id.tvAlergias);
        tvMastocitosis = findViewById(R.id.tvMastocitosis);
        tvOtrasAlergias = findViewById(R.id.tvOtrasAlergias);
        btnEditarPerfil = findViewById(R.id.btnEditarPerfil);

        cargarDatosUsuario();


        btnEditarPerfil.setOnClickListener(view -> {
            Intent intent = new Intent(VerPerfil.this, RegistroPerfil.class);
            startActivity(intent);
        });

    }

    private void cargarDatosUsuario() {

        DocumentReference reference = firestore.collection("usuarios").document(user.getUid());
        reference.get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {

                String nombre = documentSnapshot.getString("nombre");
                String apellidos = documentSnapshot.getString("apellidos");
                tvNombre.setText(nombre + " " + apellidos);

                tvEmail.setText(documentSnapshot.getString("email"));
                tvTelefono.setText(documentSnapshot.getString("telefono"));

                // Cargar fecha de nacimiento
                String fechaNac = documentSnapshot.getString("fechaNacimiento");
                if (fechaNac != null) {
                    tvFechaNacimiento.setText(fechaNac);
                } else {
                    tvFechaNacimiento.setText("No especificada");
                }

                tvProvincia.setText(documentSnapshot.getString("provincia"));

                boolean vespula = Boolean.TRUE.equals(documentSnapshot.getBoolean("vespula"));
                boolean polistes = Boolean.TRUE.equals(documentSnapshot.getBoolean("polistes"));
                String alergiasStr = "";
                if (vespula) alergiasStr += "Vespula ";
                if (polistes) alergiasStr += "Polistes";
                tvAlergias.setText(alergiasStr.trim());

                boolean masto = Boolean.TRUE.equals(documentSnapshot.getBoolean("mastocitosis"));
                tvMastocitosis.setText(masto ? "Sí" : "No");

                String otras = documentSnapshot.getString("otraAlergia");
                if (otras != null && !otras.isEmpty()) {
                    tvOtrasAlergias.setText(otras);
                } else {
                    tvOtrasAlergias.setText("Ninguna");
                }

            } else {
                Toast.makeText(this, "No se encontraron datos de perfil.", Toast.LENGTH_SHORT).show();
            }


        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Error al cargar los datos del perfil.", Toast.LENGTH_SHORT).show();
        });
    }
}