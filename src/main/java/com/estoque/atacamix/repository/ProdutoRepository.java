package com.estoque.atacamix.repository;

import com.estoque.atacamix.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

// Repositório Spring Data JPA: os métodos CRUD são gerados automaticamente.
public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    // Produtos ativos (sem remoção lógica), em ordem alfabética.
    List<Produto> findByRemovidoEmIsNullOrderByNomeAsc();

    // Comparação entre dois atributos da própria entidade exige @Query.
    @Query("select p from Produto p where p.removidoEm is null and p.estoque <= p.estoqueMinimo order by p.nome")
    List<Produto> listarEstoqueBaixo();
}
