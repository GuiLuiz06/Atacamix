package com.estoque.atacamix.service;

import com.estoque.atacamix.model.Movimentacao;
import com.estoque.atacamix.model.Produto;
import com.estoque.atacamix.repository.MovimentacaoRepository;
import com.estoque.atacamix.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Operação de fluxo: entradas e saídas mudam o saldo do produto.
@Service
public class MovimentacaoService {

    private final MovimentacaoRepository repository;
    private final ProdutoRepository produtoRepository;
    private final ProdutoService produtoService;

    public MovimentacaoService(MovimentacaoRepository repository,
                               ProdutoRepository produtoRepository,
                               ProdutoService produtoService) {
        this.repository = repository;
        this.produtoRepository = produtoRepository;
        this.produtoService = produtoService;
    }

    // @Transactional: o novo saldo do produto e a movimentação são gravados juntos.
    // Se qualquer regra falhar (exceção), nada é gravado.
    @Transactional
    public Movimentacao registrarEntrada(Long produtoId, int quantidade) {
        validarQuantidade(quantidade);
        Produto produto = produtoService.buscarPorId(produtoId); // regra: produto precisa existir

        produto.adicionarEstoque(quantidade);
        return gravar(produto, Movimentacao.Tipo.ENTRADA, quantidade);
    }

    @Transactional
    public Movimentacao registrarSaida(Long produtoId, int quantidade) {
        validarQuantidade(quantidade);
        Produto produto = produtoService.buscarPorId(produtoId);

        produto.removerEstoque(quantidade);
        return gravar(produto, Movimentacao.Tipo.SAIDA, quantidade);
    }

    @Transactional(readOnly = true)
    public List<Movimentacao> listar() {
        return repository.findAllByOrderByIdDesc();
    }

    // Regra: o novo saldo precisa ser gravado no banco, senão o estoque antigo voltaria.
    private Movimentacao gravar(Produto produto, Movimentacao.Tipo tipo, int quantidade) {
        produtoRepository.save(produto);
        Movimentacao movimentacao = new Movimentacao(produto, tipo, quantidade);
        repository.save(movimentacao);
        return movimentacao;
    }

    // Regra: a quantidade deve ser maior que zero.
    private void validarQuantidade(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }
    }
}
