package com.estoque.atacamix.repository;

import com.estoque.atacamix.model.Movimentacao;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;

// Implementação com Hibernate: o EntityManager (fornecido pelo Hibernate) gera e executa o SQL.
@Repository
public class MovimentacaoRepositoryHibernate implements MovimentacaoRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    public void salvar(Movimentacao movimentacao) {
        em.persist(movimentacao);
    }

    @Override
    public List<Movimentacao> listar() {
        return em.createQuery("select m from Movimentacao m order by m.id desc", Movimentacao.class)
                .getResultList();
    }

    @Override
    public Movimentacao buscarPorId(Long id) {
        return id == null ? null : em.find(Movimentacao.class, id);
    }

    @Override
    public void atualizar(Movimentacao movimentacao) {
        em.merge(movimentacao);
    }

    @Override
    public void remover(Long id) {
        Movimentacao movimentacao = buscarPorId(id);
        if (movimentacao != null) {
            em.remove(movimentacao);
        }
    }
}