package com.diego.example.pizzaria_app; // Certifique-se que este é o seu pacote

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {

    // Declaração dos componentes
    private FirebaseAuth mAuth;
    private Button buttonLogout, buttonContabil, buttonAgenda;
    private TextView textViewUserEmail;
    private FirebaseUser user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializa o Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Conecta os componentes da UI com o código
        buttonLogout = findViewById(R.id.buttonLogout);
        buttonContabil = findViewById(R.id.buttonContabil);
        buttonAgenda = findViewById(R.id.buttonAgenda);
        textViewUserEmail = findViewById(R.id.textViewUserEmail);

        // Pega o usuário atualmente logado
        user = mAuth.getCurrentUser();

        // Se não houver usuário logado, volta para a tela de login
        if (user == null) {
            Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
            startActivity(intent);
            finish();
        } else {
            // Se houver, mostra o e-mail dele na tela
            textViewUserEmail.setText(user.getEmail());
        }

        // Configura o clique do botão Sair
        buttonLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mAuth.signOut(); // Desloga o usuário
                Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });

        // Configura o clique do botão Contabilidade
        buttonContabil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), ContabilActivity.class);
                startActivity(intent);
            }
        });

        // Configura o clique do botão Agenda
        buttonAgenda.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), AgendaActivity.class);
                startActivity(intent);
            }
        });
    }
}
