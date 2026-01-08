package com.iesazarquiel.trabajofinalgrado.sos;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.telephony.SmsManager;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.OnSuccessListener;
import com.iesazarquiel.trabajofinalgrado.R;
import com.iesazarquiel.trabajofinalgrado.toolbar.FuncionToolbar;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class SOS extends FuncionToolbar {

    private Button rescate, contacto;
    private TextView tvListaContactos;

    private SharedPreferences preferences;
    private FusedLocationProviderClient fusedLocationProviderClient;

    private ActivityResultLauncher<String[]> requestSosPermissionsLauncher;
    private ActivityResultLauncher<String> requestContactPermissionLauncher;
    private ActivityResultLauncher<Intent> contactPickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentLayout(R.layout.activity_sos);

        preferences = getSharedPreferences("SOS_prefs", Context.MODE_PRIVATE);
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);

        initSosPermissionLauncher();
        initContactPermissionLauncher();
        initContactPickerLauncher();

        tvListaContactos = findViewById(R.id.tv_lista_contactos);
        rescate = findViewById(R.id.btn_rescate);
        contacto = findViewById(R.id.btn_anadircontacto);

        actualizarVistaContactos();

        rescate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                revisaPermisosYEnviaSOS();
            }
        });

        contacto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                revisaPermisosYSeleccionaContactos();
            }
        });
    }

    private void revisaPermisosYEnviaSOS() {
        String[] permisosRequeridos = {Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.SEND_SMS};
        boolean permisosConcedidos = true;

        for (String permiso : permisosRequeridos) {
            if (checkSelfPermission(permiso) != PackageManager.PERMISSION_GRANTED) {
                permisosConcedidos = false;
                break;
            }
        }

        if (permisosConcedidos) {
            localizayenvia();
        } else {
            requestSosPermissionsLauncher.launch(permisosRequeridos);
        }
    }

    private void revisaPermisosYSeleccionaContactos() {
        if (checkSelfPermission(Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) {
            eligeContacto();
        } else {
            requestContactPermissionLauncher.launch(Manifest.permission.READ_CONTACTS);
        }
    }

    private void eligeContacto() {
        Intent intent = new Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI);
        contactPickerLauncher.launch(intent);
    }

    private void initContactPickerLauncher() {
        contactPickerLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback<ActivityResult>() {
            @Override
            public void onActivityResult(ActivityResult result) {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    resultadoEscogerContacto(result.getData());
                }
            }
        });
    }

    private void initContactPermissionLauncher() {
        requestContactPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), new ActivityResultCallback<Boolean>() {
            @Override
            public void onActivityResult(Boolean isGranted) {
                if (isGranted) {
                    eligeContacto();
                } else {
                    Toast.makeText(SOS.this, "Permiso de contactos necesario para añadir desde la agenda", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void initSosPermissionLauncher() {
        requestSosPermissionsLauncher = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), new ActivityResultCallback<Map<String, Boolean>>() {
            @Override
            public void onActivityResult(Map<String, Boolean> result) {
                boolean loc = result.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false);
                boolean sms = result.getOrDefault(Manifest.permission.SEND_SMS, false);

                if (loc && sms) {
                    localizayenvia();
                } else {
                    Toast.makeText(SOS.this, "No se pueden enviar SOS sin permisos de Localización y SMS", Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private void resultadoEscogerContacto(Intent data) {
        Uri contactUri = data.getData();
        Cursor cursor = null;
        String name = null;
        String number = null;

        try {
            cursor = getContentResolver().query(contactUri, null, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                int idIndex = cursor.getColumnIndex(ContactsContract.Contacts._ID);
                int nameIndex = cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME);
                int hasPhoneIndex = cursor.getColumnIndex(ContactsContract.Contacts.HAS_PHONE_NUMBER);

                if (idIndex > -1 && nameIndex > -1 && hasPhoneIndex > -1) {
                    String id = cursor.getString(idIndex);
                    name = cursor.getString(nameIndex);

                    if (Integer.parseInt(cursor.getString(hasPhoneIndex)) > 0) {
                        Cursor pCur = getContentResolver().query(
                                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                                null,
                                ContactsContract.CommonDataKinds.Phone.CONTACT_ID + " = ?",
                                new String[]{id}, null);

                        if (pCur != null && pCur.moveToFirst()) {
                            int numIndex = pCur.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER);
                            if (numIndex > -1) {
                                number = pCur.getString(numIndex).replaceAll("[^0-9+]", "");
                            }
                            pCur.close();
                        }
                    }
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error al procesar el contacto", Toast.LENGTH_SHORT).show();
        } finally {
            if (cursor != null) cursor.close();
        }

        if (name != null && number != null) {
            guardarContactoPrefs(name, number);
        } else {
            Toast.makeText(this, "No se pudo obtener el número del contacto", Toast.LENGTH_SHORT).show();
        }
    }

    private void guardarContactoPrefs(String nombre, String numero) {
        SharedPreferences.Editor editor = preferences.edit();
        Set<String> contactos = new HashSet<>(preferences.getStringSet("lista_contactos", new HashSet<>()));

        String contacto = nombre + ": " + numero;

        if (contactos.add(contacto)) {
            Toast.makeText(this, "Contacto " + nombre + " añadido", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "El contacto " + nombre + " ya estaba en la lista", Toast.LENGTH_SHORT).show();
        }
        editor.putStringSet("lista_contactos", contactos);
        editor.apply();

        actualizarVistaContactos();
    }

    private void actualizarVistaContactos() {
        Set<String> contactos = preferences.getStringSet("lista_contactos", new HashSet<>());

        if (contactos.isEmpty()) {
            tvListaContactos.setText("No hay contactos SOS seleccionados. Añada al menos uno.");
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append("Contactos avisados:\n");

            for (String c : contactos) {
                String[] partes = c.split(":");
                if (partes.length > 0) {
                    sb.append("- ").append(partes[0]).append("\n");
                }
            }
            tvListaContactos.setText(sb.toString());
        }
    }

    private void localizayenvia() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        Toast.makeText(this, "Obteniendo ubicación y enviando alerta...", Toast.LENGTH_SHORT).show();

        fusedLocationProviderClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener(this, new OnSuccessListener<Location>() {
                    @Override
                    public void onSuccess(Location location) {
                        if (location != null) {
                            String mapsUrl = "https://maps.google.com/?q=" + location.getLatitude() + "," + location.getLongitude();
                            String mensaje = "¡AYUDA! SOS enviado desde Waspy. Mi ubicación: " + mapsUrl;
                            enviarSMSaContactos(mensaje);
                        } else {
                            Toast.makeText(SOS.this, "No se pudo obtener la ubicación. Activa el GPS.", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .addOnFailureListener(this, e -> {
                    Toast.makeText(SOS.this, "Error al obtener la ubicación", Toast.LENGTH_SHORT).show();
                });
    }

    private void enviarSMSaContactos(String mensaje) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        Set<String> contactos = preferences.getStringSet("lista_contactos", new HashSet<>());

        if (contactos.isEmpty()) {
            Toast.makeText(this, "No hay contactos SOS. Añade uno primero.", Toast.LENGTH_LONG).show();
            return;
        }

        try {
            SmsManager smsManager = SmsManager.getDefault();
            ArrayList<String> partesMensaje = smsManager.divideMessage(mensaje);
            int contadorSMS = 0;

            for (String contacto : contactos) {
                String[] partes = contacto.split(": ", 2);
                String numeroDestino = "";

                if (partes.length == 2) {
                    numeroDestino = partes[1];
                } else {
                    numeroDestino = contacto.replaceAll("[^0-9+]", "");
                }

                if (!numeroDestino.isEmpty()) {
                    smsManager.sendMultipartTextMessage(numeroDestino, null, partesMensaje, null, null);
                    contadorSMS++;
                }
            }

            if (contadorSMS > 0) {
                Toast.makeText(this, "¡Mensajes SOS enviados a " + contadorSMS + " contactos!", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "No se pudo enviar SMS a ningún contacto.", Toast.LENGTH_LONG).show();
            }

        } catch (Exception e) {
            Toast.makeText(this, "Error al enviar SMS.", Toast.LENGTH_SHORT).show();
        }
    }
}