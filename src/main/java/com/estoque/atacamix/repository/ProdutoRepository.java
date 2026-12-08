package com.estoque.atacamix.repository;

import com.estoque.atacamix.model.Produto;

import java.util.List;

// Contrato de acesso aos dados de Produto.
public interface ProdutoRepository {

    void salvar(Produto produto);           // INSERT; o id gerado pelo banco volta no próprio objeto

    List<Produto> listar();                 // TODOS, inclusive os removidos (usado pelo Histórico)

    List<Produto> listarAtivos();           // só os não removidos, ordenados por nome

    List<Produto> listarEstoqueBaixo();     // consulta com filtro: ativos com estoque <= estoque mínimo

    Produto buscarPorId(Long id);           // null se não existir

    void atualizar(Produto produto);        // UPDATE (ex.: novo saldo de estoque)

    void remover(Long id);                  // DELETE físico (a remoção lógica é feita no Service via atualizar)
}
