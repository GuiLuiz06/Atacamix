
package com.estoque.atacamix.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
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
// Remoção lógica: a linha continua no banco, apenas fica marcada como removida.
// Assim, o histórico de movimentações nunca perde a referência.
@Entity
@Table(name = "categorias")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome", nullable = false)
    private String nome;

    // Data de criação da categoria
    @Column(name = "criado_em")
    private LocalDateTime criadoEm;

    // Data de remoção lógica da categoria.
    @Column(name = "removido_em")
    private LocalDateTime removidoEm;

    // Relacionamento com os produtos.
    @JsonIgnore
    @OneToMany(mappedBy = "categoria")
    private List<Produto> produtos = new ArrayList<>();

    public Categoria() {
    }

    public Categoria(String nome) {
        this.nome = nome;
        this.criadoEm = LocalDateTime.now();
    }

    void adicionarProduto(Produto produto) {
        produtos.add(produto);
    }

    // Verifica se existem produtos ativos na categoria.
    public boolean possuiProdutos() {
        return produtos.stream().anyMatch(p -> !p.isRemovido());
    }

    // Remove logicamente a categoria.
    public void remover() {
        this.removidoEm = LocalDateTime.now();
    }

    // Atualiza o nome da categoria.
    public void atualizar(String nome) {
        this.nome = nome;
    }

    // Limpa a data de criação.
    public void esquecerCriacao() {
        this.criadoEm = null;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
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
