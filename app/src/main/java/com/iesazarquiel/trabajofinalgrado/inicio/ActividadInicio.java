package com.iesazarquiel.trabajofinalgrado.inicio;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.SignInButton;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.iesazarquiel.trabajofinalgrado.R;
import com.iesazarquiel.trabajofinalgrado.principal.ActividadPrincipal;
import com.iesazarquiel.trabajofinalgrado.principal.RegistroPerfil;

import java.util.HashMap;
import java.util.Map;

public class ActividadInicio extends AppCompatActivity {

    private TextInputEditText txtEmail, txtPassword;
    private MaterialButton btnRegistro, btnAcceso;
    private SignInButton signInButton;
    private ImageView logo;

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;

    private GoogleSignInClient mGoogleSignInClient;
    private ActivityResultLauncher<Intent> intentActivityResultLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inicio);


        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        txtEmail = findViewById(R.id.editTextText);
        txtPassword = findViewById(R.id.editTextText2);
        btnRegistro = findViewById(R.id.button);
        btnAcceso = findViewById(R.id.button2);
        signInButton = findViewById(R.id.sign_in_button);
        logo = findViewById(R.id.imageView2);

        configGoogleLogin();

        btnRegistro.setOnClickListener(view -> {
            String email = txtEmail.getText() != null ? txtEmail.getText().toString().trim() : "";
            String password = txtPassword.getText() != null ? txtPassword.getText().toString().trim() : "";
            registerUser(email, password);
        });

        btnAcceso.setOnClickListener(view -> {
            String email = txtEmail.getText() != null ? txtEmail.getText().toString().trim() : "";
            String password = txtPassword.getText() != null ? txtPassword.getText().toString().trim() : "";
            loginUser(email, password);
        });

        signInButton.setOnClickListener(view -> loginGoogle());
    }


    private void loginGoogle() {
        mGoogleSignInClient.signOut().addOnCompleteListener(this, task -> {
            Intent signInIntent = mGoogleSignInClient.getSignInIntent();
            intentActivityResultLauncher.launch(signInIntent);
        });
    }

    private void configGoogleLogin() {

        GoogleSignInOptions googleSignInOptions = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();

        mGoogleSignInClient = GoogleSignIn.getClient(this, googleSignInOptions);

        intentActivityResultLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult o) {
                        if (o.getResultCode() == RESULT_OK) {
                            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(o.getData());
                            try {
                                GoogleSignInAccount googleSignInAccount = task.getResult(ApiException.class);
                                if (googleSignInAccount != null) {

                                    firebaseAuthWithGoogle(googleSignInAccount.getIdToken());
                                } else {
                                    Toast.makeText(ActividadInicio.this, "Cuenta de Google no obtenida", Toast.LENGTH_SHORT).show();
                                }
                            } catch (ApiException apiException) {
                                Toast.makeText(ActividadInicio.this, "Error al iniciar sesión con Google (ApiException)", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(ActividadInicio.this, "Error al iniciar sesión con Google", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void firebaseAuthWithGoogle(String idToken) {
        if (idToken == null) {
            Toast.makeText(this, "Error: idToken nulo", Toast.LENGTH_SHORT).show();
            return;
        }

        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        firebaseAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = firebaseAuth.getCurrentUser();
                        revisarUsuario(user);
                    } else {
                        updateUI(null);
                    }
                });
    }

    private void updateUI(FirebaseUser user) {
        if (user != null) {
            Toast.makeText(this, "Bienvenido " + user.getDisplayName(), Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Error al iniciar sesión", Toast.LENGTH_SHORT).show();
        }
    }

    private void registerUser(String email, String password) {
        if (!compruebaCampos(email, password)) {
            return;
        }
        firebaseAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(this, task -> {
            if (task.isSuccessful()) {
                FirebaseUser user = firebaseAuth.getCurrentUser();
                revisarUsuario(user);
            } else {
                Toast.makeText(ActividadInicio.this, "Error al registrar el usuario: El email ya está en uso.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loginUser(String email, String password) {
        if (!compruebaCampos(email, password)) {
            return;
        }

        firebaseAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener(this, task -> {
            if (task.isSuccessful()) {
                FirebaseUser user = firebaseAuth.getCurrentUser();
                revisarUsuario(user);
            } else {
                Toast.makeText(ActividadInicio.this, "Error al iniciar sesión. El usuario no se ha registrado previamente.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private boolean compruebaCampos(String email, String password) {
        if (TextUtils.isEmpty(email)) {
            txtEmail.setError("Debes introducir un email");
            txtEmail.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(password)) {
            txtPassword.setError("Debes introducir una contraseña");
            txtPassword.requestFocus();
            return false;
        }

        if (password.length() < 6) {
            txtPassword.setError("La contraseña debe tener al menos 6 caracteres.");
            txtPassword.requestFocus();
            return false;
        }

        txtPassword.setError(null);
        txtEmail.setError(null);
        return true;
    }

    private void aLaPaginaPrincipal() {
        Intent intent = new Intent(ActividadInicio.this, ActividadPrincipal.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void alRegistroPerfil() {
        Intent intent = new Intent(ActividadInicio.this, RegistroPerfil.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void revisarUsuario(FirebaseUser user) {
        if (user == null) {
            return;
        }

        DocumentReference documentReference = firestore.collection("usuarios").document(user.getUid());
        documentReference.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                DocumentSnapshot document = task.getResult();
                if (document.exists() && Boolean.TRUE.equals(document.getBoolean("perfilCompleto"))) {
                    aLaPaginaPrincipal();
                } else {
                    if (!document.exists()) {
                        Map<String, Object> userData = new HashMap<>();
                        userData.put("email", user.getEmail());
                        userData.put("displayName", user.getDisplayName());
                        userData.put("createdAt", FieldValue.serverTimestamp());
                        userData.put("perfilCompleto", false);
                        documentReference.set(userData, SetOptions.merge())
                                .addOnFailureListener(e -> Log.w("INICIO", "Error al crear documento de usuario", e));
                    }
                    alRegistroPerfil();
                }
            } else {
                Toast.makeText(ActividadInicio.this, "Error al verificar perfil.", Toast.LENGTH_SHORT).show();
                alRegistroPerfil();
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        FirebaseUser user = firebaseAuth.getCurrentUser();
        if (user != null) {
            revisarUsuario(user);
        }
    }
}