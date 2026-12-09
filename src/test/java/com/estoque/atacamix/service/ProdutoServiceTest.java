package com.estoque.atacamix.service;

import com.estoque.atacamix.exception.RecursoNaoEncontradoException;
import com.estoque.atacamix.model.Categoria;
import com.estoque.atacamix.model.Movimentacao;
import com.estoque.atacamix.model.Produto;
import com.estoque.atacamix.repository.ProdutoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {

    @Mock
    private ProdutoRepository repository;

    @Mock
    private CategoriaService categoriaService;

    private ProdutoService service;
    private Categoria categoria;

    @BeforeEach
    void setUp() {
        service = new ProdutoService(repository, categoriaService);
        categoria = new Categoria("Periféricos");
    }

    @Test
    void deveCadastrarProdutoComCategoriaExistente() {
        when(categoriaService.buscarPorId(1L)).thenReturn(categoria);

        Produto produto = service.cadastrar("  Teclado  ", 100.0, 5, 1L);

        assertEquals("Teclado", produto.getNome()); // nome vem sem espaços nas pontas
        assertEquals(100.0, produto.getPreco());
        assertEquals(0, produto.getEstoque());
        assertEquals(categoria, produto.getCategoria());
        assertFalse(produto.isRemovido());
        assertNotNull(produto.getCriadoEm()); // a data de cadastro alimenta o Histórico
        verify(repository).save(produto); // INSERT pelo Repository
    }

    @Test
    void naoDeveCadastrarComDadosInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> service.cadastrar(" ", 10.0, 1, 1L));
        assertThrows(IllegalArgumentException.class, () -> service.cadastrar("Mouse", 0, 1, 1L));
        assertThrows(IllegalArgumentException.class, () -> service.cadastrar("Mouse", 10.0, -1, 1L));

        verify(repository, never()).save(any());
    }

    @Test
    void naoDeveCadastrarComCategoriaInexistente() {
        when(categoriaService.buscarPorId(99L))
                .thenThrow(new RecursoNaoEncontradoException("Categoria não encontrada."));

        assertThrows(RecursoNaoEncontradoException.class, () -> service.cadastrar("Mouse", 10.0, 1, 99L));

        verify(repository, never()).save(any());
    }

    @Test
    void buscarPorIdInexistenteDeveLancarNaoEncontrado() {
        when(repository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarPorId(5L));
    }

    @Test
    void produtoRemovidoContaComoInexistente() {
        Produto produto = new Produto("Mouse", 10.0, 1, categoria);
        produto.remover();
        when(repository.findById(1L)).thenReturn(Optional.of(produto));

        assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarPorId(1L));
        assertThrows(RecursoNaoEncontradoException.class, () -> service.remover(1L)); // não remove duas vezes
        verify(repository, never()).save(any());
    }

    @Test
    void removerProdutoComMovimentacoesDeveSerSoftDelete() {
        Produto produto = new Produto("Mouse", 10.0, 1, categoria);
        new Movimentacao(produto, Movimentacao.Tipo.ENTRADA, 1); // o construtor vincula ao produto
        when(repository.findById(1L)).thenReturn(Optional.of(produto));

        service.remover(1L);

        // produto com histórico PODE ser removido: a linha continua no banco, marcada como removida
        assertTrue(produto.isRemovido());
        assertNotNull(produto.getRemovidoEm());
        verify(repository).save(produto);
        verify(repository, never()).deleteById(any()); // nenhum DELETE
    }

    @Test
    void removerProdutoSemMovimentacoesTambemEhSoftDelete() {
        Produto produto = new Produto("Mouse", 10.0, 1, categoria);
        when(repository.findById(1L)).thenReturn(Optional.of(produto));

        service.remover(1L);

        assertTrue(produto.isRemovido());
        verify(repository).save(produto);
        verify(repository, never()).deleteById(any());
    }

    @Test
    void removerProdutoInexistenteDeveLancarNaoEncontrado() {
        when(repository.findById(7L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.remover(7L));
    }

    @Test
    void listarDeveTrazerSoProdutosAtivos() {
        Produto ativo = new Produto("Ativo", 10.0, 1, categoria);
        when(repository.findByRemovidoEmIsNullOrderByNomeAsc()).thenReturn(List.of(ativo));

        assertEquals(List.of(ativo), service.listar());
        verify(repository, never()).findAll();
    }

    @Test
    void listarEstoqueBaixoDeveUsarAConsultaFiltradaDoRepository() {
        Produto baixo = new Produto("Baixo", 10.0, 5, categoria);
        baixo.adicionarEstoque(2); // 2 <= 5
        when(repository.listarEstoqueBaixo()).thenReturn(List.of(baixo));

        List<Produto> resultado = service.listarEstoqueBaixo();

        assertEquals(List.of(baixo), resultado);
        verify(repository).listarEstoqueBaixo();
    }
}
