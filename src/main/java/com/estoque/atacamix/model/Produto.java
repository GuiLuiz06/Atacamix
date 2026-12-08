
package com.estoque.atacamix.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Entidade de cadastro (tabela "produtos").
@Entity
@Table(name = "produtos")
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome", nullable = false)
    private String nome;

    @Column(name = "preco", nullable = false)
    private double preco;

    @Column(name = "estoque", nullable = false)
    private int estoque;

    @Column(name = "estoque_minimo", nullable = false)
    private int estoqueMinimo;

    // Data de criação do produto
    @Column(name = "criado_em")
    private LocalDateTime criadoEm;

    // Data de remoção lógica do produto.
    @Column(name = "removido_em")
    private LocalDateTime removidoEm;

    // Relacionamento com Categoria.
    @ManyToOne(optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    // Relacionamento com Movimentacao.
    @JsonIgnore
    @OneToMany(mappedBy = "produto")
    private List<Movimentacao> movimentacoes = new ArrayList<>();

    public Produto() {
    }

    public Produto(String nome, double preco, int estoqueMinimo, Categoria categoria) {
        this.nome = nome;
        this.preco = preco;
        this.estoqueMinimo = estoqueMinimo;
        this.categoria = categoria;
        this.criadoEm = LocalDateTime.now();

        categoria.adicionarProduto(this);
    }

    void adicionarMovimentacao(Movimentacao movimentacao) {
        movimentacoes.add(movimentacao);
    }

    // Remove o produto logicamente.
    public void remover() {
        this.removidoEm = LocalDateTime.now();
    }

    // Atualiza os dados cadastrais.
    public void atualizar(String nome, double preco, int estoqueMinimo, Categoria categoria) {
        this.nome = nome;
        this.preco = preco;
        this.estoqueMinimo = estoqueMinimo;
        this.categoria = categoria;
    }

    // Limpa a data de criação.
    public void esquecerCriacao() {
        this.criadoEm = null;
    }

    public void adicionarEstoque(int quantidade) {
        estoque += quantidade;
    }

    // Retira produtos do estoque.
    public void removerEstoque(int quantidade) {
        if (quantidade > estoque) {
            throw new IllegalStateException(
                    "Estoque insuficiente. Saldo atual: " + estoque + "."
            );
        }

        estoque -= quantidade;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public double getPreco() {
        return preco;
    }

    public int getEstoque() {
        return estoque;
    }

    public int getEstoqueMinimo() {
        return estoqueMinimo;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public boolean isRemovido() {
        return removidoEm != null;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public LocalDateTime getRemovidoEm() {
        return removidoEm;
    }
}
