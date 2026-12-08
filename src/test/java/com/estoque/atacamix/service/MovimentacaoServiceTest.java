package com.estoque.atacamix.service;

import com.estoque.atacamix.exception.RecursoNaoEncontradoException;
import com.estoque.atacamix.model.Categoria;
import com.estoque.atacamix.model.Movimentacao;
import com.estoque.atacamix.model.Produto;
import com.estoque.atacamix.repository.MovimentacaoRepository;
import com.estoque.atacamix.repository.ProdutoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovimentacaoServiceTest {

    @Mock
    private MovimentacaoRepository movimentacaoRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private ProdutoService produtoService;

    private MovimentacaoService service;
    private Produto produto;

    @BeforeEach
    void setUp() {
        service = new MovimentacaoService(movimentacaoRepository, produtoRepository, produtoService);
        produto = new Produto("Teclado", 100.0, 5, new Categoria("Periféricos"));
    }

    @Test
    void entradaDeveSomarNoSaldoEGravarMovimentacao() {
        when(produtoService.buscarPorId(1L)).thenReturn(produto);

        Movimentacao mov = service.registrarEntrada(1L, 10);

        assertEquals(10, produto.getEstoque());
        assertEquals(Movimentacao.Tipo.ENTRADA, mov.getTipo());
        assertEquals(10, mov.getQuantidade());
        verify(produtoRepository).atualizar(produto); // o novo saldo foi enviado para o banco
        verify(movimentacaoRepository).salvar(mov);
    }

    @Test
    void saidaDeveSubtrairDoSaldo() {
        produto.adicionarEstoque(10);
        when(produtoService.buscarPorId(1L)).thenReturn(produto);

        Movimentacao mov = service.registrarSaida(1L, 4);

        assertEquals(6, produto.getEstoque());
        assertEquals(Movimentacao.Tipo.SAIDA, mov.getTipo());
    }

    @Test
    void naoDevePermitirSaidaMaiorQueOEstoque() {
        produto.adicionarEstoque(5);
        when(produtoService.buscarPorId(1L)).thenReturn(produto);

        assertThrows(IllegalStateException.class, () -> service.registrarSaida(1L, 6));

        assertEquals(5, produto.getEstoque()); // saldo não mudou
        verify(produtoRepository, never()).atualizar(any());
        verify(movimentacaoRepository, never()).salvar(any());
    }

    @Test
    void naoDevePermitirQuantidadeMenorOuIgualAZero() {
        assertThrows(IllegalArgumentException.class, () -> service.registrarEntrada(1L, 0));
        assertThrows(IllegalArgumentException.class, () -> service.registrarSaida(1L, -3));

        verify(movimentacaoRepository, never()).salvar(any());
    }

    @Test
    void naoDevePermitirMovimentarProdutoInexistente() {
        when(produtoService.buscarPorId(999L))
                .thenThrow(new RecursoNaoEncontradoException("Produto não encontrado."));

        assertThrows(RecursoNaoEncontradoException.class, () -> service.registrarEntrada(999L, 5));

        verify(movimentacaoRepository, never()).salvar(any());
    }
}
