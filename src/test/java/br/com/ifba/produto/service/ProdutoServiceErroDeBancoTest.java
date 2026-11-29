package br.com.ifba.produto.service;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.com.ifba.infrastructure.exception.PersistenciaException;
import br.com.ifba.produto.entity.Produto;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

/** Sem DAO, quem traduz o erro do banco para a excecao de dominio e o service. */
class ProdutoServiceErroDeBancoTest {

    @Test
    void erroDoBancoViraPersistenciaExceptionComACausaOriginal() {
        DataIntegrityViolationException erroDoBanco = new DataIntegrityViolationException("NOT NULL");
        FakeProdutoDao bancoComFalha = new FakeProdutoDao() {
            @Override
            public Produto save(Produto produto) {
                throw erroDoBanco;
            }
        };
        ProdutoService service = new ProdutoService(bancoComFalha);

        PersistenciaException e = assertThrows(PersistenciaException.class,
                () -> service.save(new Produto("Mouse", "Fornecedor X", new BigDecimal("10.00"), 1)));
        assertSame(erroDoBanco, e.getCause());
    }
}
