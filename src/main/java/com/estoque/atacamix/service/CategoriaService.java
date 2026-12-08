package com.estoque.atacamix.service;

import com.estoque.atacamix.exception.RecursoNaoEncontradoException;
import com.estoque.atacamix.model.Categoria;
import com.estoque.atacamix.repository.CategoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository repository;

    // O Spring entrega as dependências pelo construtor (injeção de dependência).
    public CategoriaService(CategoriaRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Categoria cadastrar(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome da categoria é obrigatório.");
        }
        Categoria categoria = new Categoria(nome.trim());
        repository.salvar(categoria);
        return categoria;
    }

    @Transactional(readOnly = true)
    public List<Categoria> listar() {
        return repository.listarAtivas();
    }

    @Transactional(readOnly = true)
    public Categoria buscarPorId(Long id) {
        // Categoria removida (soft delete) conta como inexistente: 404.
        Categoria categoria = repository.buscarPorId(id);
        if (categoria == null || categoria.isRemovido()) {
            throw new RecursoNaoEncontradoException("Categoria não encontrada.");
        }
        return categoria;
    }

    @Transactional
    public Categoria atualizar(Long id, String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome da categoria é obrigatório.");
        }
        Categoria categoria = buscarPorId(id);
        categoria.atualizar(nome.trim());
        repository.atualizar(categoria);
        return categoria;
    }

    @Transactional
    public void remover(Long id) {
        Categoria categoria = buscarPorId(id);

        // Regra: categoria que ainda tem produtos ativos não pode ser removida.
        if (categoria.possuiProdutos()) {
            throw new IllegalStateException("Não é possível remover uma categoria que possui produtos. Remova os produtos primeiro.");
        }

        categoria.remover();
        repository.atualizar(categoria);
    }
}