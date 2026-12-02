package br.com.ifba.produto.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import br.com.ifba.infrastructure.exception.PersistenciaException;
import br.com.ifba.infrastructure.exception.RegraNegocioException;
import br.com.ifba.produto.dao.CategoriaIDao;
import br.com.ifba.produto.entity.Categoria;
import java.util.List;
import java.util.function.Supplier;
import org.springframework.dao.DataAccessException;

@Service
@Slf4j
@RequiredArgsConstructor
public class CategoriaService implements CategoriaIService {

    static final int TAMANHO_MAXIMO_NOME = 80;

    private final CategoriaIDao dao;

    @Override
    public Categoria save(Categoria categoria) {
        validar(categoria);
        log.info("Salvando categoria: {}", categoria.getNome());
        Categoria salva = noBanco("salvar a categoria", () -> dao.save(categoria));
        log.info("Categoria cadastrada: id={}", salva.getId());
        return salva;
    }

    @Override
    public Categoria update(Categoria categoria) {
        if (categoria == null || categoria.getId() == null) {
            throw recusar("Selecione uma categoria para editar.");
        }
        validar(categoria);
        log.info("Editando categoria: id={}", categoria.getId());
        return noBanco("editar a categoria", () -> dao.update(categoria));
    }

    @Override
    public void delete(Categoria categoria) {
        if (categoria == null || categoria.getId() == null) {
            throw recusar("Selecione uma categoria para excluir.");
        }
        log.info("Excluindo categoria: id={}", categoria.getId());
        noBanco("excluir a categoria", () -> {
            dao.delete(categoria);
            return null;
        });
    }

    @Override
    public Categoria findById(Long id) {
        if (id == null) {
            throw recusar("Informe a categoria que deseja buscar.");
        }
        return noBanco("buscar a categoria", () -> dao.findById(id));
    }

    @Override
    public List<Categoria> findAll() {
        return noBanco("listar as categorias", dao::findAll);
    }

    private void validar(Categoria categoria) {
        if (categoria == null) {
            throw recusar("Informe os dados da categoria.");
        }
        String nome = categoria.getNome() == null ? "" : categoria.getNome().trim();
        if (nome.isEmpty()) {
            throw recusar("Informe o nome da categoria.");
        }
        if (nome.length() > TAMANHO_MAXIMO_NOME) {
            throw recusar("O nome da categoria deve ter no máximo " + TAMANHO_MAXIMO_NOME + " caracteres.");
        }
        if (nomeJaUsado(nome, categoria.getId())) {
            throw recusar("Já existe uma categoria com o nome " + nome + ".");
        }
        categoria.setNome(nome);
        log.debug("Categoria valida: {}", nome);
    }

    /** Primeira linha da causa raiz (ex.: a violacao de chave estrangeira do banco). */
    private static String causa(DataAccessException e) {
        String mensagem = String.valueOf(e.getMostSpecificCause().getMessage());
        return mensagem.lines().findFirst().orElse(mensagem);
    }

    /** Regra de negocio violada: registra o aviso e devolve a excecao para a tela. */
    private RegraNegocioException recusar(String mensagem) {
        log.warn("Categoria recusada: {}", mensagem);
        return new RegraNegocioException(mensagem);
    }

    /** Pergunta ao banco so se o nome existe, sem carregar a categoria inteira. */
    private boolean nomeJaUsado(String nome, Long idAtual) {
        return noBanco("verificar o nome da categoria", () -> idAtual == null
                ? dao.existsByNomeIgnoreCase(nome)
                : dao.existsByNomeIgnoreCaseAndIdNot(nome, idAtual));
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
}
