package com.diego.example.pizzaria_app;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration; // Importação importante
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ContabilActivity extends AppCompatActivity {

    private EditText editTextDescricao, editTextValor;
    private SwitchMaterial switchTipo;
    private Button buttonAdicionar;
    private RecyclerView recyclerViewTransacoes;
    private TextView textViewSaldoValor;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private TransacaoAdapter adapter;
    private List<Transacao> transacaoList;
    private String userId;
    private ListenerRegistration transacaoListener; // Variável para gerir o listener

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contabil);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        userId = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : null;

        editTextDescricao = findViewById(R.id.editTextDescricao);
        editTextValor = findViewById(R.id.editTextValor);
        switchTipo = findViewById(R.id.switchTipo);
        buttonAdicionar = findViewById(R.id.buttonAdicionar);
        recyclerViewTransacoes = findViewById(R.id.recyclerViewTransacoes);
        textViewSaldoValor = findViewById(R.id.textViewSaldoValor);

        transacaoList = new ArrayList<>();
        adapter = new TransacaoAdapter(transacaoList, this::mostrarDialogoExclusao);
        recyclerViewTransacoes.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewTransacoes.setAdapter(adapter);

        updateSwitchColor(switchTipo.isChecked());
        switchTipo.setOnCheckedChangeListener((buttonView, isChecked) -> updateSwitchColor(isChecked));

        buttonAdicionar.setOnClickListener(v -> adicionarTransacao());

        TextView navAgenda = findViewById(R.id.nav_agenda);
        navAgenda.setOnClickListener(v -> {
            startActivity(new Intent(ContabilActivity.this, AgendaActivity.class));
            finish();
        });

        TextView navSair = findViewById(R.id.nav_sair);
        navSair.setOnClickListener(v -> {
            startActivity(new Intent(ContabilActivity.this, MainActivity.class));
            finish();
        });
    }

    private void carregarTransacoes() {
        if (userId == null) return;

        // Remove o listener anterior para evitar duplicação
        if (transacaoListener != null) {
            transacaoListener.remove();
        }

        transacaoListener = db.collection("usuarios").document(userId).collection("transacoes")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        return;
                    }

                    transacaoList.clear();
                    double saldoTotal = 0;

                    for (QueryDocumentSnapshot doc : value) {
                        Transacao transacao = doc.toObject(Transacao.class);
                        transacao.setDocumentId(doc.getId());
                        transacaoList.add(transacao);
                        saldoTotal += transacao.getValor();
                    }
                    adapter.notifyDataSetChanged();
                    textViewSaldoValor.setText(String.format("R$ %.2f", saldoTotal));
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarTransacoes();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (transacaoListener != null) {
            transacaoListener.remove();
        }
    }

    private void updateSwitchColor(boolean isVenda) {
        int color;
        if (isVenda) {
            color = ContextCompat.getColor(this, R.color.pizzaria_green_dark);
        } else {
            color = ContextCompat.getColor(this, R.color.pizzaria_red);
        }
        DrawableCompat.setTint(switchTipo.getThumbDrawable(), color);
        DrawableCompat.setTint(switchTipo.getTrackDrawable(), color);
    }

    private void mostrarDialogoExclusao(String documentId) {
        new AlertDialog.Builder(this, R.style.AlertDialogCustom)
                .setTitle("Excluir Transação")
                .setMessage("Você tem certeza que deseja excluir este lançamento?")
                .setPositiveButton("Excluir", (dialog, which) -> excluirTransacao(documentId))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void excluirTransacao(String documentId) {
        if (userId == null || documentId == null) {
            Toast.makeText(this, "Erro: Não foi possível identificar o lançamento.", Toast.LENGTH_SHORT).show();
            return;
        }
        db.collection("usuarios").document(userId).collection("transacoes").document(documentId)
                .delete()
                .addOnSuccessListener(aVoid -> Toast.makeText(ContabilActivity.this, "Lançamento excluído.", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(ContabilActivity.this, "Erro ao excluir: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void adicionarTransacao() {
        String descricao = editTextDescricao.getText().toString().trim();
        String valorStr = editTextValor.getText().toString().trim().replace(",", ".");
        boolean isVenda = switchTipo.isChecked();

        if (descricao.isEmpty() || valorStr.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show();
            return;
        }

        double valor;
        try {
            valor = Double.parseDouble(valorStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Valor inválido", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isVenda) {
            valor = -valor;
        }

        if (userId == null) return;

        Map<String, Object> transacao = new HashMap<>();
        transacao.put("descricao", descricao);
        transacao.put("valor", valor);
        transacao.put("timestamp", System.currentTimeMillis());

        db.collection("usuarios").document(userId).collection("transacoes")
                .add(transacao)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Transação adicionada", Toast.LENGTH_SHORT).show();
                    editTextDescricao.setText("");
                    editTextValor.setText("");
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Erro ao adicionar", Toast.LENGTH_SHORT).show());
    }
}

// --- CLASSES ADICIONAIS ---
// CERTIFIQUE-SE DE COPIAR ESTAS CLASSES TAMBÉM!

class Transacao {
    private String documentId;
    private String descricao;
    private double valor;
    private long timestamp;

    public Transacao() {}

    public String getDocumentId() { return documentId; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }
    public String getDescricao() { return descricao; }
    public double getValor() { return valor; }
    public long getTimestamp() { return timestamp; }
}

class TransacaoAdapter extends RecyclerView.Adapter<TransacaoAdapter.TransacaoViewHolder> {
    private List<Transacao> transacaoList;
    private OnDeleteClickListener deleteClickListener;

    public interface OnDeleteClickListener {
        void onDeleteClick(String documentId);
    }

    public TransacaoAdapter(List<Transacao> transacaoList, OnDeleteClickListener listener) {
        this.transacaoList = transacaoList;
        this.deleteClickListener = listener;
    }

    @Override
    public TransacaoViewHolder onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
        android.view.View view = android.view.LayoutInflater.from(parent.getContext())
                .inflate(R.layout.list_item_transacao, parent, false);
        return new TransacaoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(TransacaoViewHolder holder, int position) {
        Transacao transacao = transacaoList.get(position);
        holder.textViewDescricao.setText(transacao.getDescricao());
        holder.textViewValor.setText(String.format("R$ %.2f", transacao.getValor()));

        int color;
        if (transacao.getValor() >= 0) {
            color = holder.itemView.getContext().getResources().getColor(R.color.pizzaria_gold);
        } else {
            color = holder.itemView.getContext().getResources().getColor(R.color.pizzaria_red);
        }
        holder.textViewValor.setTextColor(color);

        holder.imageViewDelete.setOnClickListener(v -> {
            if (deleteClickListener != null) {
                deleteClickListener.onDeleteClick(transacao.getDocumentId());
            }
        });
    }

    @Override
    public int getItemCount() {
        return transacaoList.size();
    }

    static class TransacaoViewHolder extends RecyclerView.ViewHolder {
        TextView textViewDescricao;
        TextView textViewValor;
        ImageView imageViewDelete;

        public TransacaoViewHolder(android.view.View itemView) {
            super(itemView);
            textViewDescricao = itemView.findViewById(R.id.textViewDescricao);
            textViewValor = itemView.findViewById(R.id.textViewValor);
            imageViewDelete = itemView.findViewById(R.id.imageViewDelete);
        }
    }
}
