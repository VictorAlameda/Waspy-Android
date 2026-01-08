package com.iesazarquiel.trabajofinalgrado.citas;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.iesazarquiel.trabajofinalgrado.R;
import com.iesazarquiel.trabajofinalgrado.toolbar.FuncionToolbar;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AnadirCita extends FuncionToolbar {


    private TextInputEditText etTitulo, etDescripcion;
    private MaterialButton btnFecha, btnHora;
    private Button btnGuardar;

    private FirebaseFirestore firestore;
    private FirebaseUser user;

    private Calendar citaCalendar;
    private SimpleDateFormat formatFecha = new SimpleDateFormat("EEE, d 'de' MMMM", Locale.getDefault());
    private SimpleDateFormat formatHora = new SimpleDateFormat("HH:mm a", Locale.getDefault());
    private boolean isDateSet = false;
    private boolean isTimeSet = false;

    private ActivityResultLauncher<String> requestPermissionLauncher;

    private ActivityResultLauncher<Intent> alarmPermissionLauncher;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentLayout(R.layout.activity_anadir_cita);

        etTitulo = findViewById(R.id.edittext_titulo_cita);
        etDescripcion = findViewById(R.id.edittext_desc_cita);
        btnFecha = findViewById(R.id.button_seleccionar_fecha);
        btnHora = findViewById(R.id.button_seleccionar_hora);
        btnGuardar = findViewById(R.id.button_guardar_cita);

        firestore = FirebaseFirestore.getInstance();
        user = FirebaseAuth.getInstance().getCurrentUser();
        citaCalendar = Calendar.getInstance();

        if (user == null) {
            Toast.makeText(this, "Usuario no autenticado", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        requestPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
            if (!isGranted) {
                Toast.makeText(this, "No se podrán mostrar notificaciones", Toast.LENGTH_SHORT).show();
            }
        });

        alarmPermissionLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (getSystemService(AlarmManager.class).canScheduleExactAlarms()) {
                    Toast.makeText(this, "Permiso de alarmas concedido", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "No se podrán programar recordatorios exactos", Toast.LENGTH_SHORT).show();
                }
            }
        });

        pedirPermisoNotificaciones();
        pedirPermisoAlarmaExacta();

        btnFecha.setOnClickListener(v -> mostrarDatePicker());
        btnHora.setOnClickListener(v -> mostrarTimePicker());
        btnGuardar.setOnClickListener(v -> guardarCita());

    }

    private void pedirPermisoAlarmaExacta() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            if (!alarmManager.canScheduleExactAlarms()) {
                new AlertDialog.Builder(this)
                        .setTitle("Permiso de Alarma Requerido")
                        .setMessage("Para asegurar que los recordatorios de citas lleguen a tiempo, la app necesita permiso para programar alarmas exactas.")
                        .setPositiveButton("Dar Permiso", (dialog, which) -> {
                            Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                            alarmPermissionLauncher.launch(intent);
                        })
                        .setNegativeButton("Ahora no", (dialog, which) -> {
                            Toast.makeText(this, "Las notificaciones de citas podrían retrasarse.", Toast.LENGTH_LONG).show();
                        })
                        .show();
            }
        }
    }

    private void pedirPermisoNotificaciones() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }

    private void guardarCita() {
        String titulo = etTitulo.getText().toString().trim();
        String descripcion = etDescripcion.getText().toString().trim();

        if (TextUtils.isEmpty(titulo)) {
            etTitulo.setError("El título es obligatorio");
            return;
        }
        if (!isDateSet || !isTimeSet) {
            Toast.makeText(this, "Por favor, selecciona fecha y hora", Toast.LENGTH_SHORT).show();
            return;
        }

        long fechaTimestamp = citaCalendar.getTimeInMillis();
        if (fechaTimestamp <= System.currentTimeMillis()) {
            Toast.makeText(this, "La cita debe ser en el futuro", Toast.LENGTH_SHORT).show();
            return;
        }

        btnGuardar.setEnabled(false);

        int notificationId = (int) (fechaTimestamp % Integer.MAX_VALUE);

        Cita nuevaCita = new Cita(
                titulo,
                descripcion,
                fechaTimestamp,
                notificationId,
                user.getUid()
        );

        firestore.collection("usuarios").document(user.getUid())
                .collection("citas")
                .add(nuevaCita)
                .addOnSuccessListener(documentReference -> {
                    programarNotificacion(nuevaCita, documentReference.getId());
                    Toast.makeText(this, "Cita guardada", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show();
                    btnGuardar.setEnabled(true);
                });
    }

    private void programarNotificacion(Cita cita, String docId) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, Notificacion.class);
        intent.putExtra("TITULO_CITA", cita.getTitulo());
        intent.putExtra("DESCRIPCION_CITA", cita.getDescripcion());
        intent.putExtra("NOTIFICATION_ID", cita.getNotificationId());
        intent.putExtra("DOC_ID", docId);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                cita.getNotificationId(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        long horaDeLaCita = cita.getFechaTimestamp();
        long unaHoraEnMilis = 60 * 60 * 1000;
        long horaDeLaAlarma = horaDeLaCita - unaHoraEnMilis;

        if (horaDeLaAlarma <= System.currentTimeMillis()) {
            horaDeLaAlarma = System.currentTimeMillis() + 60000;
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                alarmManager.set(AlarmManager.RTC_WAKEUP, horaDeLaAlarma, pendingIntent);
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, horaDeLaAlarma, pendingIntent);
            }

        } catch (SecurityException e) {
            Toast.makeText(this, "Error al programar notificación", Toast.LENGTH_SHORT).show();
        }
    }

    private void mostrarTimePicker() {
        Calendar hoy = Calendar.getInstance();
        TimePickerDialog dialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    citaCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    citaCalendar.set(Calendar.MINUTE, minute);
                    citaCalendar.set(Calendar.SECOND, 0);
                    btnHora.setText(formatHora.format(citaCalendar.getTime()));
                    isTimeSet = true;
                },
                hoy.get(Calendar.HOUR_OF_DAY),
                hoy.get(Calendar.MINUTE),
                false
        );
        dialog.show();

    }

    private void mostrarDatePicker() {
        Calendar hoy = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    citaCalendar.set(Calendar.YEAR, year);
                    citaCalendar.set(Calendar.MONTH, month);
                    citaCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    btnFecha.setText(formatFecha.format(citaCalendar.getTime()));
                    isDateSet = true;
                },
                hoy.get(Calendar.YEAR),
                hoy.get(Calendar.MONTH),
                hoy.get(Calendar.DAY_OF_MONTH)
        );
        dialog.getDatePicker().setMinDate(System.currentTimeMillis());
        dialog.show();

    }
}