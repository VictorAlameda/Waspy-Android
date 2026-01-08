package com.iesazarquiel.trabajofinalgrado.medicamentos;

import android.Manifest;
import android.content.ContentResolver;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.webkit.MimeTypeMap;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.iesazarquiel.trabajofinalgrado.R;
import com.iesazarquiel.trabajofinalgrado.toolbar.FuncionToolbar;
import com.squareup.picasso.Picasso;

public class AnadirMedicamento extends FuncionToolbar {

    private ImageView imageView;
    private Button btn_imagen, btn_guardar;
    private TextInputEditText et_nombre, et_descripcion;

    private Uri uri;

    private FirebaseFirestore firestore;
    private FirebaseAuth auth;
    private FirebaseUser user;
    private StorageReference storageReference;

    private ActivityResultLauncher<String> requestPermissionLauncher;
    private ActivityResultLauncher<Intent> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentLayout(R.layout.activity_anadir_medicamento);

        firestore = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();
        storageReference = FirebaseStorage.getInstance().getReference("medicamentos_imagenes");

        imageView = findViewById(R.id.imageview_anadir_preview);
        btn_imagen = findViewById(R.id.button_seleccionar_imagen);
        et_nombre = findViewById(R.id.edittext_nombre);
        et_descripcion = findViewById(R.id.edittext_descripcion);
        btn_guardar = findViewById(R.id.button_guardar_medicamento);

        if (user == null) {
            Toast.makeText(this, "Usuario no autenticado", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        iniciarLaunchers();

        btn_imagen.setOnClickListener(view -> abrirSeleccionImagen());

        btn_guardar.setOnClickListener(view -> guardarDatos());

    }

    private void guardarDatos() {
        String nombre = et_nombre.getText().toString().trim();
        String descripcion = et_descripcion.getText().toString().trim();
        user = auth.getCurrentUser();

        if (user == null) {
            Toast.makeText(this, "No hay usuario autenticado.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(nombre)) {
            et_nombre.setError("El nombre es obligatorio");
            return;
        }

        if (TextUtils.isEmpty(descripcion)) {
            et_descripcion.setError("La descripción es obligatoria");
            return;
        }

        if (uri == null) {
            Toast.makeText(this, "Por favor, selecciona una imagen", Toast.LENGTH_SHORT).show();
            return;
        }

        subirImagenFirebase(user.getUid(), nombre, descripcion);

    }

    private void subirImagenFirebase(String uid, String nombre, String descripcion) {

        btn_guardar.setEnabled(false);

        StorageReference archivoRef = storageReference.child(uid).child(System.currentTimeMillis() + "." + extensionFichero(uri));

        archivoRef.putFile(uri).addOnSuccessListener(runnable -> {
            archivoRef.getDownloadUrl().addOnSuccessListener(uri -> {
                String imageUrl = uri.toString();
                guardarMedicamentoEnFirestore(uid, nombre, descripcion, imageUrl);
            });

        }).addOnFailureListener(e -> {
            btn_guardar.setEnabled(true);
            Toast.makeText(AnadirMedicamento.this, "Error al subir imagen: " + e.getMessage(), Toast.LENGTH_LONG).show();

        });

    }

    private void guardarMedicamentoEnFirestore(String user, String nombre, String descripcion, String imageUrl) {

        Medicamento medicamento = new Medicamento(nombre, descripcion, imageUrl, user);

        firestore.collection("usuarios").document(user).collection("medicamentos").add(medicamento).addOnSuccessListener(runnable -> {
            Toast.makeText(AnadirMedicamento.this, "Medicamento guardado", Toast.LENGTH_SHORT).show();
            finish();
        }).addOnFailureListener(e -> {
            btn_guardar.setEnabled(true);
            Toast.makeText(AnadirMedicamento.this, "Error al guardar datos: " + e.getMessage(), Toast.LENGTH_LONG).show();
        });

    }

    private Object extensionFichero(Uri uri) {
        ContentResolver contentResolver = getContentResolver();
        MimeTypeMap mimeTypeMap = MimeTypeMap.getSingleton();
        return mimeTypeMap.getExtensionFromMimeType(contentResolver.getType(uri));

    }

    private void abrirSeleccionImagen() {

        String permiso;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permiso = Manifest.permission.READ_MEDIA_IMAGES;
        } else {
            permiso = Manifest.permission.READ_EXTERNAL_STORAGE;
        }

        if (ContextCompat.checkSelfPermission(this, permiso) == PackageManager.PERMISSION_GRANTED) {
            abrirIntentGaleria();
        } else {
            requestPermissionLauncher.launch(permiso);
        }

    }

    public void iniciarLaunchers() {
        imagePickerLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), o -> {
            if (o.getResultCode() == RESULT_OK && o.getData() != null && o.getData().getData() != null) {
                uri = o.getData().getData();
                Picasso.get().load(uri).into(imageView);
            }
        });

        requestPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), o -> {
            if (o) {
                abrirIntentGaleria();
            } else {
                Toast.makeText(this, "Permiso de galería denegado", Toast.LENGTH_SHORT).show();
            }
        });

    }

    private void abrirIntentGaleria() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        imagePickerLauncher.launch(intent);

    }


}
