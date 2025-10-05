package com.example.appdelicia01.ui.auth;

import android.content.Intent;
// SharedPreferences ya no se usará para el estado de login aquí
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar; // Importar ProgressBar
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.appdelicia01.R;
// Asumiendo que tu actividad principal después del login es CatalogActivity
// Cambia esto si tu actividad principal tiene otro nombre.
import com.example.appdelicia01.ui.catalog.CatalogActivity;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvRegister, tvForgotPassword;
    private ProgressBar progressBarLogin; // Referencia al ProgressBar

    // Instancia de FirebaseAuth
    private FirebaseAuth mAuth;

    // Ya no necesitamos estas constantes para el manejo de SharedPreferences aquí
    // public static final String PREFS_NAME = "AppPrefs";
    // public static final String KEY_IS_LOGGED_IN = "IS_LOGGED_IN";
    // public static final String KEY_USER_EMAIL = "LOGGED_IN_USER_EMAIL";
    private static final int REGISTER_REQUEST_CODE = 1002;
    private static final String TAG = "LoginActivity";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Inicializar Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Inicializar vistas
        tilEmail = findViewById(R.id.tilEmail);
        etEmail = findViewById(R.id.etEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        // Asegúrate de que el ID coincida con el de tu layout XML
        progressBarLogin = findViewById(R.id.progressBarLogin);


        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performLogin();
            }
        });

        if (tvRegister != null) {
            tvRegister.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "tvRegister clicked, attempting to start RegisterActivity.");
                    Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                    // No necesitas startActivityForResult si ya no pasas el email de vuelta
                    // para SharedPreferences. Si aún quieres el comportamiento de pre-rellenar
                    // el email después del registro, puedes mantenerlo.
                    startActivityForResult(intent, REGISTER_REQUEST_CODE);
                }
            });
        } else {
            Log.e(TAG, "tvRegister is NULL, cannot set OnClickListener.");
        }

        if (tvForgotPassword != null) {
            tvForgotPassword.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // TODO: Implementar lógica de "Olvidé Contraseña" con Firebase
                    Toast.makeText(LoginActivity.this, "Ir a Olvidé Contraseña (Pendiente con Firebase)", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Comprobar si el usuario ya está logueado (sesión activa)
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            // El usuario ya está logueado, ir a la actividad principal
            Log.d(TAG, "Usuario ya logueado: " + currentUser.getEmail());
            navigateToMainActivity();
        } else {
            Log.d(TAG, "Ningún usuario logueado.");
        }
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REGISTER_REQUEST_CODE && resultCode == RESULT_OK) {
            Toast.makeText(this, "Registro exitoso. Por favor, inicia sesión.", Toast.LENGTH_LONG).show();
            if (data != null && data.hasExtra("REGISTERED_EMAIL")) {
                etEmail.setText(data.getStringExtra("REGISTERED_EMAIL"));
                etPassword.requestFocus(); // Poner el foco en el campo de contraseña
            }
        } else if (requestCode == REGISTER_REQUEST_CODE) {
            // Podrías mostrar un mensaje si el registro fue cancelado, opcional.
            // Toast.makeText(this, "Registro cancelado o no completado.", Toast.LENGTH_SHORT).show();
        }
    }

    private void performLogin() {
        String email = etEmail.getText().toString().trim().toLowerCase();
        String password = etPassword.getText().toString().trim();

        // Validaciones básicas de campos (se mantienen igual)
        boolean isValid = true;
        if (email.isEmpty()) {
            tilEmail.setError("El correo es requerido");
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Ingrese un correo válido");
            isValid = false;
        } else {
            tilEmail.setError(null);
        }

        if (password.isEmpty()) {
            tilPassword.setError("La contraseña es requerida");
            isValid = false;
        } else {
            tilPassword.setError(null);
        }

        if (!isValid) {
            return;
        }

        setLoading(true); // Mostrar ProgressBar

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        setLoading(false); // Ocultar ProgressBar
                        if (task.isSuccessful()) {
                            // Inicio de sesión exitoso
                            Log.d(TAG, "signInWithEmail:success");
                            FirebaseUser user = mAuth.getCurrentUser();
                            Toast.makeText(LoginActivity.this, "Inicio de sesión exitoso: " + (user != null ? user.getEmail() : ""), Toast.LENGTH_SHORT).show();
                            navigateToMainActivity();
                        } else {
                            // Si el inicio de sesión falla, muestra un mensaje al usuario.
                            Log.w(TAG, "signInWithEmail:failure", task.getException());
                            String errorMessage = "Error de autenticación.";
                            if (task.getException() != null) {
                                // Puedes personalizar los mensajes basados en el tipo de excepción
                                // ej. FirebaseAuthInvalidUserException, FirebaseAuthInvalidCredentialsException
                                Log.e(TAG, "Error: " + task.getException().getMessage());
                                if (task.getException() instanceof com.google.firebase.auth.FirebaseAuthInvalidUserException) {
                                    errorMessage = "No existe una cuenta con este correo electrónico.";
                                    tilEmail.setError(errorMessage);
                                    tilPassword.setError(null);
                                } else if (task.getException() instanceof com.google.firebase.auth.FirebaseAuthInvalidCredentialsException) {
                                    errorMessage = "La contraseña es incorrecta.";
                                    tilPassword.setError(errorMessage);
                                    tilEmail.setError(null);
                                } else {
                                    errorMessage = "Error de autenticación: " + task.getException().getLocalizedMessage();
                                }
                            }
                            Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void navigateToMainActivity() {
        // Cambia CatalogActivity.class por tu actividad principal si es diferente
        Intent intent = new Intent(LoginActivity.this, CatalogActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // Limpia la pila de actividades
        startActivity(intent);
        finish(); // Cierra LoginActivity para que el usuario no pueda volver con el botón "atrás"
    }

    private void setLoading(boolean isLoading) {
        if (isLoading) {
            btnLogin.setEnabled(false);
            btnLogin.setAlpha(0.5f);
            progressBarLogin.setVisibility(View.VISIBLE);
        } else {
            btnLogin.setEnabled(true);
            btnLogin.setAlpha(1.0f);
            progressBarLogin.setVisibility(View.GONE);
        }
    }
}
