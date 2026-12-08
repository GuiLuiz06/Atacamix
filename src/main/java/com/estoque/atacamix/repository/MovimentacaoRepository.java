package com.estoque.atacamix.repository;

import com.estoque.atacamix.model.Movimentacao;

import java.util.List;

// Contrato de acesso aos dados de Movimentacao (entidade de fluxo).
public interface MovimentacaoRepository {

    void salvar(Movimentacao movimentacao);

    List<Movimentacao> listar();

    Movimentacao buscarPorId(Long id);

    void atualizar(Movimentacao movimentacao);

    void remover(Long id);
}

