package com.estoque.atacamix.repository;

import com.estoque.atacamix.model.Produto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;

// Implementação com Hibernate: o EntityManager (fornecido pelo Hibernate) gera e executa o SQL.
@Repository
public class ProdutoRepositoryHibernate implements ProdutoRepository {

    @PersistenceContext
    private EntityManager em; // injetado pelo Spring

    @Override
    public void salvar(Produto produto) {
        em.persist(produto); // INSERT (id gerado pelo banco)
    }

    @Override
    public List<Produto> listar() {
        return em.createQuery("select p from Produto p", Produto.class).getResultList();
    }

    @Override
    public List<Produto> listarAtivos() {
        return em.createQuery("select p from Produto p where p.removidoEm is null order by p.nome",
                Produto.class).getResultList();
    }

    // Consulta com filtro: a condição é aplicada pelo banco (WHERE), não em Java.
    @Override
    public List<Produto> listarEstoqueBaixo() {
        return em.createQuery(
                "select p from Produto p where p.removidoEm is null and p.estoque <= p.estoqueMinimo order by p.nome",
                Produto.class).getResultList();
    }

    @Override
    public Produto buscarPorId(Long id) {
        return id == null ? null : em.find(Produto.class, id);
    }

    @Override
    public void atualizar(Produto produto) {
        em.merge(produto); // UPDATE
    }

    @Override
    public void remover(Long id) {
        Produto produto = buscarPorId(id);
        if (produto != null) {
            em.remove(produto); // DELETE
        }
    }
}