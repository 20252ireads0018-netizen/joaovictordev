package br.com.ifba.produto.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import br.com.ifba.produto.entity.Produto;
import br.com.ifba.produto.service.ProdutoIService;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class ProdutoController implements ProdutoIController {

    private final ProdutoIService service;

    @Override
    public Produto save(Produto produto) {
        return service.save(produto);
    }

    @Override
    public Produto update(Produto produto) {
        return service.update(produto);
    }

    @Override
    public void delete(Produto produto) {
        service.delete(produto);
    }

    @Override
    public Produto findById(Long id) {
        return service.findById(id);
    }

    @Override
    public List<Produto> findAll() {
        return service.findAll();
    }

    @Override
    public List<Produto> findByNome(String termo) {
        return service.findByNome(termo);
    }
}
