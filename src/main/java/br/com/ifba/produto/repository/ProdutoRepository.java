package br.com.ifba.produto.repository;

import br.com.ifba.infrastructure.exception.EntidadeNaoEncontradaException;
import br.com.ifba.produto.dao.ProdutoIDao;
import br.com.ifba.produto.entity.Produto;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

/**
 * Repositorio de Produto. O Spring Data gera a implementacao em tempo de
 * execucao: save, delete, existsById e deleteAll vem do SimpleJpaRepository;
 * as consultas abaixo vem das anotacoes @Query.
 */
public interface ProdutoRepository extends Repository<Produto, Long>, ProdutoIDao {

    boolean existsById(Long id);

    Optional<Produto> findProdutoById(Long id);

    void deleteById(Long id);

    void deleteAll();

    @Override
    @Query("select p from Produto p order by p.nome")
    List<Produto> findAll();

    @Override
    @Query("select p from Produto p where lower(p.nome) like lower(concat('%', :termo, '%')) order by p.nome")
    List<Produto> findByNome(@Param("termo") String termo);

    @Override
    @Query("select p from Produto p where p.estoque < :limite order by p.estoque, p.nome")
    List<Produto> findComEstoqueAbaixoDe(@Param("limite") int limite);

    /**
     * Derivado pelo nome ficaria findByFornecedorIgnoreCaseAndEstoqueLessThanOrderByEstoqueAscNomeAsc.
     * Com @Query o nome diz o que a consulta resolve.
     */
    @Override
    @Query("""
            select p from Produto p
            where lower(p.fornecedor) = lower(:fornecedor)
              and p.estoque < :limite
            order by p.estoque asc, p.nome asc
            """)
    List<Produto> findReposicaoDoFornecedor(@Param("fornecedor") String fornecedor, @Param("limite") int limite);

    @Override
    default Produto findById(Long id) {
        return findProdutoById(id).orElseThrow(() -> new EntidadeNaoEncontradaException("Produto", id));
    }

    @Override
    default Produto update(Produto produto) {
        if (produto.getId() == null || !existsById(produto.getId())) {
            throw new EntidadeNaoEncontradaException("Produto", produto.getId());
        }
        return save(produto);
    }

    @Override
    default void delete(Produto produto) {
        if (produto.getId() == null || !existsById(produto.getId())) {
            throw new EntidadeNaoEncontradaException("Produto", produto.getId());
        }
        deleteById(produto.getId());
    }
}
