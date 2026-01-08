package com.iesazarquiel.trabajofinalgrado.tratamientos;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.iesazarquiel.trabajofinalgrado.R;
import com.iesazarquiel.trabajofinalgrado.toolbar.FuncionToolbar;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Tratamientos extends FuncionToolbar implements TratamientoAdapter.OnDeleteClickListener {

    private RecyclerView recyclerView;
    private FloatingActionButton fab;

    private FirebaseFirestore firestore;
    private FirebaseUser user;

    private TratamientoAdapter adapter;
    private List<Tratamiento> tratamientosList;
    private ListenerRegistration tratamientosListener;

    private Map<String, String> mapaNombresUsuario;
    private Map<String, String> mapaNombresGenericos;
    private ListenerRegistration medicamentosUsuarioListener;
    private ListenerRegistration medicamentosGenericosListener;

    private Map<String, String> mapaNombresCombinado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentLayout(R.layout.activity_tratamientos);

        recyclerView = findViewById(R.id.rv_tratamientos);
        fab = findViewById(R.id.fab_anadir_tratamiento);

        firestore = FirebaseFirestore.getInstance();
        user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            Toast.makeText(this, "Error: Usuario no autenticado", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        configuraRV();

        fab.setOnClickListener(view -> {
            Intent intent = new Intent(Tratamientos.this, AnadirTratamiento.class);
            startActivity(intent);
        });


    }

    private void configuraRV() {
        tratamientosList = new ArrayList<>();
        mapaNombresUsuario = new HashMap<>();
        mapaNombresGenericos = new HashMap<>();
        mapaNombresCombinado = new HashMap<>();
        adapter = new TratamientoAdapter(tratamientosList, this, mapaNombresCombinado);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (user != null) {
            escuchaTratamientos();
            escuchaMedicamentosUsuario();
            escuchaMedicamentosGenericos();
        }
    }

    private void escuchaMedicamentosGenericos() {
        medicamentosGenericosListener = firestore.collection("medicamentos_genericos")
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null) {
                        return;
                    }
                    if (snapshot != null) {
                        mapaNombresGenericos.clear();
                        for (DocumentSnapshot doc : snapshot.getDocuments()) {
                            String nombre = doc.getString("nombreComercial");
                            if (nombre != null) {
                                mapaNombresGenericos.put(doc.getId(), nombre);
                            }
                        }
                        combinarMapasYActualizarAdapter();
                    }
                });
    }

    private void escuchaMedicamentosUsuario() {
        String userId = user.getUid();

        medicamentosUsuarioListener = firestore.collection("usuarios").document(userId).collection("medicamentos")
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null) {
                        return;
                    }

                    if (snapshot != null) {
                        mapaNombresUsuario.clear();
                        for (DocumentSnapshot doc : snapshot.getDocuments()) {
                            String nombre = doc.getString("nombreComercial");
                            if (nombre != null) {
                                mapaNombresUsuario.put(doc.getId(), nombre);
                            }
                        }
                        combinarMapasYActualizarAdapter();
                    }
                });

    }

    private synchronized void combinarMapasYActualizarAdapter() {

        mapaNombresCombinado.clear();
        mapaNombresCombinado.putAll(mapaNombresGenericos);
        mapaNombresCombinado.putAll(mapaNombresUsuario);

        if (adapter != null) {
            adapter.setMapaMedicamentos(mapaNombresCombinado);
        }

    }


    @Override
    protected void onStop() {
        super.onStop();
        if (tratamientosListener != null) {
            tratamientosListener.remove();
        }
        if (medicamentosUsuarioListener != null) {
            medicamentosUsuarioListener.remove();
        }
        if (medicamentosGenericosListener != null) {
            medicamentosGenericosListener.remove();
        }
    }

    private void escuchaTratamientos() {
        String userId = user.getUid();
        tratamientosListener = firestore.collection("usuarios").document(userId).collection("tratamientos")
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null) {
                        return;
                    }
                    if (snapshot != null) {
                        try {
                            List<Tratamiento> nuevaLista = snapshot.toObjects(Tratamiento.class);
                            adapter.setTratamientos(nuevaLista);
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                    }
                });

    }

    @Override
    public void onDeleteClick(Tratamiento tratamiento) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Tratamiento")
                .setMessage("¿Estás seguro de que quieres eliminar '" + tratamiento.getNombre() + "'? Esta acción no se puede deshacer.")
                .setPositiveButton("Sí, Eliminar", (dialog, which) -> {
                    borrarTratamientoDeFirestore(tratamiento);
                })
                .setNegativeButton("Cancelar", (dialog, which) -> {
                    dialog.dismiss();
                })
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();

    }

    private void borrarTratamientoDeFirestore(Tratamiento tratamiento) {

        String docId = tratamiento.getDocumentId();
        if (docId == null) {
            Toast.makeText(this, "Error: No se pudo encontrar el ID del tratamiento", Toast.LENGTH_SHORT).show();
            return;
        }

        firestore.collection("usuarios").document(user.getUid())
                .collection("tratamientos").document(docId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Tratamiento eliminado", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(Tratamientos.this, "Error al eliminar", Toast.LENGTH_SHORT).show();
                });
    }
}