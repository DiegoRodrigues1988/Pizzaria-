package com.diego.example.pizzaria_app;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private Button buttonLogout, buttonContabil, buttonAgenda;
    private TextView textViewUserEmail;
    private FirebaseUser user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();

        // Encontrando os botões no layout
        buttonLogout = findViewById(R.id.buttonLogout);
        buttonContabil = findViewById(R.id.buttonContabil);
        buttonAgenda = findViewById(R.id.buttonAgenda);
        textViewUserEmail = findViewById(R.id.textViewUserEmail);

        user = mAuth.getCurrentUser();

        // Lógica para verificar se o usuário está logado
        if (user == null) {
            Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
            startActivity(intent);
            finish();
        } else {
            textViewUserEmail.setText(user.getEmail());
        }

        // Listener para o botão de Logout
        buttonLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mAuth.signOut();
                Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });

        // Listener para o botão de Contabilidade
        buttonContabil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), ContabilActivity.class);
                startActivity(intent);
            }
        });

        // Listener para o botão de Agenda
        buttonAgenda.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), AgendaActivity.class);
                startActivity(intent);
            }
        });
    }
}
