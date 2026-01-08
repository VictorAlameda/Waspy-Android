package com.iesazarquiel.trabajofinalgrado.citas;

import static java.util.Calendar.getInstance;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.iesazarquiel.trabajofinalgrado.R;
import com.iesazarquiel.trabajofinalgrado.toolbar.FuncionToolbar;
import com.jakewharton.threetenabp.AndroidThreeTen;
import com.prolificinteractive.materialcalendarview.CalendarDay;
import com.prolificinteractive.materialcalendarview.DayViewDecorator;
import com.prolificinteractive.materialcalendarview.DayViewFacade;
import com.prolificinteractive.materialcalendarview.MaterialCalendarView;
import com.prolificinteractive.materialcalendarview.spans.DotSpan;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

public class Citas extends FuncionToolbar implements CitaAdapter.OnDeleteCitaClickListener {

    private MaterialCalendarView calendarView;
    private RecyclerView recyclerView;
    private FloatingActionButton fab;
    private TextView textViewCitasDelDia;

    private FirebaseFirestore firestore;
    private FirebaseUser user;

    private CitaAdapter adapter;
    private List<Cita> todasLasCitas;
    private List<Cita> citasDelDiaSeleccionado;
    private ListenerRegistration citasListener;
    private SimpleDateFormat formatFecha = new SimpleDateFormat("d 'de' MMMM", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AndroidThreeTen.init(this);

        setContentLayout(R.layout.activity_citas);

        calendarView = findViewById(R.id.calendar_view_citas);
        recyclerView = findViewById(R.id.rv_citas_del_dia);
        fab = findViewById(R.id.fab_anadir_cita);
        textViewCitasDelDia = findViewById(R.id.textview_citas_del_dia);

        firestore = FirebaseFirestore.getInstance();
        user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            Toast.makeText(this, "Usuario no autenticado.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        configuraRecycler();

        configuraCalendario();

        fab.setOnClickListener(view -> {
            Intent intent = new Intent(Citas.this, AnadirCita.class);
            startActivity(intent);
        });


    }

    private void configuraCalendario() {
        Calendar calNow = Calendar.getInstance();
        CalendarDay today = CalendarDay.from(
                calNow.get(Calendar.YEAR),
                calNow.get(Calendar.MONTH) + 1,
                calNow.get(Calendar.DAY_OF_MONTH)
        );
        calendarView.setSelectedDate(today);
        textViewCitasDelDia.setText("Citas para hoy");


        calendarView.setOnDateChangedListener((widget, date, selected) -> {
            if (selected) {
                Calendar cal = Calendar.getInstance();
                cal.set(date.getYear(), date.getMonth() - 1, date.getDay());
                textViewCitasDelDia.setText("Citas para: " + formatFecha.format(cal.getTime()));
                filtrarCitasPorDia(date);
            }
        });
    }

    private void configuraRecycler() {
        todasLasCitas = new ArrayList<>();
        citasDelDiaSeleccionado = new ArrayList<>();
        adapter = new CitaAdapter(citasDelDiaSeleccionado, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }


    @Override
    protected void onStop() {
        super.onStop();
        if (citasListener != null) {
            citasListener.remove();
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (user != null) {
            escuchaTodasLasCitas();
        }
    }

    @Override
    public void onDeleteCitaClick(Cita cita) {
        new AlertDialog.Builder(this)
                .setTitle("Cancelar Cita")
                .setMessage("¿Estás seguro de que quieres cancelar '" + cita.getTitulo() + "'?")
                .setPositiveButton("Sí, Cancelar", (dialog, which) -> {
                    borrarCita(cita);
                })
                .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();

    }

    private void escuchaTodasLasCitas() {
        String userId = user.getUid();
        citasListener = firestore.collection("usuarios").document(userId).collection("citas")
                .orderBy("fechaTimestamp")
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null) {
                        return;
                    }
                    if (snapshot != null) {
                        try {
                            todasLasCitas = snapshot.toObjects(Cita.class);

                            actualizarEventosEnCalendario();

                            CalendarDay diaSeleccionado = calendarView.getSelectedDate();
                            if (diaSeleccionado == null) {
                                diaSeleccionado = CalendarDay.today();
                            }
                            filtrarCitasPorDia(diaSeleccionado);

                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                    }
                });
    }

    private void filtrarCitasPorDia(CalendarDay diaSeleccionado) {
        citasDelDiaSeleccionado.clear();
        Calendar cal1 = getInstance();
        cal1.set(Calendar.YEAR, diaSeleccionado.getYear());
        cal1.set(Calendar.MONTH, diaSeleccionado.getMonth() - 1);
        cal1.set(Calendar.DAY_OF_MONTH, diaSeleccionado.getDay());
        cal1.set(Calendar.HOUR_OF_DAY, 0);
        cal1.set(Calendar.MINUTE, 0);
        cal1.set(Calendar.SECOND, 0);
        cal1.set(Calendar.MILLISECOND, 0);

        Calendar cal2 = getInstance();

        for (Cita cita : todasLasCitas) {
            cal2.setTimeInMillis(cita.getFechaTimestamp());

            if (cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                    cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)) {

                citasDelDiaSeleccionado.add(cita);
            }
        }

        adapter.setCitas(citasDelDiaSeleccionado);

    }

    private void actualizarEventosEnCalendario() {
        HashSet<CalendarDay> diasConEventos = new HashSet<>();
        for (Cita cita : todasLasCitas) {
            Calendar calEvento = Calendar.getInstance();
            calEvento.setTimeInMillis(cita.getFechaTimestamp());
            CalendarDay diaEvento = CalendarDay.from(
                    calEvento.get(Calendar.YEAR),
                    calEvento.get(Calendar.MONTH) + 1, // +1 porque Calendar.MONTH es 0-based
                    calEvento.get(Calendar.DAY_OF_MONTH)
            );
            diasConEventos.add(diaEvento);
        }

        calendarView.removeDecorators();
        calendarView.addDecorator(new CurrentDayDecorator(this));
        calendarView.addDecorator(new EventDecorator(Color.RED, diasConEventos));
    }

    private void borrarCita(Cita cita) {
        String docId = cita.getDocumentId();
        if (docId == null) {
            Toast.makeText(this, "Error: ID de cita no encontrado", Toast.LENGTH_SHORT).show();
            return;
        }

        cancelarNotificacion(cita);

        firestore.collection("usuarios").document(user.getUid())
                .collection("citas").document(docId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Cita cancelada", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error al cancelar la cita", Toast.LENGTH_SHORT).show();
                });
    }

    private void cancelarNotificacion(Cita cita) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, Notificacion.class);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                cita.getNotificationId(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        alarmManager.cancel(pendingIntent);
    }

    private static class EventDecorator implements DayViewDecorator {
        private final int color;
        private final HashSet<CalendarDay> dates;

        public EventDecorator(int color, HashSet<CalendarDay> dates) {
            this.color = color;
            this.dates = dates;
        }

        @Override
        public boolean shouldDecorate(CalendarDay day) {
            return dates.contains(day);
        }


        @Override
        public void decorate(DayViewFacade view) {
            view.addSpan(new DotSpan(8, color));
        }
    }

    private class CurrentDayDecorator implements DayViewDecorator {
        private final Drawable drawable;

        public CurrentDayDecorator(Context context) {
            drawable = ContextCompat.getDrawable(context, R.drawable.estetica_fondo_dia);
        }

        @Override
        public boolean shouldDecorate(CalendarDay day) {
            return day.equals(CalendarDay.today());
        }

        @Override
        public void decorate(DayViewFacade view) {
            view.setBackgroundDrawable(drawable);
            view.addSpan(new StyleSpan(Typeface.BOLD));
            view.addSpan(new RelativeSizeSpan(1.5f));
            view.addSpan(new ForegroundColorSpan(Color.BLACK));
        }
    }
}