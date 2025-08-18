package com.diego.example.pizzaria_app;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;

public class CardapioActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // A única coisa que esta tela faz é tentar mostrar o layout.
        setContentView(R.layout.activity_cardapio);
    }
}
