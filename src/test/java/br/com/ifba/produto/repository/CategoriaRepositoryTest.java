package br.com.ifba.produto.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.ifba.produto.entity.Categoria;
import br.com.ifba.produto.entity.Produto;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** Consultas derivadas existsBy... e as restricoes da migration V3. */
@DataJpaTest
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class CategoriaRepositoryTest {

    @Autowired
    private CategoriaRepository categorias;

    @Autowired
    private ProdutoRepository produtos;

    @BeforeEach
    void limparTabelas() {
        produtos.deleteAll();
        categorias.deleteAll();
    }

    // ---------- Task 04: consultas derivadas ----------

    @Test
    void existsByNomeIgnoreCaseNaoDiferenciaCaixa() {
        categorias.save(new Categoria("Periféricos"));
        assertTrue(categorias.existsByNomeIgnoreCase("periféricos"));
        assertFalse(categorias.existsByNomeIgnoreCase("Monitores"));
    }

    @Test
    void existsByNomeIgnoreCaseAndIdNotIgnoraAPropriaCategoria() {
        Categoria monitores = categorias.save(new Categoria("Monitores"));
        Categoria cabos = categorias.save(new Categoria("Cabos"));
        assertFalse(categorias.existsByNomeIgnoreCaseAndIdNot("MONITORES", monitores.getId()));
        assertTrue(categorias.existsByNomeIgnoreCaseAndIdNot("MONITORES", cabos.getId()));
    }

    // ---------- restricoes da V3 ----------

    @Test
    void nomeDuplicadoViolaAUniqueDaV3() {
        categorias.save(new Categoria("Monitores"));
        assertThrows(DataIntegrityViolationException.class, () -> categorias.save(new Categoria("Monitores")));
        assertEquals(1, categorias.findAll().size(), "o rollback nao pode deixar meia categoria");
    }

    @Test
    void excluirCategoriaEmUsoViolaAForeignKeyDaV3() {
        Categoria monitores = categorias.save(new Categoria("Monitores"));
        Produto produto = new Produto("Monitor 24", "Fornecedor X", new BigDecimal("899.90"), 2);
        produto.setCategoria(monitores);
        produtos.save(produto);

        assertThrows(DataIntegrityViolationException.class, () -> categorias.delete(monitores));
        assertEquals(1, categorias.findAll().size());
    }
}
