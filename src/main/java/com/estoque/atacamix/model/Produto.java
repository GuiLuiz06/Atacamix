package com.estoque.atacamix.model;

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
// Remoção é LÓGICA (soft delete): a linha continua no banco, só fica marcada como removida.
// Assim as movimentações antigas continuam apontando para o produto.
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

    // Datas usadas pela página de Histórico. Podem ser null em linhas gravadas antes desta versão.
    @Column(name = "criado_em")
    private LocalDateTime criadoEm;

    // SOFT DELETE: null = produto ativo; preenchido = removido (e quando). Coluna anulável,
    // então o Hibernate (ddl-auto=update) a adiciona em um estoque.db que já tem linhas.
    @Column(name = "removido_em")
    private LocalDateTime removidoEm;

    // vira a coluna categoria_id
    @ManyToOne(optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    // Lado inverso da relação: o Hibernate carrega as movimentações do produto sozinho.
    // Sem getter de propósito: não entra no JSON da API.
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

    // Soft delete: marca como removido em vez de apagar a linha.
    // As movimentações continuam no banco, apontando para este produto.
    public void remover() {
        this.removidoEm = LocalDateTime.now();
    }

    // Edição dos dados cadastrais. O estoque atual não entra aqui: só muda por movimentações.
    public void atualizar(String nome, double preco, int estoqueMinimo, Categoria categoria) {
        this.nome = nome;
        this.preco = preco;
        this.estoqueMinimo = estoqueMinimo;
        this.categoria = categoria;
    }

    // Usado ao limpar o histórico: sem data de cadastro, a linha deixa de gerar evento.
    public void esquecerCriacao() {
        this.criadoEm = null;
    }

    public void adicionarEstoque(int quantidade) {
        estoque += quantidade;
    }

    // Regra: não dá para retirar mais do que existe em estoque.
    public void removerEstoque(int quantidade) {
        if (quantidade > estoque) {
            throw new IllegalStateException("Estoque insuficiente. Saldo atual: " + estoque + ".");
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

    public boolean isRemovido() { // vira a propriedade "removido" no JSON
        return removidoEm != null;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public LocalDateTime getRemovidoEm() {
        return removidoEm;
    }
}