package com.diego.example.pizzaria_app;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class CardapioActivity extends AppCompatActivity {

    // Variaveis para a seção de Comidas
    private EditText editTextComida;
    private Button buttonAddComida;
    private LinearLayout layoutComidas;

    // Variaveis para a seção de Bebidas
    private EditText editTextBebida;
    private Button buttonAddBebida;
    private LinearLayout layoutBebidas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cardapio);

        // Inicializando componentes da seção de Comidas
        editTextComida = findViewById(R.id.editTextComida);
        buttonAddComida = findViewById(R.id.buttonAddComida);
        layoutComidas = findViewById(R.id.layoutComidas);

        // Inicializando componentes da seção de Bebidas
        editTextBebida = findViewById(R.id.editTextBebida);
        buttonAddBebida = findViewById(R.id.buttonAddBebida);
        layoutBebidas = findViewById(R.id.layoutBebidas);

        // Configurando o listener do botão para adicionar comida
        buttonAddComida.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nomeComida = editTextComida.getText().toString().trim();
                if (!nomeComida.isEmpty()) {
                    adicionarItem(nomeComida, layoutComidas);
                    editTextComida.setText(""); // Limpa o campo de texto
                }
            }
        });

        // Configurando o listener do botão para adicionar bebida
        buttonAddBebida.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nomeBebida = editTextBebida.getText().toString().trim();
                if (!nomeBebida.isEmpty()) {
                    adicionarItem(nomeBebida, layoutBebidas);
                    editTextBebida.setText(""); // Limpa o campo de texto
                }
            }
        });
    }

    /**
     * Método para adicionar um novo item (comida ou bebida) na lista.
     * Ele infla um layout de item, define o texto e adiciona um botão de exclusão.
     * @param nomeItem O nome do item a ser adicionado.
     * @param container O LinearLayout onde o item será adicionado.
     */
    private void adicionarItem(String nomeItem, LinearLayout container) {
        // Infla o layout do item que será adicionado
        LayoutInflater inflater = LayoutInflater.from(this);
        View itemView = inflater.inflate(R.layout.list_item_cardapio, container, false);

        // Encontra os componentes dentro do layout do item
        TextView textViewNome = itemView.findViewById(R.id.textViewNomeItem);
        Button buttonExcluir = itemView.findViewById(R.id.buttonExcluirItem);

        // Define o nome do item
        textViewNome.setText(nomeItem);

        // Configura o listener do botão para excluir o item
        buttonExcluir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Remove a view do item do seu container pai
                container.removeView(itemView);
            }
        });

        // Adiciona o item ao container
        container.addView(itemView);
    }
}
