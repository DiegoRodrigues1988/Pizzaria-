package com.diego.example.pizzaria_app;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CalendarView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration; // Importação importante
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AgendaActivity extends AppCompatActivity {

    private static final String TAG = "AgendaActivity";

    private CalendarView calendarView;
    private RecyclerView recyclerViewAgendamentos;
    private FloatingActionButton fabAdicionarAgendamento;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private AgendamentoAdapter adapter;
    private List<Agendamento> agendamentoList;
    private String selectedDate;
    private String userId;
    private ListenerRegistration agendamentoListener; // Variável para gerir o listener

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agenda);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        userId = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : null;

        calendarView = findViewById(R.id.calendarView);
        recyclerViewAgendamentos = findViewById(R.id.recyclerViewAgendamentos);
        fabAdicionarAgendamento = findViewById(R.id.fabAdicionarAgendamento);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        selectedDate = sdf.format(Calendar.getInstance().getTime());

        agendamentoList = new ArrayList<>();
        adapter = new AgendamentoAdapter(agendamentoList, this::mostrarDialogoExclusao);
        recyclerViewAgendamentos.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewAgendamentos.setAdapter(adapter);

        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            selectedDate = String.format(Locale.getDefault(), "%d-%02d-%02d", year, month + 1, dayOfMonth);
            carregarAgendamentos();
        });

        fabAdicionarAgendamento.setOnClickListener(v -> mostrarDialogoAdicionar());

        TextView navContabil = findViewById(R.id.nav_contabil);
        navContabil.setOnClickListener(v -> {
            startActivity(new Intent(AgendaActivity.this, ContabilActivity.class));
            finish();
        });

        TextView navSair = findViewById(R.id.nav_sair);
        navSair.setOnClickListener(v -> {
            startActivity(new Intent(AgendaActivity.this, MainActivity.class));
            finish();
        });
    }

    private void carregarAgendamentos() {
        if (userId == null) return;

        if (agendamentoListener != null) {
            agendamentoListener.remove();
        }

        agendamentoListener = db.collection("usuarios").document(userId).collection("agendamentos")
                .whereEqualTo("data", selectedDate)
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Log.e(TAG, "Erro ao ouvir por agendamentos.", error);
                        return;
                    }

                    agendamentoList.clear();
                    for (QueryDocumentSnapshot doc : value) {
                        Agendamento agendamento = doc.toObject(Agendamento.class);
                        agendamento.setDocumentId(doc.getId());
                        agendamentoList.add(agendamento);
                    }
                    adapter.notifyDataSetChanged();
                    Log.d(TAG, "Lista de agendamentos atualizada em tempo real. Itens: " + agendamentoList.size());
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarAgendamentos();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (agendamentoListener != null) {
            agendamentoListener.remove();
        }
    }

    private void mostrarDialogoExclusao(String documentId) {
        new AlertDialog.Builder(this, R.style.AlertDialogCustom)
                .setTitle("Excluir Agendamento")
                .setMessage("Você tem certeza que deseja excluir este evento?")
                .setPositiveButton("Excluir", (dialog, which) -> excluirAgendamento(documentId))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void excluirAgendamento(String documentId) {
        if (userId == null || documentId == null) {
            Toast.makeText(this, "Erro: Não foi possível identificar o agendamento.", Toast.LENGTH_SHORT).show();
            return;
        }
        db.collection("usuarios").document(userId).collection("agendamentos").document(documentId)
                .delete()
                .addOnSuccessListener(aVoid -> Toast.makeText(AgendaActivity.this, "Agendamento excluído.", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(AgendaActivity.this, "Erro ao excluir: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void mostrarDialogoAdicionar() {
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_add_agendamento, null);
        final EditText input = dialogView.findViewById(R.id.inputDescricaoAgendamento);

        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.AlertDialogCustom);
        builder.setTitle("Novo Agendamento para " + selectedDate);
        builder.setView(dialogView);

        builder.setPositiveButton("Salvar", (dialog, which) -> {
            String descricao = input.getText().toString().trim();
            if (!descricao.isEmpty()) {
                salvarAgendamento(descricao);
            }
        });
        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    private void salvarAgendamento(String descricao) {
        if (userId == null) return;

        Map<String, Object> agendamento = new HashMap<>();
        agendamento.put("descricao", descricao);
        agendamento.put("data", selectedDate);
        agendamento.put("timestamp", System.currentTimeMillis());

        db.collection("usuarios").document(userId).collection("agendamentos")
                .add(agendamento)
                .addOnSuccessListener(documentReference -> Toast.makeText(this, "Agendamento salvo", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Erro ao salvar", Toast.LENGTH_SHORT).show());
    }
}

// --- CLASSES ADICIONAIS ---
// CERTIFIQUE-SE DE COPIAR ESTAS CLASSES TAMBÉM!

class Agendamento {
    private String documentId;
    private String descricao;
    private String data;
    private long timestamp;

    public Agendamento() {}

    public String getDocumentId() { return documentId; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }
    public String getDescricao() { return descricao; }
    public String getData() { return data; }
    public long getTimestamp() { return timestamp; }
}

class AgendamentoAdapter extends RecyclerView.Adapter<AgendamentoAdapter.AgendamentoViewHolder> {
    private List<Agendamento> agendamentoList;
    private OnDeleteClickListener deleteClickListener;

    public interface OnDeleteClickListener {
        void onDeleteClick(String documentId);
    }

    public AgendamentoAdapter(List<Agendamento> agendamentoList, OnDeleteClickListener listener) {
        this.agendamentoList = agendamentoList;
        this.deleteClickListener = listener;
    }

    @NonNull
    @Override
    public AgendamentoViewHolder onCreateViewHolder(@NonNull android.view.ViewGroup parent, int viewType) {
        android.view.View view = android.view.LayoutInflater.from(parent.getContext())
                .inflate(R.layout.list_item_agendamento, parent, false);
        return new AgendamentoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AgendamentoViewHolder holder, int position) {
        Agendamento agendamento = agendamentoList.get(position);
        holder.textViewDescricao.setText(agendamento.getDescricao());

        holder.imageViewDelete.setOnClickListener(v -> {
            if (deleteClickListener != null) {
                deleteClickListener.onDeleteClick(agendamento.getDocumentId());
            }
        });
    }

    @Override
    public int getItemCount() {
        return agendamentoList.size();
    }

    static class AgendamentoViewHolder extends RecyclerView.ViewHolder {
        TextView textViewDescricao;
        ImageView imageViewDelete;

        public AgendamentoViewHolder(@NonNull android.view.View itemView) {
            super(itemView);
            textViewDescricao = itemView.findViewById(R.id.textViewDescricaoAgendamento);
            imageViewDelete = itemView.findViewById(R.id.imageViewDeleteAgenda);
        }
    }
}
