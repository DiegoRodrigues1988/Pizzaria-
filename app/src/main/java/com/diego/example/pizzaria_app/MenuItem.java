package com.diego.example.pizzaria_app;

public class MenuItem {
    private String nome;
    private double preco;

    // Construtor vazio é obrigatório para o Firestore
    public MenuItem() {}

    public MenuItem(String nome, double preco) {
        this.nome = nome;
        this.preco = preco;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) {
        this.preco = preco;
    }
}
