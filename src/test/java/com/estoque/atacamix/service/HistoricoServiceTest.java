package com.estoque.atacamix.service;

import com.estoque.atacamix.dto.EventoHistorico;
import com.estoque.atacamix.dto.EventoHistorico.Tipo;
import com.estoque.atacamix.model.Categoria;
import com.estoque.atacamix.model.Movimentacao;
import com.estoque.atacamix.model.Produto;
import com.estoque.atacamix.repository.CategoriaRepository;
import com.estoque.atacamix.repository.MovimentacaoRepository;
import com.estoque.atacamix.repository.ProdutoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HistoricoServiceTest {

    private static final LocalDateTime T0 = LocalDateTime.of(2026, 1, 1, 10, 0, 0);

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private MovimentacaoRepository movimentacaoRepository;

    private HistoricoService service;

    @BeforeEach
    void setUp() {
        service = new HistoricoService(categoriaRepository, produtoRepository, movimentacaoRepository);
    }

    private static void data(Object entidade, String campo, LocalDateTime valor) {
        ReflectionTestUtils.setField(entidade, campo, valor);
    }

    @Test
    void deveListarCadastrosMovimentacaoERemocoesDoMaisRecenteAoMaisAntigo() {
        Categoria categoria = new Categoria("Periféricos");
        data(categoria, "criadoEm", T0);
        Produto produto = new Produto("Teclado", 100.0, 5, categoria);
        data(produto, "criadoEm", T0.plusMinutes(1));
        Movimentacao entrada = new Movimentacao(produto, Movimentacao.Tipo.ENTRADA, 10);
        data(entrada, "data", T0.plusMinutes(2));
        Movimentacao saida = new Movimentacao(produto, Movimentacao.Tipo.SAIDA, 3);
        data(saida, "data", T0.plusMinutes(3));
        produto.remover();
        data(produto, "removidoEm", T0.plusMinutes(4));
        categoria.remover();
        data(categoria, "removidoEm", T0.plusMinutes(5));

        when(categoriaRepository.findAll()).thenReturn(List.of(categoria));
        when(produtoRepository.findAll()).thenReturn(List.of(produto));
        when(movimentacaoRepository.findAllByOrderByIdDesc()).thenReturn(List.of(entrada, saida));

        List<EventoHistorico> eventos = service.listar();

        assertEquals(List.of(
                        Tipo.CATEGORIA_REMOVIDA,
                        Tipo.PRODUTO_REMOVIDO,
                        Tipo.SAIDA,
                        Tipo.ENTRADA,
                        Tipo.PRODUTO_CADASTRADO,
                        Tipo.CATEGORIA_CADASTRADA),
                eventos.stream().map(EventoHistorico::tipo).toList());
    }

    @Test
    void movimentacaoDeProdutoRemovidoContinuaNoHistoricoMarcadaComoRemovido() {
        Categoria categoria = new Categoria("Periféricos");
        Produto produto = new Produto("Mouse", 10.0, 1, categoria);
        Movimentacao entrada = new Movimentacao(produto, Movimentacao.Tipo.ENTRADA, 7);
        produto.remover();

        when(categoriaRepository.findAll()).thenReturn(List.of(categoria));
        when(produtoRepository.findAll()).thenReturn(List.of(produto));
        when(movimentacaoRepository.findAllByOrderByIdDesc()).thenReturn(List.of(entrada));

        EventoHistorico evento = service.listar().stream()
                .filter(e -> e.tipo() == Tipo.ENTRADA)
                .findFirst().orElseThrow();

        assertEquals("Mouse", evento.nome());
        assertEquals(7, evento.quantidade());
        assertTrue(evento.removido());
    }

    @Test
    void itemAtivoNaoDeveTerEventoDeRemocaoNemMarcaRemovido() {
        Categoria categoria = new Categoria("Ativa");
        Produto produto = new Produto("Cabo", 5.0, 1, categoria);

        when(categoriaRepository.findAll()).thenReturn(List.of(categoria));
        when(produtoRepository.findAll()).thenReturn(List.of(produto));
        when(movimentacaoRepository.findAllByOrderByIdDesc()).thenReturn(List.of());

        List<EventoHistorico> eventos = service.listar();

        assertEquals(2, eventos.size()); // só os dois cadastros
        assertTrue(eventos.stream().noneMatch(EventoHistorico::removido));
        assertTrue(eventos.stream().noneMatch(e ->
                e.tipo() == Tipo.CATEGORIA_REMOVIDA || e.tipo() == Tipo.PRODUTO_REMOVIDO));
    }

    @Test
    void linhasAntigasSemDataDeCadastroNaoGeramEvento() {
        Categoria categoria = new Categoria("Antiga");
        Produto produto = new Produto("Velho", 5.0, 1, categoria);
        data(categoria, "criadoEm", null); // linha gravada antes de existir o histórico
        data(produto, "criadoEm", null);

        when(categoriaRepository.findAll()).thenReturn(List.of(categoria));
        when(produtoRepository.findAll()).thenReturn(List.of(produto));
        when(movimentacaoRepository.findAllByOrderByIdDesc()).thenReturn(List.of());

        assertTrue(service.listar().isEmpty());
        assertFalse(categoria.isRemovido());
    }
}
