package com.estoque.atacamix.repository;

import com.estoque.atacamix.model.Produto;

import java.util.List;

// Contrato de acesso aos dados de Produto.
public interface ProdutoRepository {

    void salvar(Produto produto);

    List<Produto> listar();

    List<Produto> listarAtivos();

    List<Produto> listarEstoqueBaixo();

    Produto buscarPorId(Long id);

    void atualizar(Produto produto);

    void remover(Long id);
}
