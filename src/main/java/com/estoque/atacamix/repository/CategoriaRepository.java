package com.estoque.atacamix.repository;

import com.estoque.atacamix.model.Categoria;

import java.util.List;

// Contrato de acesso aos dados de Categoria. O Service conhece só esta interface;
// como os dados são guardados (Hibernate + SQLite) fica na implementação.
public interface CategoriaRepository {

    void salvar(Categoria categoria);       // INSERT; o id gerado pelo banco volta no próprio objeto

    List<Categoria> listar();               // TODAS, inclusive as removidas (usado pelo Histórico)

    List<Categoria> listarAtivas();         // só as não removidas, ordenadas por nome

    Categoria buscarPorId(Long id);         // null se não existir

    void atualizar(Categoria categoria);    // UPDATE

    void remover(Long id);                  // DELETE físico (a remoção lógica é feita no Service via atualizar)
}