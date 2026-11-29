package br.com.ifba.produto.service;

import org.springframework.stereotype.Service;
import br.com.ifba.infrastructure.exception.PersistenciaException;
import br.com.ifba.infrastructure.exception.RegraNegocioException;
import br.com.ifba.produto.dao.CategoriaIDao;
import br.com.ifba.produto.entity.Categoria;
import java.util.List;
import java.util.function.Supplier;
import org.springframework.dao.DataAccessException;

@Service
public class CategoriaService implements CategoriaIService {

    static final int TAMANHO_MAXIMO_NOME = 80;

    private final CategoriaIDao dao;

    public CategoriaService(CategoriaIDao dao) {
        this.dao = dao;
    }

    @Override
    public Categoria save(Categoria categoria) {
        validar(categoria);
        return noBanco("salvar a categoria", () -> dao.save(categoria));
    }

    @Override
    public Categoria update(Categoria categoria) {
        if (categoria == null || categoria.getId() == null) {
            throw new RegraNegocioException("Selecione uma categoria para editar.");
        }
        validar(categoria);
        return noBanco("editar a categoria", () -> dao.update(categoria));
    }

    @Override
    public void delete(Categoria categoria) {
        if (categoria == null || categoria.getId() == null) {
            throw new RegraNegocioException("Selecione uma categoria para excluir.");
        }
        noBanco("excluir a categoria", () -> {
            dao.delete(categoria);
            return null;
        });
    }

    @Override
    public Categoria findById(Long id) {
        if (id == null) {
            throw new RegraNegocioException("Informe a categoria que deseja buscar.");
        }
        return noBanco("buscar a categoria", () -> dao.findById(id));
    }

    @Override
    public List<Categoria> findAll() {
        return noBanco("listar as categorias", dao::findAll);
    }

    private void validar(Categoria categoria) {
        if (categoria == null) {
            throw new RegraNegocioException("Informe os dados da categoria.");
        }
        String nome = categoria.getNome() == null ? "" : categoria.getNome().trim();
        if (nome.isEmpty()) {
            throw new RegraNegocioException("Informe o nome da categoria.");
        }
        if (nome.length() > TAMANHO_MAXIMO_NOME) {
            throw new RegraNegocioException("O nome da categoria deve ter no máximo " + TAMANHO_MAXIMO_NOME + " caracteres.");
        }
        if (nomeJaUsado(nome, categoria.getId())) {
            throw new RegraNegocioException("Já existe uma categoria com o nome " + nome + ".");
        }
        categoria.setNome(nome);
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
            throw new PersistenciaException("Não foi possível " + acao + ".", e);
        }
    }
}
