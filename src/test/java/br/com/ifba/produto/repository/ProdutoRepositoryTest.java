package br.com.ifba.produto.repository;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.ifba.infrastructure.exception.EntidadeNaoEncontradaException;
import br.com.ifba.produto.entity.Produto;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Os mesmos casos do antigo ProdutoDaoTest, agora contra o repositorio do
 * Spring Data. O H2 em memoria recebe as migrations do Flyway. Sem transacao
 * no teste: cada chamada grava de verdade, como na aplicacao.
 */
@DataJpaTest
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class ProdutoRepositoryTest {

    @Autowired
    private ProdutoRepository repository;

    @BeforeEach
    void limparTabela() {
        repository.deleteAll();
    }

    private Produto novoProduto(String nome) {
        return new Produto(nome, "Fornecedor X", new BigDecimal("10.00"), 5);
    }

    private Produto novoProduto(String nome, String fornecedor, int estoque) {
        return new Produto(nome, fornecedor, new BigDecimal("10.00"), estoque);
    }

    // ---------- erros do banco ----------

    @Test
    void saveComNomeNuloViolaONotNullDaMigration() {
        Produto invalido = new Produto(null, "Fornecedor X", new BigDecimal("1.00"), 1);
        assertThrows(DataIntegrityViolationException.class, () -> repository.save(invalido));
        assertTrue(repository.findAll().isEmpty(), "o rollback deve desfazer a tentativa");
    }

    @Test
    void saveComPrecoNuloViolaONotNullDaMigration() {
        Produto invalido = new Produto("Sem preco", "Fornecedor X", null, 1);
        assertThrows(DataIntegrityViolationException.class, () -> repository.save(invalido));
    }

    @Test
    void findByIdInexistenteLancaExcecao() {
        EntidadeNaoEncontradaException e = assertThrows(EntidadeNaoEncontradaException.class,
                () -> repository.findById(999L));
        assertTrue(e.getMessage().contains("999"));
    }

    @Test
    void updateInexistenteLancaExcecao() {
        Produto fantasma = novoProduto("Fantasma");
        fantasma.setId(999L);
        assertThrows(EntidadeNaoEncontradaException.class, () -> repository.update(fantasma));
    }

    @Test
    void deleteInexistenteLancaExcecao() {
        Produto fantasma = novoProduto("Fantasma");
        fantasma.setId(999L);
        assertThrows(EntidadeNaoEncontradaException.class, () -> repository.delete(fantasma));
    }

    // ---------- CRUD ----------

    @Test
    void savePreencheIdEFindByIdEncontra() {
        Produto salvo = repository.save(novoProduto("Mouse"));
        assertNotNull(salvo.getId());
        assertEquals("Mouse", repository.findById(salvo.getId()).getNome());
    }

    @Test
    void updateExistenteGravaAlteracao() {
        Produto salvo = repository.save(novoProduto("Teclado"));
        salvo.setNome("Teclado Gamer");
        assertDoesNotThrow(() -> repository.update(salvo));
        assertEquals("Teclado Gamer", repository.findById(salvo.getId()).getNome());
    }

    @Test
    void deleteExistenteRemove() {
        Produto salvo = repository.save(novoProduto("Monitor"));
        assertDoesNotThrow(() -> repository.delete(salvo));
        assertThrows(EntidadeNaoEncontradaException.class, () -> repository.findById(salvo.getId()));
    }

    @Test
    void findAllListaOrdenadoPorNome() {
        repository.save(novoProduto("Teclado"));
        repository.save(novoProduto("Mouse"));
        List<Produto> todos = repository.findAll();
        assertEquals(2, todos.size());
        assertEquals("Mouse", todos.get(0).getNome());
    }

    // ---------- consultas ----------

    @Test
    void findByNomeNaoDiferenciaCaixa() {
        repository.save(novoProduto("Mouse Sem Fio"));
        repository.save(novoProduto("Teclado"));
        List<Produto> achados = repository.findByNome("MOUSE");
        assertEquals(1, achados.size());
        assertEquals("Mouse Sem Fio", achados.get(0).getNome());
    }

    @Test
    void findComEstoqueAbaixoDeFiltraPeloLimite() {
        repository.save(novoProduto("Cabo HDMI", "Fornecedor X", 1));
        repository.save(novoProduto("Webcam"));
        List<Produto> repor = repository.findComEstoqueAbaixoDe(3);
        assertEquals(1, repor.size());
        assertEquals("Cabo HDMI", repor.get(0).getNome());
    }

    // ---------- Task 05: @Query com duas condicoes e ordenacao ----------

    @Test
    void reposicaoDoFornecedorFiltraFornecedorEEstoqueEOrdenaPorUrgencia() {
        repository.save(novoProduto("Mouse", "Logitech", 2));
        repository.save(novoProduto("Teclado", "logitech", 0));
        repository.save(novoProduto("Headset", "LOGITECH", 2));
        repository.save(novoProduto("Webcam", "Logitech", 10));   // estoque suficiente
        repository.save(novoProduto("Cabo", "Multilaser", 0));    // outro fornecedor

        List<Produto> repor = repository.findReposicaoDoFornecedor("Logitech", 5);

        assertEquals(List.of("Teclado", "Headset", "Mouse"),
                repor.stream().map(Produto::getNome).toList(),
                "menor estoque primeiro; empate de estoque em ordem de nome");
    }

    @Test
    void reposicaoDoFornecedorSemResultadoDevolveListaVazia() {
        repository.save(novoProduto("Mouse", "Logitech", 9));
        assertTrue(repository.findReposicaoDoFornecedor("Logitech", 5).isEmpty());
        assertTrue(repository.findReposicaoDoFornecedor("Inexistente", 5).isEmpty());
    }
}
