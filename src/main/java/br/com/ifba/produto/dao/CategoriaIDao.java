package br.com.ifba.produto.dao;

import br.com.ifba.produto.entity.Categoria;
import java.util.List;

/**
 * O que o service precisa do banco para Categoria. Quem implementa e o
 * CategoriaRepository (Spring Data); nos testes de service, o FakeCategoriaDao.
 */
public interface CategoriaIDao {

    Categoria save(Categoria categoria);

    /** Lanca EntidadeNaoEncontradaException se a categoria nao existir mais. */
    Categoria update(Categoria categoria);

    /** Lanca EntidadeNaoEncontradaException se a categoria nao existir mais. */
    void delete(Categoria categoria);

    /** Lanca EntidadeNaoEncontradaException em vez de devolver null. */
    Categoria findById(Long id);

    List<Categoria> findAll();

    /** Ja existe categoria com este nome (sem diferenciar maiusculas)? */
    boolean existsByNomeIgnoreCase(String nome);

    /** Ja existe OUTRA categoria (id diferente) com este nome? Usado ao editar. */
    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);
}
