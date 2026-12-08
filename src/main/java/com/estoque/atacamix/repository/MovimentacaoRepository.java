package com.estoque.atacamix.repository;

import com.estoque.atacamix.model.Movimentacao;

import java.util.List;

// Contrato de acesso aos dados de Movimentacao (entidade de fluxo).
public interface MovimentacaoRepository {

    void salvar(Movimentacao movimentacao); // INSERT; o id gerado pelo banco volta no próprio objeto

    List<Movimentacao> listar();            // da mais recente para a mais antiga

    Movimentacao buscarPorId(Long id);      // null se não existir

    void atualizar(Movimentacao movimentacao);

    void remover(Long id);                  // usado apenas ao limpar o histórico
}

