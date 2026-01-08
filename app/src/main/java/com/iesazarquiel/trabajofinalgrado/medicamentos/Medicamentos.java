package com.iesazarquiel.trabajofinalgrado.medicamentos;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.iesazarquiel.trabajofinalgrado.R;
import com.iesazarquiel.trabajofinalgrado.toolbar.FuncionToolbar;

import java.util.ArrayList;

public class Medicamentos extends FuncionToolbar {

    private RecyclerView recyclerView;
    private FloatingActionButton actionButton;

    private FirebaseAuth auth;
    private FirebaseFirestore firestore;
    private FirebaseUser user;

    private MedicamentoAdapter adapter;

    private ArrayList<Medicamento> usuarioMedicamentos;
    private ArrayList<Medicamento> genericosMedicamentos;
    private ArrayList<Medicamento> combinadaMedicamentos;

    private ListenerRegistration genericosListener;
    private ListenerRegistration usuarioListener;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentLayout(R.layout.activity_medicamentos);

        recyclerView = findViewById(R.id.rv_medicamentos);
        actionButton = findViewById(R.id.anadir_medicamento);

        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
        user = auth.getCurrentUser();

        if (user == null) {
            Toast.makeText(this, "Usuario no autenticado.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        configuraRV();

        actionButton.setOnClickListener(view -> {
            Intent intent = new Intent(Medicamentos.this, AnadirMedicamento.class);
            startActivity(intent);

        });

    }

    private void configuraRV() {
        usuarioMedicamentos = new ArrayList<>();
        genericosMedicamentos = new ArrayList<>();
        combinadaMedicamentos = new ArrayList<>();

        adapter = new MedicamentoAdapter(combinadaMedicamentos);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

    }

    @Override
    protected void onStart() {
        super.onStart();
        if (user != null) {
            escuchaMedGenericos();
            escuchaMedUsuario();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (genericosListener != null) {
            genericosListener.remove();
        }
        if (usuarioListener != null) {
            usuarioListener.remove();
        }
    }

    private void escuchaMedUsuario() {
        String userId = user.getUid();
        usuarioListener = firestore.collection("usuarios").document(userId).collection("medicamentos")
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null) {
                        return;
                    }
                    if (snapshot != null) {

                        usuarioMedicamentos.clear();

                        try {
                            usuarioMedicamentos.addAll(snapshot.toObjects(Medicamento.class));
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                        combinarMedicamentos();
                    }
                });

    }

    private void escuchaMedGenericos() {
        genericosListener = firestore.collection("medicamentos_genericos")
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null) {
                        return;
                    }
                    if (snapshot != null) {
                        genericosMedicamentos.clear();
                        try {
                            genericosMedicamentos.addAll(snapshot.toObjects(Medicamento.class));
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                        combinarMedicamentos();
                    }
                });
    }

    private void combinarMedicamentos() {
        combinadaMedicamentos.clear();
        combinadaMedicamentos.addAll(usuarioMedicamentos);
        combinadaMedicamentos.addAll(genericosMedicamentos);

        adapter.setMedicamentos(combinadaMedicamentos);

    }

}