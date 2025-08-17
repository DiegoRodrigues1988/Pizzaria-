package com.diego.example.pizzaria_app; // Certifique-se que este é o seu pacote

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class LoginActivity extends AppCompatActivity {

    // Declaração dos componentes
    private AutoCompleteTextView autoCompleteEmail;
    private EditText editTextPassword;
    private Button buttonLogin, buttonRegister;
    private ProgressBar progressBar;
    private FirebaseAuth mAuth;
    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "PizzariaPrefs";
    private static final String KEY_EMAILS = "saved_emails";

    @Override
    public void onStart() {
        super.onStart();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if(currentUser != null){
            Intent intent = new Intent(getApplicationContext(), MainActivity.class);
            startActivity(intent);
            finish();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();
        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        // Conecta os componentes da UI com o código usando os IDs corretos
        autoCompleteEmail = findViewById(R.id.autoCompleteEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonLogin = findViewById(R.id.buttonLogin);
        buttonRegister = findViewById(R.id.buttonRegister);
        progressBar = findViewById(R.id.progressBar);

        // Carrega os e-mails salvos e configura o autocompletar
        loadSavedEmails();

        buttonRegister.setOnClickListener(v -> performRegister());
        buttonLogin.setOnClickListener(v -> performLogin());
    }

    private void performRegister() {
        progressBar.setVisibility(View.VISIBLE);
        String email = String.valueOf(autoCompleteEmail.getText());
        String password = String.valueOf(editTextPassword.getText());

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(LoginActivity.this, "Preencha todos os campos", Toast.LENGTH_SHORT).show();
            progressBar.setVisibility(View.GONE);
            return;
        }

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    progressBar.setVisibility(View.GONE);
                    if (task.isSuccessful()) {
                        Toast.makeText(LoginActivity.this, "Conta criada.", Toast.LENGTH_SHORT).show();
                        saveEmail(email); // Salva o e-mail
                        goToMainActivity();
                    } else {
                        Toast.makeText(LoginActivity.this, "Falha ao criar conta.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void performLogin() {
        progressBar.setVisibility(View.VISIBLE);
        String email = String.valueOf(autoCompleteEmail.getText());
        String password = String.valueOf(editTextPassword.getText());

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(LoginActivity.this, "Preencha todos os campos", Toast.LENGTH_SHORT).show();
            progressBar.setVisibility(View.GONE);
            return;
        }

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    progressBar.setVisibility(View.GONE);
                    if (task.isSuccessful()) {
                        Toast.makeText(getApplicationContext(), "Login bem-sucedido.", Toast.LENGTH_SHORT).show();
                        saveEmail(email); // Salva o e-mail
                        goToMainActivity();
                    } else {
                        Toast.makeText(LoginActivity.this, "E-mail ou senha inválidos.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void saveEmail(String email) {
        Set<String> emails = sharedPreferences.getStringSet(KEY_EMAILS, new HashSet<>());
        // Usamos uma cópia para poder modificar
        Set<String> newEmails = new HashSet<>(emails);
        newEmails.add(email);
        sharedPreferences.edit().putStringSet(KEY_EMAILS, newEmails).apply();
    }

    private void loadSavedEmails() {
        Set<String> emails = sharedPreferences.getStringSet(KEY_EMAILS, null);
        if (emails != null) {
            ArrayList<String> emailList = new ArrayList<>(emails);
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                    android.R.layout.simple_dropdown_item_1line, emailList);
            autoCompleteEmail.setAdapter(adapter);
        }
    }

    private void goToMainActivity() {
        Intent intent = new Intent(getApplicationContext(), MainActivity.class);
        startActivity(intent);
        finish();
    }
}
