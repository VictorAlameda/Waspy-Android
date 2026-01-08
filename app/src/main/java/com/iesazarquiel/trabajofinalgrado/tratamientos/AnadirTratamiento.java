package com.iesazarquiel.trabajofinalgrado.tratamientos;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.iesazarquiel.trabajofinalgrado.R;
import com.iesazarquiel.trabajofinalgrado.medicamentos.Medicamento;
import com.iesazarquiel.trabajofinalgrado.toolbar.FuncionToolbar;

import java.util.ArrayList;
import java.util.List;

public class AnadirTratamiento extends FuncionToolbar {

    private TextInputEditText etNombre, etDescripcion;
    private RecyclerView recyclerView;
    private Button btnGuardar;

    private FirebaseFirestore firestore;
    private FirebaseUser user;

    private SelectorMedicamentoTratamientoAdapter adapter;
    private List<Medicamento> todosLosMedicamentos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentLayout(R.layout.activity_anadir_tratamiento);

        etNombre = findViewById(R.id.edittext_nombre_trat);
        etDescripcion = findViewById(R.id.edittext_desc_trat);
        recyclerView = findViewById(R.id.rv_medicamentos_selector);
        btnGuardar = findViewById(R.id.button_guardar_tratamiento);

        firestore = FirebaseFirestore.getInstance();
        user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Usuario no encontrado.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        configuraRecicler();

        cargarMedicamentos();

        btnGuardar.setOnClickListener(v -> guardarTratamiento());

    }

    private void cargarMedicamentos() {
        recyclerView.setVisibility(View.GONE);

        String userId = user.getUid();
        Task<QuerySnapshot> taskGenericos = firestore.collection("medicamentos_genericos").get();
        Task<QuerySnapshot> taskUsuario = firestore.collection("usuarios").document(userId)
                .collection("medicamentos").get();
        Tasks.whenAllSuccess(taskGenericos, taskUsuario).addOnSuccessListener(list -> {
            todosLosMedicamentos.clear();
            try {
                QuerySnapshot snapshotGenericos = (QuerySnapshot) list.get(0);
                todosLosMedicamentos.addAll(snapshotGenericos.toObjects(Medicamento.class));
            } catch (Exception ex) {
                Log.e("AnadirTratamiento", "Error al procesar los medicamentos genéricos.", ex);
            }

            try {
                QuerySnapshot snapshotUsuario = (QuerySnapshot) list.get(1);
                todosLosMedicamentos.addAll(snapshotUsuario.toObjects(Medicamento.class));
            } catch (Exception ex) {
                Log.e("AnadirTratamiento", "Error al procesar los medicamentos añadidos por el usuario.", ex);
            }

            adapter.setMedicamentos(todosLosMedicamentos);

            recyclerView.setVisibility(View.VISIBLE);

        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Error al cargar medicamentos", Toast.LENGTH_SHORT).show();
        });
    }

    private void configuraRecicler() {
        todosLosMedicamentos = new ArrayList<>();
        adapter = new SelectorMedicamentoTratamientoAdapter(todosLosMedicamentos);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void guardarTratamiento() {
        String nombre = etNombre.getText().toString().trim();
        String descripcion = etDescripcion.getText().toString().trim();
        List<String> idsSeleccionados = adapter.getMedicamentosSeleccionadosIds();

        if (TextUtils.isEmpty(nombre)) {
            etNombre.setError("El nombre es obligatorio");
            return;
        }

        if (idsSeleccionados.isEmpty()) {
            Toast.makeText(this, "Debes seleccionar al menos un medicamento", Toast.LENGTH_SHORT).show();
            return;
        }

        btnGuardar.setEnabled(false);

        Tratamiento nuevoTratamiento = new Tratamiento(
                nombre,
                descripcion,
                idsSeleccionados,
                user.getUid()
        );

        firestore.collection("usuarios").document(user.getUid())
                .collection("tratamientos")
                .add(nuevoTratamiento)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Tratamiento guardado", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    btnGuardar.setEnabled(true);
                });
    }
}