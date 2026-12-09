package com.estoque.atacamix.repository;

import com.estoque.atacamix.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Repositório Spring Data JPA: os métodos CRUD são gerados automaticamente.
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    // Categorias ativas (sem remoção lógica), em ordem alfabética.
    List<Categoria> findByRemovidoEmIsNullOrderByNomeAsc();
}
