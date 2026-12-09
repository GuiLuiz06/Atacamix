package com.estoque.atacamix.service;

import com.estoque.atacamix.dto.EventoHistorico;
import com.estoque.atacamix.dto.EventoHistorico.Tipo;
import com.estoque.atacamix.model.Categoria;
import com.estoque.atacamix.model.Movimentacao;
import com.estoque.atacamix.model.Produto;
import com.estoque.atacamix.repository.CategoriaRepository;
import com.estoque.atacamix.repository.MovimentacaoRepository;
import com.estoque.atacamix.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;


@Service
public class HistoricoService {

    private final CategoriaRepository categoriaRepository;
    private final ProdutoRepository produtoRepository;
    private final MovimentacaoRepository movimentacaoRepository;

    public HistoricoService(CategoriaRepository categoriaRepository,
                            ProdutoRepository produtoRepository,
                            MovimentacaoRepository movimentacaoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.produtoRepository = produtoRepository;
        this.movimentacaoRepository = movimentacaoRepository;
    }

    @Transactional(readOnly = true)
    public List<EventoHistorico> listar() {
        List<EventoHistorico> eventos = new ArrayList<>();

        for (Categoria c : categoriaRepository.findAll()) {
            if (c.getCriadoEm() != null) {
                eventos.add(new EventoHistorico(Tipo.CATEGORIA_CADASTRADA, c.getNome(), null, null,
                        c.isRemovido(), c.getCriadoEm()));
            }
            if (c.isRemovido()) {
                eventos.add(new EventoHistorico(Tipo.CATEGORIA_REMOVIDA, c.getNome(), null, null,
                        true, c.getRemovidoEm()));
            }
        }

        for (Produto p : produtoRepository.findAll()) {
            String detalhe = "Categoria: " + p.getCategoria().getNome();
            if (p.getCriadoEm() != null) {
                eventos.add(new EventoHistorico(Tipo.PRODUTO_CADASTRADO, p.getNome(), detalhe, null,
                        p.isRemovido(), p.getCriadoEm()));
            }
            if (p.isRemovido()) {
                eventos.add(new EventoHistorico(Tipo.PRODUTO_REMOVIDO, p.getNome(), detalhe, null,
                        true, p.getRemovidoEm()));
            }
        }

        for (Movimentacao m : movimentacaoRepository.findAllByOrderByIdDesc()) {
            Produto p = m.getProduto();
            Tipo tipo = m.getTipo() == Movimentacao.Tipo.ENTRADA ? Tipo.ENTRADA : Tipo.SAIDA;
            eventos.add(new EventoHistorico(tipo, p.getNome(), "Categoria: " + p.getCategoria().getNome(),
                    m.getQuantidade(), p.isRemovido(), m.getData()));
        }

        eventos.sort(Comparator.comparing(EventoHistorico::data).reversed());
        return eventos;
    }


    @Transactional
    public void limpar() {
        for (Movimentacao m : movimentacaoRepository.findAll()) {
            movimentacaoRepository.deleteById(m.getId());
        }
        for (Produto p : produtoRepository.findAll()) {
            if (p.isRemovido()) {
                produtoRepository.deleteById(p.getId());
            }
        }
        for (Categoria c : categoriaRepository.findAll()) {
            if (c.isRemovido()) {
                categoriaRepository.deleteById(c.getId());
            }
        }
        for (Produto p : produtoRepository.findAll()) {
            p.esquecerCriacao();
            produtoRepository.save(p); // UPDATE
        }
        for (Categoria c : categoriaRepository.findAll()) {
            c.esquecerCriacao();
            categoriaRepository.save(c); // UPDATE
        }
    }
}
