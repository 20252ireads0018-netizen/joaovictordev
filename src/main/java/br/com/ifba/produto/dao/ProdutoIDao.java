package br.com.ifba.produto.dao;

import br.com.ifba.produto.entity.Produto;
import java.util.List;

/**
 * O que o service precisa do banco para Produto. Quem implementa e o
 * ProdutoRepository (Spring Data); nos testes de service, o FakeProdutoDao.
 */
public interface ProdutoIDao {

    Produto save(Produto produto);

    /** Lanca EntidadeNaoEncontradaException se o produto nao existir mais. */
    Produto update(Produto produto);

    /** Lanca EntidadeNaoEncontradaException se o produto nao existir mais. */
    void delete(Produto produto);

    /**
     * Lanca EntidadeNaoEncontradaException em vez de devolver null: assim quem
     * chama nao precisa testar null, e a tela mostra uma mensagem clara.
     */
    Produto findById(Long id);

    /** Todos os produtos, em ordem de nome. */
    List<Produto> findAll();

    /** Produtos cujo nome contem o termo, sem diferenciar maiusculas de minusculas. */
    List<Produto> findByNome(String termo);

    /** Produtos com estoque abaixo do limite informado (reposicao). */
    List<Produto> findComEstoqueAbaixoDe(int limite);

    /** Produtos de um fornecedor com estoque abaixo do limite, do mais urgente ao menos urgente. */
    List<Produto> findReposicaoDoFornecedor(String fornecedor, int limite);
}
