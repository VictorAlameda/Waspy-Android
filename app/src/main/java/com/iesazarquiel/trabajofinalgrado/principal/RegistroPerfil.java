package com.iesazarquiel.trabajofinalgrado.principal;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.iesazarquiel.trabajofinalgrado.R;
import com.iesazarquiel.trabajofinalgrado.inicio.ActividadInicio;
import com.iesazarquiel.trabajofinalgrado.toolbar.FuncionToolbar;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class RegistroPerfil extends FuncionToolbar {

    private Spinner spinner;
    private Button btnGuardar;
    private TextInputEditText nombre, apellidos, email, telefono, otraAlergia, etFechaNacimiento;
    private CheckBox checkboxVespula, checkboxPolistes;
    private RadioButton rb_si, rb_no;

    private FirebaseFirestore firestore;
    private FirebaseAuth auth;
    private FirebaseUser user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentLayout(R.layout.activity_registro_perfil);

        firestore = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();

        if (user == null) {
            alInicio();
            return;
        }

        spinner = findViewById(R.id.selector_provincia);
        btnGuardar = findViewById(R.id.btn_guardarperfil);

        nombre = findViewById(R.id.et_nombre);
        apellidos = findViewById(R.id.et_apellidos);
        email = findViewById(R.id.et_email);
        telefono = findViewById(R.id.et_telefono);
        otraAlergia = findViewById(R.id.et_alergias);
        etFechaNacimiento = findViewById(R.id.et_fecha_nacimiento); // Inicializar

        checkboxPolistes = findViewById(R.id.checkbox_polistes);
        checkboxVespula = findViewById(R.id.checkbox_vespula);
        rb_si = findViewById(R.id.si_masto);
        rb_no = findViewById(R.id.no_masto);

        if (user.getEmail() != null && !user.getEmail().isEmpty()) {
            email.setText(user.getEmail());
            email.setEnabled(false);
        }

        cargaSpinner(spinner);

        configuraDatePicker();

        cargarDatosExistentes();

        btnGuardar.setOnClickListener(view -> guardaPerfil());
    }

    private void configuraDatePicker() {
        etFechaNacimiento.setOnClickListener(v -> {
            Calendar calendario = Calendar.getInstance();
            int anio = calendario.get(Calendar.YEAR);
            int mes = calendario.get(Calendar.MONTH);
            int dia = calendario.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePicker = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                Calendar fechaSeleccionada = Calendar.getInstance();
                fechaSeleccionada.set(year, month, dayOfMonth);

                Calendar hoy = Calendar.getInstance();

                if (fechaSeleccionada.after(hoy)) {
                    Toast.makeText(RegistroPerfil.this, "La fecha de nacimiento no puede ser futura", Toast.LENGTH_SHORT).show();
                    etFechaNacimiento.setText("");
                } else {
                    String fechaFormateada = String.format("%02d/%02d/%04d", dayOfMonth, month + 1, year);
                    etFechaNacimiento.setText(fechaFormateada);
                    etFechaNacimiento.setError(null);
                }
            }, anio, mes, dia);

            datePicker.getDatePicker().setMaxDate(System.currentTimeMillis());

            datePicker.show();
        });
    }

    private void cargarDatosExistentes() {
        DocumentReference docRef = firestore.collection("usuarios").document(user.getUid());

        docRef.get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {

                String nombreStr = documentSnapshot.getString("nombre");
                String apellidosStr = documentSnapshot.getString("apellidos");
                String telefonoStr = documentSnapshot.getString("telefono");
                String otraAlergiaStr = documentSnapshot.getString("otraAlergia");
                String fechaNac = documentSnapshot.getString("fechaNacimiento");

                if (nombreStr != null) nombre.setText(nombreStr);
                if (apellidosStr != null) apellidos.setText(apellidosStr);
                if (telefonoStr != null) telefono.setText(telefonoStr);
                if (otraAlergiaStr != null) otraAlergia.setText(otraAlergiaStr);
                if (fechaNac != null) etFechaNacimiento.setText(fechaNac);

                Boolean vespula = documentSnapshot.getBoolean("vespula");
                Boolean polistes = documentSnapshot.getBoolean("polistes");

                if (vespula != null) checkboxVespula.setChecked(vespula);
                if (polistes != null) checkboxPolistes.setChecked(polistes);

                Boolean mastocitosis = documentSnapshot.getBoolean("mastocitosis");
                if (mastocitosis != null) {
                    if (mastocitosis) {
                        rb_si.setChecked(true);
                    } else {
                        rb_no.setChecked(true);
                    }
                }

                String provinciaGuardada = documentSnapshot.getString("provincia");
                if (provinciaGuardada != null) {
                    ArrayAdapter<String> adapter = (ArrayAdapter<String>) spinner.getAdapter();
                    int position = adapter.getPosition(provinciaGuardada);
                    if (position >= 0) {
                        spinner.setSelection(position);
                    }
                }
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(RegistroPerfil.this, "Error al cargar datos previos", Toast.LENGTH_SHORT).show();
        });
    }

    private void guardaPerfil() {
        String nombrep = nombre.getText() != null ? nombre.getText().toString().trim() : "";
        String apellidosp = apellidos.getText() != null ? apellidos.getText().toString().trim() : "";
        String emailp = user.getEmail();
        String telefonop = telefono.getText() != null ? telefono.getText().toString().trim() : "";
        String fechaNac = etFechaNacimiento.getText() != null ? etFechaNacimiento.getText().toString().trim() : "";
        String provincia = spinner.getSelectedItem().toString();
        boolean polistes = checkboxPolistes.isChecked();
        boolean vespula = checkboxVespula.isChecked();
        String otraalergiap = otraAlergia.getText() != null ? otraAlergia.getText().toString().trim() : "";
        boolean mastocitosis = rb_si.isChecked();

        if (TextUtils.isEmpty(nombrep)) {
            nombre.setError("Debes introducir un nombre");
            nombre.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(apellidosp)) {
            apellidos.setError("Debes introducir un apellido");
            apellidos.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(telefonop)) {
            telefono.setError("Debes introducir un teléfono");
            telefono.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(fechaNac)) {
            etFechaNacimiento.setError("Campo obligatorio");
            Toast.makeText(this, "Selecciona tu fecha de nacimiento", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!rb_si.isChecked() && !rb_no.isChecked()) {
            rb_no.setError("Debes seleccionar una opción");
            Toast.makeText(this, "¿Padece de mastocitosis? Selecciona Sí o No.", Toast.LENGTH_SHORT).show();
            return;
        } else {
            rb_no.setError(null);
        }

        DocumentReference documentReference = firestore.collection("usuarios").document(user.getUid());

        Map<String, Object> datosPerfil = new HashMap<>();
        datosPerfil.put("nombre", nombrep);
        datosPerfil.put("apellidos", apellidosp);
        datosPerfil.put("email", emailp);
        datosPerfil.put("telefono", telefonop);
        datosPerfil.put("fechaNacimiento", fechaNac);
        datosPerfil.put("provincia", provincia);
        datosPerfil.put("polistes", polistes);
        datosPerfil.put("vespula", vespula);
        datosPerfil.put("otraAlergia", otraalergiap);
        datosPerfil.put("mastocitosis", mastocitosis);
        datosPerfil.put("perfilCompleto", true);

        documentReference.update(datosPerfil).addOnSuccessListener(unused -> {
            Toast.makeText(this, "Perfil actualizado correctamente", Toast.LENGTH_SHORT).show();
            aLaPaginaPrincipal();
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Error al actualizar el perfil", Toast.LENGTH_SHORT).show();
        });
    }

    private void cargaSpinner(Spinner spinner) {
        String[] provincias = {"Álava", "Albacete", "Alicante", "Almería", "Asturias", "Ávila", "Badajoz", "Barcelona",
                "Burgos", "Cáceres", "Cádiz", "Cantabria", "Castellón", "Ciudad Real", "Córdoba", "Cuenca", "Gerona",
                "Granada", "Guadalajara", "Guipúzcoa", "Huelva", "Huesca", "Islas Baleares", "Jaén", "La Coruña",
                "La Rioja", "Las Palmas", "León", "Lérida", "Lugo", "Madrid", "Málaga", "Murcia", "Navarra", "Orense",
                "Palencia", "Pontevedra", "Salamanca", "Santa Cruz de Tenerife", "Segovia", "Sevilla", "Soria", "Tarragona",
                "Teruel", "Toledo", "Valencia", "Valladolid", "Vizcaya", "Zamora", "Zaragoza"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_item, provincias);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private void aLaPaginaPrincipal() {
        Intent intent = new Intent(RegistroPerfil.this, ActividadPrincipal.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void alInicio() {
        Intent intent = new Intent(RegistroPerfil.this, ActividadInicio.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}