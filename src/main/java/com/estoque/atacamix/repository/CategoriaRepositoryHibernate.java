package com.estoque.atacamix.repository;

import com.estoque.atacamix.model.Categoria;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;

// Implementação com Hibernate: o EntityManager (fornecido pelo Hibernate) gera e executa o SQL.
@Repository
public class CategoriaRepositoryHibernate implements CategoriaRepository {

    @PersistenceContext
    private EntityManager em; // injetado pelo Spring

    @Override
    public void salvar(Categoria categoria) {
        em.persist(categoria); // INSERT (id gerado pelo banco)
    }

    @Override
    public List<Categoria> listar() {
        return em.createQuery("select c from Categoria c", Categoria.class).getResultList();
    }

    @Override
    public List<Categoria> listarAtivas() {
        return em.createQuery("select c from Categoria c where c.removidoEm is null order by c.nome",
                Categoria.class).getResultList();
    }

    @Override
    public Categoria buscarPorId(Long id) {
        return id == null ? null : em.find(Categoria.class, id);
    }

    @Override
    public void atualizar(Categoria categoria) {
        em.merge(categoria); // UPDATE
    }

    @Override
    public void remover(Long id) {
        Categoria categoria = buscarPorId(id);
        if (categoria != null) {
            em.remove(categoria); // DELETE
        }
    }
}