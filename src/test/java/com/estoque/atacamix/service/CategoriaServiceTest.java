package com.estoque.atacamix.service;

import com.estoque.atacamix.exception.RecursoNaoEncontradoException;
import com.estoque.atacamix.model.Categoria;
import com.estoque.atacamix.model.Produto;
import com.estoque.atacamix.repository.CategoriaRepository;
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

// Teste unitário: sem Spring e sem banco. O repositório é um "dublê" (Mockito).
@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository repository;

    private CategoriaService service;

    @BeforeEach
    void setUp() {
        service = new CategoriaService(repository);
    }

    @Test
    void deveCadastrarCategoria() {
        Categoria categoria = service.cadastrar("  Eletrônicos ");

        assertEquals("Eletrônicos", categoria.getNome());
        assertFalse(categoria.isRemovido());
        assertNotNull(categoria.getCriadoEm()); // a data de cadastro alimenta o Histórico
        verify(repository).save(categoria); // INSERT pelo Repository
    }

    @Test
    void naoDeveCadastrarCategoriaSemNome() {
        assertThrows(IllegalArgumentException.class, () -> service.cadastrar(null));
        assertThrows(IllegalArgumentException.class, () -> service.cadastrar("   "));

        verify(repository, never()).save(any());
    }

    @Test
    void naoDeveRemoverCategoriaQueAindaTemProdutosAtivos() {
        Categoria categoria = new Categoria("Eletrônicos");
        new Produto("Teclado", 100.0, 5, categoria); // o construtor vincula o produto à categoria
        when(repository.findById(1L)).thenReturn(Optional.of(categoria));

        assertThrows(IllegalStateException.class, () -> service.remover(1L));

        assertFalse(categoria.isRemovido());
        verify(repository, never()).save(any());
    }

    @Test
    void removerCategoriaSemProdutosDeveSerSoftDelete() {
        Categoria categoria = new Categoria("Vazia");
        when(repository.findById(1L)).thenReturn(Optional.of(categoria));

        service.remover(1L);

        // a linha continua no banco: só foi marcada como removida (com a data da remoção)
        assertTrue(categoria.isRemovido());
        assertNotNull(categoria.getRemovidoEm());
        verify(repository).save(categoria);
        verify(repository, never()).deleteById(any()); // nenhum DELETE
    }

    @Test
    void produtosJaRemovidosNaoImpedemARemocaoDaCategoria() {
        Categoria categoria = new Categoria("Periféricos");
        Produto produto = new Produto("Mouse", 10.0, 1, categoria);
        produto.remover(); // soft delete do produto: some das listas e não conta mais
        when(repository.findById(1L)).thenReturn(Optional.of(categoria));

        service.remover(1L);

        assertTrue(categoria.isRemovido());
        verify(repository).save(categoria);
    }

    @Test
    void removerCategoriaInexistenteDeveLancarNaoEncontrado() {
        when(repository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.remover(9L));
    }

    @Test
    void categoriaRemovidaContaComoInexistente() {
        Categoria categoria = new Categoria("Antiga");
        categoria.remover();
        when(repository.findById(1L)).thenReturn(Optional.of(categoria));

        assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarPorId(1L));
        assertThrows(RecursoNaoEncontradoException.class, () -> service.remover(1L)); // não remove duas vezes
        verify(repository, never()).save(any());
    }

    @Test
    void listarDeveTrazerSoCategoriasAtivas() {
        Categoria ativa = new Categoria("Ativa");
        when(repository.findByRemovidoEmIsNullOrderByNomeAsc()).thenReturn(List.of(ativa));

        assertEquals(List.of(ativa), service.listar());
        verify(repository, never()).findAll();
    }
}
