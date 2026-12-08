package com.estoque.atacamix.service;

import com.estoque.atacamix.exception.RecursoNaoEncontradoException;
import com.estoque.atacamix.model.Categoria;
import com.estoque.atacamix.model.Produto;
import com.estoque.atacamix.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProdutoService {

    private final ProdutoRepository repository;
    private final CategoriaService categoriaService;

    public ProdutoService(ProdutoRepository repository, CategoriaService categoriaService) {
        this.repository = repository;
        this.categoriaService = categoriaService;
    }

    @Transactional
    public Produto cadastrar(String nome, double preco, int estoqueMinimo, Long categoriaId) {
        validarDados(nome, preco, estoqueMinimo);

        // Regra: o produto precisa de uma categoria já cadastrada (404 se não existir).
        Categoria categoria = categoriaService.buscarPorId(categoriaId);

        Produto produto = new Produto(nome.trim(), preco, estoqueMinimo, categoria);
        repository.salvar(produto); // INSERT; o id gerado pelo banco volta no objeto
        return produto;
    }

    // Edição: muda só os dados cadastrais. O estoque atual só muda por movimentações.
    @Transactional
    public Produto atualizar(Long id, String nome, double preco, int estoqueMinimo, Long categoriaId) {
        validarDados(nome, preco, estoqueMinimo);
        Produto produto = buscarPorId(id);
        Categoria categoria = categoriaService.buscarPorId(categoriaId);
        produto.atualizar(nome.trim(), preco, estoqueMinimo, categoria);
        repository.atualizar(produto);
        return produto;
    }

    @Transactional(readOnly = true)
    public List<Produto> listar() {
        return repository.listarAtivos();

        // O filtro é feito pelo banco, na consulta do Repository.
        @Transactional(readOnly = true)
        public List<Produto> listarEstoqueBaixo() {
            return repository.listarEstoqueBaixo();
        }

        @Transactional(readOnly = true)
        public Produto buscarPorId(Long id) {

            Produto produto = repository.buscarPorId(id);
            if (produto == null || produto.isRemovido()) {
                throw new RecursoNaoEncontradoException("Produto não encontrado.");
            }
            return produto;
        }

        @Transactional
        public void remover(Long id) {
            Produto produto = buscarPorId(id);

            produto.remover();
            repository.atualizar(produto);
        }

        private void validarDados(String nome, double preco, int estoqueMinimo) {
            if (nome == null || nome.isBlank()) {
                throw new IllegalArgumentException("O nome do produto é obrigatório.");
            }
            if (preco <= 0) {
                throw new IllegalArgumentException("O preço deve ser maior que zero.");
            }
            if (estoqueMinimo < 0) {
                throw new IllegalArgumentException("O estoque mínimo não pode ser negativo.");
            }
        }
    }