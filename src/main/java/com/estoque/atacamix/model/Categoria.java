package com.estoque.atacamix.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Entidade de cadastro (tabela "categorias").
// Remoção é LÓGICA (soft delete): a linha continua no banco, só fica marcada como removida.
// Assim o histórico de movimentações nunca perde a referência.
@Entity
@Table(name = "categorias")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // id gerado pelo banco
    private Long id;

    @Column(name = "nome", nullable = false)
    private String nome;

    // Datas usadas pela página de Histórico. Podem ser null em linhas gravadas antes desta versão.
    @Column(name = "criado_em")
    private LocalDateTime criadoEm;

    // SOFT DELETE: null = categoria ativa; preenchido = removida (e quando). Coluna anulável,
    // então o Hibernate (ddl-auto=update) a adiciona em um estoque.db que já tem linhas.
    @Column(name = "removido_em")
    private LocalDateTime removidoEm;

    // Lado inverso da relação: o Hibernate carrega os produtos da categoria sozinho.
    // Sem getter de propósito: não entra no JSON da API.
    @OneToMany(mappedBy = "categoria")
    private List<Produto> produtos = new ArrayList<>();

    public Categoria() { // exigido pelo Hibernate
    }

    public Categoria(String nome) {
        this.nome = nome;
        this.criadoEm = LocalDateTime.now();
    }

    void adicionarProduto(Produto produto) {
        produtos.add(produto);
    }

    // Regra: categoria que ainda tem produtos ATIVOS não pode ser removida.
    // Produtos já removidos (soft delete) não contam: ficam só no histórico.
    public boolean possuiProdutos() {
        return produtos.stream().anyMatch(p -> !p.isRemovido());
    }

    // Soft delete: marca como removida em vez de apagar a linha.
    public void remover() {
        this.removidoEm = LocalDateTime.now();
    }

    // Edição do nome (PUT /api/categorias/{id}).
    public void atualizar(String nome) {
        this.nome = nome;
    }

    // Usado ao limpar o histórico: sem data de cadastro, a linha deixa de gerar evento.
    public void esquecerCriacao() {
        this.criadoEm = null;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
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