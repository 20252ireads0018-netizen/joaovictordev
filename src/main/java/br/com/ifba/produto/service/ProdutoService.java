package br.com.ifba.produto.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import br.com.ifba.infrastructure.exception.PersistenciaException;
import br.com.ifba.infrastructure.exception.RegraNegocioException;
import br.com.ifba.produto.dao.ProdutoIDao;
import br.com.ifba.produto.entity.Produto;
import java.util.List;
import java.util.function.Supplier;
import org.springframework.dao.DataAccessException;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProdutoService implements ProdutoIService {

    static final int TAMANHO_MAXIMO_NOME = 120;

    private final ProdutoIDao dao;

    @Override
    public Produto save(Produto produto) {
        validar(produto);
        log.info("Salvando produto: {}", produto.getNome());
        Produto salvo = noBanco("salvar o produto", () -> dao.save(produto));
        log.info("Produto cadastrado: id={}", salvo.getId());
        return salvo;
    }

    @Override
    public Produto update(Produto produto) {
        validar(produto);
        exigirId(produto.getId(), "Selecione um produto para editar.");
        log.info("Editando produto: id={}", produto.getId());
        return noBanco("editar o produto", () -> dao.update(produto));
    }

    @Override
    public void delete(Produto produto) {
        if (produto == null) {
            throw recusar("Selecione um produto para excluir.");
        }
        exigirId(produto.getId(), "Selecione um produto para excluir.");
        log.info("Excluindo produto: id={}", produto.getId());
        noBanco("excluir o produto", () -> {
            dao.delete(produto);
            return null;
        });
    }

    @Override
    public Produto findById(Long id) {
        exigirId(id, "Informe o produto que deseja buscar.");
        return noBanco("buscar o produto", () -> dao.findById(id));
    }

    @Override
    public List<Produto> findAll() {
        return noBanco("listar os produtos", dao::findAll);
    }

    @Override
    public List<Produto> findByNome(String termo) {
        if (termo == null || termo.isBlank()) {
            throw recusar("Digite parte do nome para buscar.");
        }
        log.debug("Buscando produtos por nome: {}", termo.trim());
        return noBanco("buscar produtos", () -> dao.findByNome(termo.trim()));
    }

    @Override
    public List<Produto> findComEstoqueAbaixoDe(int limite) {
        if (limite <= 0) {
            throw recusar("O limite de estoque deve ser maior que zero.");
        }
        return noBanco("buscar produtos", () -> dao.findComEstoqueAbaixoDe(limite));
    }

    @Override
    public List<Produto> findReposicaoDoFornecedor(String fornecedor, int limite) {
        if (fornecedor == null || fornecedor.isBlank()) {
            throw recusar("Informe o fornecedor.");
        }
        if (limite <= 0) {
            throw recusar("O limite de estoque deve ser maior que zero.");
        }
        return noBanco("buscar produtos", () -> dao.findReposicaoDoFornecedor(fornecedor.trim(), limite));
    }

    /** Erros do banco (Spring) viram PersistenciaException, que e o que as telas tratam. */
    private <T> T noBanco(String acao, Supplier<T> operacao) {
        try {
            return operacao.get();
        } catch (DataAccessException e) {
            log.error("Falha ao {}: {}", acao, causa(e));
            log.trace("Pilha completa da falha ao {}", acao, e);
            throw new PersistenciaException("Não foi possível " + acao + ".", e);
        }
    }

    private void validar(Produto produto) {
        if (produto == null) {
            throw recusar("Informe os dados do produto.");
        }
        String nome = produto.getNome() == null ? "" : produto.getNome().trim();
        if (nome.isEmpty()) {
            throw recusar("Informe o nome do produto.");
        }
        if (nome.length() > TAMANHO_MAXIMO_NOME) {
            throw recusar("O nome do produto deve ter no máximo " + TAMANHO_MAXIMO_NOME + " caracteres.");
        }
        if (produto.getPreco() == null) {
            throw recusar("Informe o preço do produto.");
        }
        if (produto.getPreco().signum() < 0) {
            throw recusar("O preço não pode ser negativo.");
        }
        if (produto.getEstoque() < 0) {
            throw recusar("O estoque não pode ser negativo.");
        }
        produto.setNome(nome);
        if (produto.getFornecedor() != null) {
            produto.setFornecedor(produto.getFornecedor().trim());
        }
        log.debug("Produto valido: preco={}, estoque={}", produto.getPreco(), produto.getEstoque());
    }

    /** Primeira linha da causa raiz (ex.: a violacao de chave estrangeira do banco). */
    private static String causa(DataAccessException e) {
        String mensagem = String.valueOf(e.getMostSpecificCause().getMessage());
        return mensagem.lines().findFirst().orElse(mensagem);
    }

    /** Regra de negocio violada: registra o aviso e devolve a excecao para a tela. */
    private RegraNegocioException recusar(String mensagem) {
        log.warn("Produto recusado: {}", mensagem);
        return new RegraNegocioException(mensagem);
    }

    private void exigirId(Long id, String mensagem) {
        if (id == null) {
            throw recusar(mensagem);
        }
    }
}
