package br.com.estoquegrafica.repository;

import jakarta.persistence.EntityManager;
import java.util.Optional;

/** Contrato genérico de persistência (CRUD). */
public interface Repositorio<T> {
    Class<T> classe();

    default void salvar(EntityManager em, T entidade) { em.persist(entidade); }

    default Optional<T> buscar(EntityManager em, Long id) {
        return Optional.ofNullable(em.find(classe(), id));
    }

    default void remover(EntityManager em, T entidade) { em.remove(entidade); }
}
