package com.estoque.atacamix.repository;

import com.estoque.atacamix.model.Categoria;

import java.util.List;

public interface CategoriaRepository {

    void salvar(Categoria categoria);

    List<Categoria> listar();

    List<Categoria> listarAtivas();

    Categoria buscarPorId(Long id);

    void atualizar(Categoria categoria);

    void remover(Long id);
}
