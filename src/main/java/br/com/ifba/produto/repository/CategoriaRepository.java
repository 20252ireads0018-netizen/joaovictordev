package br.com.ifba.produto.repository;

import br.com.ifba.infrastructure.exception.EntidadeNaoEncontradaException;
import br.com.ifba.produto.dao.CategoriaIDao;
import br.com.ifba.produto.entity.Categoria;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

/**
 * Repositorio de Categoria. existsByNomeIgnoreCase e existsByNomeIgnoreCaseAndIdNot
 * (declarados no CategoriaIDao) sao consultas derivadas: o Spring Data monta
 * o "select count(...) > 0" a partir do nome do metodo.
 */
public interface CategoriaRepository extends Repository<Categoria, Long>, CategoriaIDao {

    boolean existsById(Long id);

    Optional<Categoria> findCategoriaById(Long id);

    void deleteById(Long id);

    void deleteAll();

    @Override
    @Query("select c from Categoria c order by c.nome")
    List<Categoria> findAll();

    @Override
    default Categoria findById(Long id) {
        return findCategoriaById(id).orElseThrow(() -> new EntidadeNaoEncontradaException("Categoria", id));
    }

    @Override
    default Categoria update(Categoria categoria) {
        if (categoria.getId() == null || !existsById(categoria.getId())) {
            throw new EntidadeNaoEncontradaException("Categoria", categoria.getId());
        }
        return save(categoria);
    }

    @Override
    default void delete(Categoria categoria) {
        if (categoria.getId() == null || !existsById(categoria.getId())) {
            throw new EntidadeNaoEncontradaException("Categoria", categoria.getId());
        }
        deleteById(categoria.getId());
    }
}
