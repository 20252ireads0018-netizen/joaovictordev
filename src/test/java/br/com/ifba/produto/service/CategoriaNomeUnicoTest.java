package br.com.ifba.produto.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.ifba.infrastructure.exception.RegraNegocioException;
import br.com.ifba.produto.entity.Categoria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Regra do nome unico da categoria, agora resolvida com existsBy... no
 * repositorio em vez de buscar a categoria inteira e testar se veio vazia.
 */
class CategoriaNomeUnicoTest {

    private FakeCategoriaDao dao;
    private CategoriaService service;

    @BeforeEach
    void setUp() {
        dao = new FakeCategoriaDao();
        service = new CategoriaService(dao);
        service.save(new Categoria("Monitores"));
    }

    @Test
    void nomeLivreSalva() {
        assertDoesNotThrow(() -> service.save(new Categoria("Cabos")));
        assertEquals(2, dao.categorias.size());
    }

    @Test
    void nomeJaUsadoComOutraCaixaEEspacosEhBloqueado() {
        RegraNegocioException e = assertThrows(RegraNegocioException.class,
                () -> service.save(new Categoria("  monitores ")));
        assertTrue(e.getMessage().contains("Já existe"));
        assertEquals(1, dao.categorias.size());
    }

    @Test
    void editarMantendoOProprioNomeEhPermitido() {
        Categoria monitores = dao.categorias.get(0);
        Categoria mesmaComOutraCaixa = new Categoria("MONITORES");
        mesmaComOutraCaixa.setId(monitores.getId());
        assertDoesNotThrow(() -> service.update(mesmaComOutraCaixa));
    }

    @Test
    void editarParaONomeDeOutraCategoriaEhBloqueado() {
        Categoria cabos = service.save(new Categoria("Cabos"));
        Categoria editada = new Categoria("Monitores");
        editada.setId(cabos.getId());
        assertThrows(RegraNegocioException.class, () -> service.update(editada));
    }
}
